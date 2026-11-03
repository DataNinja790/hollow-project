package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanEntity;
import com.zhousproudphoenix.hollow.common.util.MathUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.*;
import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

public class DullahanChargingThrustAttackGoal extends Goal {
    // 出伤范围平方
    private static final double ATTACK_RANGE_SQR = 100D;
    // 杜拉罕实体
    private final DullahanEntity dullahanEntity;
    // 攻击计数器
    private int tickCount;

    public DullahanChargingThrustAttackGoal(DullahanEntity dullahanEntity) {
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.dullahanEntity = dullahanEntity;
        tickCount = -1;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.dullahanEntity.getTarget();
        return target != null
                && target.isAlive()
                && dullahanEntity.getNextAttackStyle() != null
                && dullahanEntity.getNextAttackStyle() == CHARGING_THRUST_ATTACK_STATUS
                && dullahanEntity.distanceToSqr(target) <= 100D;
    }

    @Override
    public void start() {
        dullahanEntity.setServerStatus(dullahanEntity.getNextAttackStyle());
        dullahanEntity.setNextAttackStyle(null);
        tickCount = -1;
    }

    @Override
    public boolean canContinueToUse() {
        return dullahanEntity.getTarget() != null && tickCount >= 0 && tickCount < CHARGING_THRUST_ATTACK_LENGTH / MS_PER_TICK;
    }

    @Override
    public void tick() {
        if (dullahanEntity.getTarget() != null) {
            dullahanEntity.getLookControl().setLookAt(dullahanEntity.getTarget(), 90.0F, 0.0F);
        }
        if (!dullahanEntity.isServerIsDash() && tickCount == 4 * 20) {
            // 开始冲刺
            // 设置为处于冲刺
            dullahanEntity.setServerIsDash(true);
            Vec3 direction = dullahanEntity.getViewVector(1.0f);
            if (dullahanEntity.getTarget() != null) {
                direction = dullahanEntity.getTarget().position();
            }
            direction = direction.subtract(dullahanEntity.position()).normalize();
            double power = 4;
            Vec3 push = new Vec3(direction.x * power, 0.1, direction.z * power);
            dullahanEntity.setDeltaMovement(push);
            dullahanEntity.hurtMarked = true;
        }
        if (dullahanEntity.isServerIsDash()) {
            LivingEntity target = dullahanEntity.getTarget();
            if (target != null && MathUtil.getHorizontalDistanceSqr(dullahanEntity.getOnPos(), target.getOnPos()) <= ATTACK_RANGE_SQR) {
                dullahanEntity.hitTarget(1D, ATTACK_RANGE_SQR);
            }
            if (dullahanEntity.isPhysicallyMoving()) {
                // 如果已经停下来了，就调整为没有在冲刺
                dullahanEntity.setServerIsDash(false);
                tickCount++;
            }
        }
        else {
            tickCount++;
        }
    }

    @Override
    public void stop() {
        dullahanEntity.setServerIsDash(false);
        dullahanEntity.setServerStatus(STANDBY_STATUS);
        tickCount = -1;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
