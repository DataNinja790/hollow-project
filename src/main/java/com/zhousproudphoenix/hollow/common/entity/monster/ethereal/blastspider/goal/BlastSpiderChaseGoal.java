package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Random;

import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderConfig.*;

public class BlastSpiderChaseGoal extends Goal {
    // 爆炸蜘蛛实例
    private final BlastSpiderEntity blastSpiderEntity;
    // 随机数工具
    private final Random random = new Random();
    // 追击时的速度倍数
    private final double speedModifier;
    // 目标上一次的位置，用来计算目标是否移动太多是否需要重新计算路径
    private Vec3 lastTargetPos = Vec3.ZERO;

    public BlastSpiderChaseGoal(BlastSpiderEntity blastSpiderEntity, double speedModifier) {
        this.blastSpiderEntity = blastSpiderEntity;
        this.speedModifier = speedModifier;
        // 占用移动，防止其它的行为导致移动
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return blastSpiderEntity.getTarget() != null
                && blastSpiderEntity.getTarget().isAlive();
    }

    @Override
    public void start() {
        lastTargetPos = Vec3.ZERO;
        blastSpiderEntity.setServerStatus(CHASE_STATUS);
        // 设置接下来的攻击方式  random.nextInt(2) % 2 == 0 ? BOOM_STATUS : NOW_BOOM_STATUS
        blastSpiderEntity.setNextAttackStyle(BOOM_STATUS);
    }

    @Override
    public boolean canContinueToUse() {
        return blastSpiderEntity.getTarget() != null
                && blastSpiderEntity.getTarget().isAlive()
                && blastSpiderEntity.getServerStatus() == CHASE_STATUS;
    }

    @Override
    public void tick() {
        LivingEntity target = blastSpiderEntity.getTarget();
        if (target == null) return;
        double baseSpeed = this.blastSpiderEntity.getAttributeValue(Attributes.MOVEMENT_SPEED);
        // 只有当目标位置改变了足够多的距离时，才重算路径
        if (target.distanceToSqr(lastTargetPos) > 3.0D) {
            this.blastSpiderEntity.getNavigation().moveTo(target, speedModifier * baseSpeed * 2);
            lastTargetPos = target.position();
        }
    }

    @Override
    public void stop() {
        blastSpiderEntity.setServerStatus(STANDBY_STATUS);
    }
}
