package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.base;

import com.zhousproudphoenix.hollow.common.entity.monster.base.BaseMonsterEntity;
import com.zhousproudphoenix.hollow.common.registration.BiomesRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/**
 * 以骸的父类，有以骸的通用逻辑
 */
public abstract class BaseEtherealEntity extends BaseMonsterEntity {
    protected BaseEtherealEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    /**
     * 每一个tick时间执行一次的方法
     */
    @Override
    public void tick() {
        // 调用父类方法，保证 AI 和物理引擎正常工作
        super.tick();
        // 逻辑只在服务端运行，防止客户端同步抖动
        if (this.level().isClientSide) return;
        // 如果死亡了直接返回
        if (!this.isAlive()) return;
        // 获取当前坐标
        BlockPos currentPos = this.blockPosition();
        // 向当前世界查询这个坐标的群系 Holder
        Holder<Biome> currentBiome = this.level().getBiome(currentPos);
        // 判断当前是否是不是空洞群系，如果不是当前实体直接死亡
        if (!currentBiome.is(BiomesRegistration.HOLLOW_BIOME)) {
            this.setHealth(0.0F);
            this.die(this.damageSources().generic());
        }
    }

    /**
     * 下一步的移动打分，如果不是空洞群系就打低分尽可能不出空洞
     * @param pPos      目标方块坐标
     * @param pLevel    世界信息读取器
     * @return          对这次移动的方块打几分
     */
    @Override
    public float getWalkTargetValue(@NotNull BlockPos pPos, LevelReader pLevel) {
        // 获取下一步方块的群系
        Holder<Biome> targetBiome = pLevel.getBiome(pPos);
        if (!targetBiome.is(BiomesRegistration.HOLLOW_BIOME)) {
            // 如果下一步的目标群系不是空洞群系，返回-100.0分，降低走的概率
            return -100.0f;
        }
        // 否则说明下一步是空洞群系，返回100.0分，增加走的概率
        return 100.0f;
    }

    /**
     * 拦截实体出去空洞范围
     * @param pType 移动动力来源
     * @param pPos  移动向量（此次移动的位移量）
     */
    @Override
    public void move(@NotNull MoverType pType, @NotNull Vec3 pPos) {
        // 预测它下一步要到达的物理绝对坐标：当前坐标 + 即将移动的向量
        Vec3 nextPos = this.position().add(pPos);
        // 转换成方块坐标系 (Y轴保持不变，因为我们只拦截水平越界)
        BlockPos nextBlockPos = BlockPos.containing(nextPos.x, this.getY(), nextPos.z);
        // 获取下一步的群系
        Holder<Biome> nextBiome = this.level().getBiome(nextBlockPos);
        if (!nextBiome.is(BiomesRegistration.HOLLOW_BIOME)) {
            // 如果下一步越界了，我们强行把水平方向的移动力(X和Z)砍成 0，保留Y轴防止悬空
            Vec3 blockedMovement = new Vec3(0, pPos.y, 0);
            // 调用父类开始执行
            super.move(pType, blockedMovement);
            return;
        }
        // 没越界，正常移动
        super.move(pType, pPos);
    }
}
