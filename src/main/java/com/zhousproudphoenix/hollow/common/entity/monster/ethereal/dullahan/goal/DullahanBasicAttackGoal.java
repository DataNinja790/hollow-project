package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.*;
import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

public class DullahanBasicAttackGoal extends Goal {
    // 杜拉罕实体
    private final DullahanEntity dullahanEntity;
    // 攻击计数器
    public int tickCount;

    public DullahanBasicAttackGoal(DullahanEntity dullahanEntity) {
        this.dullahanEntity = dullahanEntity;
        // 占用移动，防止其它的行为导致移动
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        tickCount = -1;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = dullahanEntity.getTarget();
        Byte nextAttackStyle = dullahanEntity.getNextAttackStyle();
        return target != null
                && nextAttackStyle != null
                && nextAttackStyle == BASIC_ATTACK_STATUS
                && dullahanEntity.distanceToSqr(target) <= 9.0D;
    }

    @Override
    public void start() {
        dullahanEntity.setServerStatus(dullahanEntity.getNextAttackStyle());
        dullahanEntity.setNextAttackStyle(null);
        tickCount = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return tickCount >= 0 && tickCount < BASIC_ATTACK_ANIMATION_LENGTH / MS_PER_TICK / 2;
    }

    @Override
    public void tick() {
        if (dullahanEntity.getTarget() != null) {
            dullahanEntity.getLookControl().setLookAt(dullahanEntity.getTarget(), 90.0F, 0.0F);
        }
        if (tickCount == BASIC_ATTACK_DAMAGE_TICK / 2) {
            // 获取当前锁定的目标
            LivingEntity target = dullahanEntity.getTarget();
            // 检查目标是否在范围内且目标存活
            if (target != null && dullahanEntity.distanceToSqr(target) <= 12.0D) {
                // 获取属性中的攻击力
                float damage = (float) dullahanEntity.getAttributeValue(Attributes.ATTACK_DAMAGE);
                // 执行伤害判定
                target.hurt(dullahanEntity.damageSources().mobAttack(dullahanEntity), damage);
                // 击退效果
                target.knockback(0.5D, dullahanEntity.getX() - target.getX(), dullahanEntity.getZ() - target.getZ());
            }
        }
        tickCount++;
    }

    @Override
    public void stop() {
        // 设置状态为待机
        dullahanEntity.setServerStatus(STANDBY_STATUS);
        // 设置下次攻击为空，让追击时随机选择
        dullahanEntity.setNextAttackStyle(null);
        // 重置计数器
        tickCount = -1;
    }
}
