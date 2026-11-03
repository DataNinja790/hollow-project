package com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.HollowThugAssaultConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.Random;

public class WantedEnforcerChaseGoal extends Goal {
    // 通缉打手实例
    private final WantedEnforcerEntity wantedEnforcerEntity;
    // 追击时的速度倍数
    private final double speedModifier;
    // 目标上一次的位置，用来计算目标是否移动太多是否需要重新计算路径
    private Vec3 lastTargetPos = Vec3.ZERO;
    // 计算新路径的倒计时
    private int pathCooldown = 0;

    public WantedEnforcerChaseGoal(WantedEnforcerEntity wantedEnforcerEntity, double speedModifier) {
        this.wantedEnforcerEntity = wantedEnforcerEntity;
        this.speedModifier = speedModifier;
        // 占用移动，防止其它的行为导致移动
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return wantedEnforcerEntity.getTarget() != null && wantedEnforcerEntity.getTarget().isAlive();
    }

    @Override
    public void start() {
        wantedEnforcerEntity.setServerStatus(WantedEnforcerConfig.CHASE_STATUS);
        List<Byte> attackList = wantedEnforcerEntity.getAttackList();
        wantedEnforcerEntity.setNextAttackStyle(attackList.get((new Random()).nextInt(attackList.size())));
        LivingEntity target = wantedEnforcerEntity.getTarget();
        lastTargetPos = Vec3.ZERO;
        double baseSpeed = wantedEnforcerEntity.getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (target != null && target.isAlive()) {
            wantedEnforcerEntity.getLookControl().setLookAt(target, 30.0F, 30.0F);
            wantedEnforcerEntity.getNavigation().moveTo(target, speedModifier * baseSpeed);
            lastTargetPos = target.position();
        }
    }

    @Override
    public boolean canContinueToUse() {
        return wantedEnforcerEntity.getTarget() != null
                && wantedEnforcerEntity.getTarget().isAlive()
                && wantedEnforcerEntity.getServerStatus() == WantedEnforcerConfig.CHASE_STATUS;
    }

    @Override
    public void tick() {
        LivingEntity target = wantedEnforcerEntity.getTarget();
        if (target == null) return;
        double baseSpeed = wantedEnforcerEntity.getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (pathCooldown > 0) {
            pathCooldown--;
        }
        if (target.distanceToSqr(lastTargetPos) > 4.0D && pathCooldown == 0) {
            wantedEnforcerEntity.getNavigation().moveTo(target, speedModifier * baseSpeed);
            lastTargetPos = target.position();
            pathCooldown = 40;
        }
    }

    @Override
    public void stop() {
        wantedEnforcerEntity.setServerStatus(HollowThugAssaultConfig.STANDBY_STATUS);
        wantedEnforcerEntity.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
