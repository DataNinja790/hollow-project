package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;
import java.util.Random;

import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig.*;

public class DullahanChaseGoal extends Goal {
    // 当前杜拉罕实体
    private final DullahanEntity dullahanEntity;
    // 追击时的速度倍数
    private final double speedModifier;
    // 目标上一次的位置，用来计算目标是否移动太多是否需要重新计算路径
    private Vec3 lastTargetPos = Vec3.ZERO;

    public DullahanChaseGoal(DullahanEntity dullahanEntity, double speedModifier) {
        this.dullahanEntity = dullahanEntity;
        this.speedModifier = speedModifier;
        // 占用 MOVE 标志位，确保能控制移动
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.dullahanEntity.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public void start() {
        lastTargetPos = Vec3.ZERO;
        // 设置杜拉罕的状态为追击
        dullahanEntity.setServerStatus(CHASE_STATUS);
        // 随机此次攻击的方式
        List<Byte> attackList = dullahanEntity.getAttackList();
        Random random = new Random();
        dullahanEntity.setNextAttackStyle(attackList.get(random.nextInt(attackList.size())));
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = dullahanEntity.getTarget();
        return target != null && dullahanEntity.getServerStatus() == CHASE_STATUS;
    }

    @Override
    public void tick() {
        LivingEntity target = dullahanEntity.getTarget();
        if (target == null) return;
        double baseSpeed = this.dullahanEntity.getAttributeValue(Attributes.MOVEMENT_SPEED);
        // 只有当目标位置改变了足够多的距离时，才重算路径
        if (target.distanceToSqr(lastTargetPos) > 3.0D) {
            this.dullahanEntity.getNavigation().moveTo(target, speedModifier * baseSpeed * 2);
            lastTargetPos = target.position();
        }
    }

    @Override
    public void stop() {
        dullahanEntity.getNavigation().stop();
        dullahanEntity.setServerStatus(STANDBY_STATUS);
    }
}
