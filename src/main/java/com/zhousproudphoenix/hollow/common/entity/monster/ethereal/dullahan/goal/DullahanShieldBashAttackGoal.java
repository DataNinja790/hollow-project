package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanEntity;
import com.zhousproudphoenix.hollow.common.util.MathUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.*;
import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

public class DullahanShieldBashAttackGoal extends Goal {
    // 杜拉罕实体
    private final DullahanEntity dullahanEntity;
    // 攻击计数器
    private int tickCount;

    public DullahanShieldBashAttackGoal(DullahanEntity dullahanEntity) {
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.dullahanEntity = dullahanEntity;
        tickCount = -1;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.dullahanEntity.getTarget();
        return target != null
                && dullahanEntity.distanceToSqr(target) <= 100D
                && dullahanEntity.getNextAttackStyle() != null
                && dullahanEntity.getNextAttackStyle() == SHIELD_BASH_ATTACK_STATUS;
    }

    @Override
    public void start() {
        tickCount = 0;
        dullahanEntity.setServerStatus(dullahanEntity.getNextAttackStyle());
        dullahanEntity.setNextAttackStyle(null);
        if (dullahanEntity.getTarget() != null) {
            dullahanEntity.getLookControl().setLookAt(dullahanEntity.getTarget(), 90.0F, 0.0F);
        }
    }

    @Override
    public boolean canContinueToUse() {
        return dullahanEntity.getTarget() != null && tickCount >= 0 && tickCount < SHIELD_BASH_ATTACK_LENGTH / MS_PER_TICK / 2;
    }

    @Override
    public void tick() {
        if (dullahanEntity.getTarget() != null) {
            dullahanEntity.getLookControl().setLookAt(dullahanEntity.getTarget(), 90.0F, 0.0F);
        }
        // 进入冲刺
        if (!dullahanEntity.isServerIsDash() && tickCount == SHIELD_BASH_ATTACK_DASH_TICK / 2) {
            // 设置为处于冲刺
            dullahanEntity.setServerIsDash(true);
            Vec3 direction = dullahanEntity.getViewVector(1.0f);
            if (dullahanEntity.getTarget() != null) {
                direction = dullahanEntity.getTarget().position();
            }
            direction = direction.subtract(dullahanEntity.position()).normalize();
            double power = 1.414 * 2;
            Vec3 push = new Vec3(direction.x * power, 0.1, direction.z * power);
            dullahanEntity.setDeltaMovement(push);
            dullahanEntity.hurtMarked = true;
        }
        if (dullahanEntity.isServerIsDash()) {
            LivingEntity target = dullahanEntity.getTarget();
            if (target != null && MathUtil.getHorizontalDistanceSqr(dullahanEntity.getOnPos(), target.getOnPos()) <= 4D) {
                // 造成伤害
                dullahanEntity.hitTarget(2D, 4D);
                dullahanEntity.setDeltaMovement(new Vec3(0, 0, 0));
            }
            if (!dullahanEntity.isPhysicallyMoving()) {
                // 如果以及停下来了，就调整为没有在冲刺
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
        tickCount = -1;
        dullahanEntity.setServerStatus(STANDBY_STATUS);
        dullahanEntity.setNextAttackStyle(null);
        dullahanEntity.setServerIsDash(false);
    }
}
