package com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollow_thug_assault.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollow_thug_assault.HollowThugAssaultConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollow_thug_assault.HollowThugAssaultEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import java.util.EnumSet;

import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

public class ThugAssaultBasicAttackGoal extends Goal {
    // 暴徒实例
    private final HollowThugAssaultEntity hollowThugAssaultEntity;
    // 攻击计数器
    private int tickCount;
    // 攻击范围
    private final float attackRadius;

    public ThugAssaultBasicAttackGoal(HollowThugAssaultEntity hollowThugAssaultEntity, float attackRadius) {
        this.hollowThugAssaultEntity = hollowThugAssaultEntity;
        this.attackRadius = attackRadius;
        tickCount = -1;
        // 占用移动，防止其它的行为导致移动
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = hollowThugAssaultEntity.getTarget();
        return target != null
                && target.isAlive()
                && hollowThugAssaultEntity.distanceToSqr(target) <= attackRadius;
    }

    @Override
    public void start() {
        hollowThugAssaultEntity.setServerStatus(HollowThugAssaultConfig.BASIC_ATTACK_STATUS);
        tickCount = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return tickCount >= 0 && tickCount < HollowThugAssaultConfig.BASIC_ATTACK_ANIMATION_LENGTH / MS_PER_TICK / 2;
    }

    @Override
    public void tick() {
        if (hollowThugAssaultEntity.getTarget() != null) {
            hollowThugAssaultEntity.getLookControl().setLookAt(hollowThugAssaultEntity.getTarget(), 90f, 0f);
        }
        if (tickCount == HollowThugAssaultConfig.BASIC_ATTACK_DAMAGE_TICK) {
            hollowThugAssaultEntity.hitTarget(1F, attackRadius);
        }
        tickCount++;
    }

    @Override
    public void stop() {
        hollowThugAssaultEntity.setServerStatus(HollowThugAssaultConfig.STANDBY_STATUS);
        tickCount = -1;
    }
}
