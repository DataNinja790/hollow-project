package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.goal;

import com.zhousproudphoenix.hollow.common.registration.EntitiesRegistration;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanEntity;
import com.zhousproudphoenix.hollow.common.entity.trap.ethercrystal.EtherCrystalEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.*;
import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

public class DullahanShieldSweepAttackGoal extends Goal {
    // 杜拉罕实体
    private final DullahanEntity dullahanEntity;
    // 攻击计数器
    private int tickCount;
    // 以太结晶列表
    private final List<EtherCrystalEntity> etherCrystalEntityList;

    public DullahanShieldSweepAttackGoal(DullahanEntity dullahanEntity) {
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.dullahanEntity = dullahanEntity;
        tickCount = -1;
        etherCrystalEntityList = new ArrayList<>(4);
    }

    @Override
    public boolean canUse() {
        Byte nextAttackStyle = dullahanEntity.getNextAttackStyle();
        LivingEntity target = dullahanEntity.getTarget();
        return nextAttackStyle != null
                && nextAttackStyle == SHIELD_SWEEP_ATTACK_STATUS
                && target != null
                && dullahanEntity.distanceToSqr(target) <= 16.0D;
    }

    @Override
    public void start() {
        // 初始化以太结晶
        for (int i = 0; i < 4; i++) {
            etherCrystalEntityList.add(new EtherCrystalEntity(EntitiesRegistration.ETHER_CRYSTAL.get(), dullahanEntity.level(), (byte) i));
        }
        // 设置状态为举盾砸击攻击状态
        dullahanEntity.setServerStatus(dullahanEntity.getNextAttackStyle());
        // 把下一次攻击方式设置为空，由追击去选择
        dullahanEntity.setNextAttackStyle(null);
        // 初始化计数器
        tickCount = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return tickCount >= 0 && tickCount < SHIELD_SWEEP_ATTACK_LENGTH / MS_PER_TICK / 2;
    }

    @Override
    public void tick() {
        if (dullahanEntity.getTarget() != null) {
            dullahanEntity.getLookControl().setLookAt(dullahanEntity.getTarget(), 90.0F, 0.0F);
        }
        if (tickCount == SHIELD_SWEEP_ATTACK_DAMAGE_TICK / 2) {
            // 造成伤害
            dullahanEntity.hitTarget(1D, 16D);
        }
        if (tickCount == 40 / 2) {
            Vec3 lookVec = dullahanEntity.getViewVector(1.0F);
            Vec3 eyePos = dullahanEntity.getEyePosition();
            for (int i = 0; i < etherCrystalEntityList.size(); i++) {
                Vec3 spawnPos = eyePos.add(lookVec.scale(i + 2));
                spawnPos = findGroundPos(dullahanEntity.level(), spawnPos);
                etherCrystalEntityList.get(i).setPos(spawnPos.x, spawnPos.y, spawnPos.z);
                dullahanEntity.level().addFreshEntity(etherCrystalEntityList.get(i));
            }
        }
        tickCount++;
    }

    @Override
    public void stop() {
        dullahanEntity.setServerStatus(STANDBY_STATUS);
        etherCrystalEntityList.clear();
        tickCount = -1;
    }

    public Vec3 findGroundPos(Level level, Vec3 targetPos) {
        // 从目标位置向上偏移 2 格开始向下探测 (防止目标点本身就在地下)
        BlockPos startPos = BlockPos.containing(targetPos.x, targetPos.y, targetPos.z);

        // 循环向下寻找第一个固体方块
        for (int i = 0; i < 10; i++) { // 最多向下扫描 5 格
            BlockPos checkPos = startPos.below(i);
            BlockState state = level.getBlockState(checkPos);

            // 核心修改：判断该方块是否有实体碰撞体积，且不是水
            // isCollisionShapeFullBlock 确保它是实心方块，!isAir 确保不是空气
            if (!state.isAir() && state.getCollisionShape(level, checkPos) != Shapes.empty()) {

                // 找到了真正的固体方块
                return new Vec3(targetPos.x, checkPos.getY() + 1.0, targetPos.z);
            }
        }

        // 如果找不到地面（例如前面是悬崖），就返回原始的 targetPos
        return targetPos;
    }
}
