package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderConfig.*;
import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

public class BlastSpiderNowBoomGoal extends Goal {
    // 爆炸蜘蛛实例
    private final BlastSpiderEntity blastSpiderEntity;
    // 攻击计数器
    private int tickCount;
    // 攻击范围
    private final float attackRadius;

    public BlastSpiderNowBoomGoal(BlastSpiderEntity blastSpiderEntity, float attackRadius) {
        // 占用移动，防止其它的行为导致移动
        this.setFlags(EnumSet.of(Flag.MOVE));
        this.blastSpiderEntity = blastSpiderEntity;
        this.attackRadius = attackRadius;
        tickCount = -1;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.blastSpiderEntity.getTarget();
        return blastSpiderEntity.getNextAttackStyle() != null
                && blastSpiderEntity.getNextAttackStyle() == NOW_BOOM_STATUS
                && target != null
                && target.isAlive()
                && blastSpiderEntity.distanceTo(target) <= attackRadius + 1;
    }

    @Override
    public void start() {
        blastSpiderEntity.setServerStatus(blastSpiderEntity.getNextAttackStyle());
        blastSpiderEntity.setNextAttackStyle(null);
        tickCount = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return tickCount >= 0 && tickCount < NOW_BOOM_ATTACK_ANIMATION_LENGTH / MS_PER_TICK / 2;
    }

    @Override
    public void tick() {
        if (tickCount == 18 / 2) {
            Vec3 direction = blastSpiderEntity.getViewVector(1.0f);
            if (blastSpiderEntity.getTarget() != null) {
                direction = blastSpiderEntity.getTarget().position();
            }
            direction = direction.subtract(blastSpiderEntity.position()).normalize();
            blastSpiderEntity.setDeltaMovement(direction.x * 0.7, 0.7, direction.z * 0.7);
        }
        if (tickCount == 30 / 2) {
            blastSpiderEntity.setDeltaMovement(0, -1, 0);
        }
        tickCount++;
    }

    @Override
    public void stop() {
        // 动画播放完毕，开始爆炸
        blastSpiderEntity.level().explode(
                blastSpiderEntity,
                blastSpiderEntity.getX(),
                blastSpiderEntity.getY(),
                blastSpiderEntity.getZ(),
                attackRadius,
                Level.ExplosionInteraction.BLOCK
        );
        // 爆炸完毕后消失
        blastSpiderEntity.discard();
        blastSpiderEntity.setServerStatus(STANDBY_STATUS);
        tickCount = -1;
    }
}
