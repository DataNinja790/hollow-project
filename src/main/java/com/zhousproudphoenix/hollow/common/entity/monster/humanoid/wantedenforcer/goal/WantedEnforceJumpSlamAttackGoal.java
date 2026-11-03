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

public class WantedEnforceJumpSlamAttackGoal extends Goal {
    private static final float ATTACK_RADIUS = 4;
    private final WantedEnforcerEntity wantedEnforcerEntity;
    private int tickCount;

    public WantedEnforceJumpSlamAttackGoal(WantedEnforcerEntity wantedEnforcerEntity) {
        this.wantedEnforcerEntity = wantedEnforcerEntity;
        tickCount = 0;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = wantedEnforcerEntity.getTarget();
        Byte nextAttackStyle = wantedEnforcerEntity.getNextAttackStyle();
        return target != null
                && target.isAlive()
                && nextAttackStyle != null
                && nextAttackStyle.equals(JUMP_SLAM_ATTACK_STATUS)
                && wantedEnforcerEntity.distanceToSqr(target) <= ATTACK_RADIUS * ATTACK_RADIUS;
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
        return tickCount <= JUMP_SLAM_ATTACK_ANIMATION_LENGTH / MS_PER_TICK;
    }

    @Override
    public void tick() {
        LivingEntity target = wantedEnforcerEntity.getTarget();
        if (target != null) {
            wantedEnforcerEntity.getLookControl().setLookAt(target, 360f, 360f);
        }
        if (tickCount == 5) {
            if (target != null && target.isAlive()) {
                double dx = target.getX() - wantedEnforcerEntity.getX();
                double dz = target.getZ() - wantedEnforcerEntity.getZ();
                Vec3 directionToTarget = new Vec3(dx, 0, dz).normalize();
                double forwardPower = 0.7;
                double upwardPower = 0.4;
                Vec3 jumpVelocity = new Vec3(
                        directionToTarget.x * forwardPower,
                        upwardPower,
                        directionToTarget.z * forwardPower
                );
                wantedEnforcerEntity.setDeltaMovement(jumpVelocity);
                wantedEnforcerEntity.hurtMarked = true;
                wantedEnforcerEntity.getNavigation().stop();
            }
        }
        else if (tickCount == 10) {
            wantedEnforcerEntity.hitTarget(0.3, 9);
        }
        else if (tickCount == 22) {
            wantedEnforcerEntity.hitTarget(1, 9);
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
