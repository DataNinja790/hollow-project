package com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

import static com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerConfig.LEFT_DODGE_STATUS;
import static com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerConfig.STANDBY_STATUS;

public class WantedEnforceDodgeGoal extends Goal {
    private final byte dodgeDirection;
    private final WantedEnforcerEntity wantedEnforcerEntity;
    private int tickCount;

    public WantedEnforceDodgeGoal(WantedEnforcerEntity wantedEnforcerEntity, byte dodgeDirection) {
        this.wantedEnforcerEntity = wantedEnforcerEntity;
        this.dodgeDirection = dodgeDirection;
        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        Byte nextDodgeStyle = wantedEnforcerEntity.getNextDodgeStyle();
        return nextDodgeStyle != null && nextDodgeStyle == dodgeDirection;
    }

    @Override
    public void start() {
        wantedEnforcerEntity.setServerStatus(dodgeDirection);
        tickCount = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return tickCount <= 10;
    }

    @Override
    public void tick() {
        if (tickCount == 2) {
            Vec3 look = wantedEnforcerEntity.getLookAngle();
            Vec3 dodgeVec = null;
            if (dodgeDirection == LEFT_DODGE_STATUS) {
                dodgeVec = new Vec3(look.z, 0, -look.x).normalize();
            }
            else {
                dodgeVec = new Vec3(-look.z, 0, look.x).normalize();
            }
            double speed = 1.7D;
            Vec3 movement = dodgeVec.scale(speed);
            Vec3 currentVel = wantedEnforcerEntity.getDeltaMovement();
            wantedEnforcerEntity.setDeltaMovement(movement.x, currentVel.y, movement.z);
            wantedEnforcerEntity.hurtMarked = true;
        }
        tickCount++;
    }

    @Override
    public void stop() {
        wantedEnforcerEntity.setServerStatus(STANDBY_STATUS);
        wantedEnforcerEntity.setNextDodgeStyle(null);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
