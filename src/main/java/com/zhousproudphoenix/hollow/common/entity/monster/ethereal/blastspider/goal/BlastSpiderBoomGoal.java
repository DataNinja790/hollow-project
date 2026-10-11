package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.goal;

import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import static com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderConfig.*;
import static net.minecraft.server.MinecraftServer.MS_PER_TICK;

public class BlastSpiderBoomGoal extends Goal {
    // 爆炸蜘蛛实例
    private final BlastSpiderEntity blastSpiderEntity;
    // 攻击计数器
    private int tickCount;
    // 攻击范围
    private final float attackRadius;

    public BlastSpiderBoomGoal(BlastSpiderEntity blastSpiderEntity, float attackRadius) {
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
                && blastSpiderEntity.getNextAttackStyle() == BOOM_STATUS
                && target != null
                && target.isAlive()
                && blastSpiderEntity.distanceTo(target) <= 2;
    }

    @Override
    public void start() {
        blastSpiderEntity.setServerStatus(blastSpiderEntity.getNextAttackStyle());
        blastSpiderEntity.setNextAttackStyle(null);
        tickCount = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return tickCount >= 0 && tickCount < BOOM_ATTACK_ANIMATION_LENGTH / MS_PER_TICK / 2;
    }

    @Override
    public void tick() {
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

        blastSpiderEntity.discard();
        blastSpiderEntity.setServerStatus(STANDBY_STATUS);
        tickCount = -1;
    }
}
