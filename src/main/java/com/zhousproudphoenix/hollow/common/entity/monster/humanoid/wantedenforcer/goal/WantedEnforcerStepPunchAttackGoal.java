package com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.Random;

import static com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerConfig.*;
import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

public class WantedEnforcerStepPunchAttackGoal extends Goal {
    // 走的距离
    private static final double STEP_RADIUS = 1D;
    // 通缉打手实例
    private final WantedEnforcerEntity wantedEnforcerEntity;
    // 攻击触发范围
    private final float attackRadius;
    // 计数器
    private int tickCount;

    public  WantedEnforcerStepPunchAttackGoal(WantedEnforcerEntity wantedEnforcerEntity, float attackRadius) {
        this.wantedEnforcerEntity = wantedEnforcerEntity;
        this.attackRadius = attackRadius;
        tickCount = 0;
        // 占用移动，防止其它的行为导致移动
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = wantedEnforcerEntity.getTarget();
        Byte nextAttackStyle = wantedEnforcerEntity.getNextAttackStyle();
        return target != null
                && target.isAlive()
                && nextAttackStyle != null
                && nextAttackStyle.equals(STEP_PUNCH_ATTACK_STATUS)
                && wantedEnforcerEntity.distanceToSqr(target) <= attackRadius * attackRadius;
    }

    @Override
    public void start() {
        List<Byte> dodgeList = wantedEnforcerEntity.getDodgeList();
        wantedEnforcerEntity.setNextDodgeStyle(dodgeList.get((new Random()).nextInt(dodgeList.size())));
        wantedEnforcerEntity.setServerStatus(wantedEnforcerEntity.getNextAttackStyle());
        wantedEnforcerEntity.setNextAttackStyle(null);
        tickCount = 0;
        if (wantedEnforcerEntity.getTarget() != null) {
            wantedEnforcerEntity.getLookControl().setLookAt(wantedEnforcerEntity.getTarget(), 90f, 0f);
        }
    }

    @Override
    public boolean canContinueToUse() {
        return tickCount < STEP_PUNCH_ATTACK_ANIMATION_LENGTH / MS_PER_TICK;
    }

    @Override
    public void tick() {
        LivingEntity target = wantedEnforcerEntity.getTarget();
        if (target != null) {
            wantedEnforcerEntity.getLookControl().setLookAt(wantedEnforcerEntity.getTarget(), 360f, 360f);
        }
        if (tickCount == 2) {
            Vec3 direction = wantedEnforcerEntity.getViewVector(1.0f);
            if (wantedEnforcerEntity.getTarget() != null) {
                direction = wantedEnforcerEntity.getTarget().position();
            }
            direction = direction.subtract(wantedEnforcerEntity.position()).normalize();
            double power = STEP_RADIUS;
            Vec3 push = new Vec3(direction.x * power, 0.1, direction.z * power);
            wantedEnforcerEntity.setDeltaMovement(push);
            wantedEnforcerEntity.hurtMarked = true;
        }
        if (tickCount == STEP_PUNCH_ATTACK_DAMAGE_TICK) {
            wantedEnforcerEntity.hitTarget(1.5D, attackRadius - STEP_RADIUS);
        }
        tickCount++;
    }

    @Override
    public void stop() {
        wantedEnforcerEntity.setServerStatus(STANDBY_STATUS);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
