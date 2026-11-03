package com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.HollowThugAssaultConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.HollowThugAssaultEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;

public class ThugAssaultChaseGoal extends Goal {
    // 爆炸蜘蛛实例
    private final HollowThugAssaultEntity hollowThugAssaultEntity;
    // 追击时的速度倍数
    private final double speedModifier;
    // 目标上一次的位置，用来计算目标是否移动太多是否需要重新计算路径
    private Vec3 lastTargetPos = Vec3.ZERO;
    // 计算新路径的倒计时
    private int pathCooldown = 0;

    public ThugAssaultChaseGoal(HollowThugAssaultEntity hollowThugAssaultEntity, double speedModifier) {
        this.hollowThugAssaultEntity = hollowThugAssaultEntity;
        this.speedModifier = speedModifier;
        // 占用移动，防止其它的行为导致移动
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return hollowThugAssaultEntity.getTarget() != null
                && hollowThugAssaultEntity.getTarget().isAlive();
    }

    @Override
    public void start() {
        lastTargetPos = Vec3.ZERO;
        hollowThugAssaultEntity.setServerStatus(HollowThugAssaultConfig.CHASE_STATUS);
        LivingEntity target = hollowThugAssaultEntity.getTarget();
        double baseSpeed = hollowThugAssaultEntity.getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (target != null && target.isAlive()) {
            hollowThugAssaultEntity.getLookControl().setLookAt(target, 30.0F, 30.0F);
            hollowThugAssaultEntity.getNavigation().moveTo(target, speedModifier * baseSpeed);
            lastTargetPos = target.position();
        }
    }

    @Override
    public boolean canContinueToUse() {
        return hollowThugAssaultEntity.getTarget() != null
                && hollowThugAssaultEntity.getTarget().isAlive()
                && hollowThugAssaultEntity.getServerStatus() == HollowThugAssaultConfig.CHASE_STATUS;
    }

    @Override
    public void tick() {
        LivingEntity target = hollowThugAssaultEntity.getTarget();
        if (target != null && target.isAlive()) {
            hollowThugAssaultEntity.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        if (target == null) return;
        double baseSpeed = hollowThugAssaultEntity.getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (pathCooldown > 0) {
            pathCooldown--;
        }
        if (target.distanceToSqr(lastTargetPos) > 1.0D && pathCooldown == 0) {
            hollowThugAssaultEntity.getNavigation().moveTo(target, speedModifier * baseSpeed);
            lastTargetPos = target.position();
            pathCooldown = 20;
        }
    }

    @Override
    public void stop() {
        hollowThugAssaultEntity.setServerStatus(HollowThugAssaultConfig.STANDBY_STATUS);
        hollowThugAssaultEntity.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
