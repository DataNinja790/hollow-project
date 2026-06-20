package com.example.examplemod.entity.monster.humanoid.hollow_thug_assault.goal;

import com.example.examplemod.entity.monster.humanoid.hollow_thug_assault.HollowThugAssaultConfig;
import com.example.examplemod.entity.monster.humanoid.hollow_thug_assault.HollowThugAssaultEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;

import static com.example.examplemod.entity.monster.ethereal.blastspider.BlastSpiderConfig.*;

public class ThugAssaultChaseGoal extends Goal {
    // 爆炸蜘蛛实例
    private final HollowThugAssaultEntity hollowThugAssaultEntity;
    // 追击时的速度倍数
    private final double speedModifier;
    // 目标上一次的位置，用来计算目标是否移动太多是否需要重新计算路径
    private Vec3 lastTargetPos = Vec3.ZERO;

    public ThugAssaultChaseGoal(HollowThugAssaultEntity hollowThugAssaultEntity, double speedModifier) {
        this.hollowThugAssaultEntity = hollowThugAssaultEntity;
        this.speedModifier = speedModifier;
        // 占用移动，防止其它的行为导致移动
        this.setFlags(EnumSet.of(Flag.MOVE));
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
        if (target == null) return;
        double baseSpeed = this.hollowThugAssaultEntity.getAttributeValue(Attributes.MOVEMENT_SPEED);
        // 只有当目标位置改变了足够多的距离时，才重算路径
        if (target.distanceToSqr(lastTargetPos) > 3.0D) {
            this.hollowThugAssaultEntity.getNavigation().moveTo(target, speedModifier * baseSpeed * 2);
            lastTargetPos = target.position();
        }
    }

    @Override
    public void stop() {
        hollowThugAssaultEntity.setServerStatus(HollowThugAssaultConfig.STANDBY_STATUS);
        hollowThugAssaultEntity.getNavigation().stop();
    }
}
