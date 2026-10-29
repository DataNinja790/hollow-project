package com.zhousproudphoenix.hollow.common.entity.misc.hollowrift;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

/**
 * 空洞裂隙。
 *
 * <p>本身不画任何东西 —— 它是一个"数据 + 状态"的载体，真正的绘制在
 * {@code client/event/handler/ClientForgeEvents} 里用自定义着色器完成（和空洞本体一致的做法）。
 *
 * <p>两个状态：
 * <ul>
 *   <li>{@link HollowRiftConfig#STATE_SMALL}：浮空的一小团（直径约 1 格）</li>
 *   <li>{@link HollowRiftConfig#STATE_PORTAL}：玩家靠近后胀开成一扇门（直径约 1.8 格）</li>
 * </ul>
 * 半径在客户端做插值，所以状态切换是平滑长大/缩小，不会瞬切。
 */
public class HollowRiftEntity extends Entity {

    /** 同步给客户端的状态：0 = 小态，1 = 门态 */
    public static final EntityDataAccessor<Byte> RIFT_STATE =
            SynchedEntityData.defineId(HollowRiftEntity.class, EntityDataSerializers.BYTE);

    /** 客户端插值后的当前半径（格） */
    private float clientRadius = HollowRiftConfig.SMALL_RADIUS;
    /** 上一 tick 的半径，渲染时按 partialTick 再插一次 */
    private float clientRadiusOld = HollowRiftConfig.SMALL_RADIUS;

    private int stateCheckCooldown;

    public HollowRiftEntity(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        // 浮在空中：不受重力、不做方块碰撞
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(RIFT_STATE, HollowRiftConfig.STATE_SMALL);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) {
            // 客户端只负责把半径插值到同步过来的目标状态
            this.clientRadiusOld = this.clientRadius;
            this.clientRadius = Mth.lerp(0.18F, this.clientRadius, this.getTargetRadius());
            return;
        }

        // 服务端：隔一段时间看一次最近的玩家，带迟滞避免边界反复切换
        if (--this.stateCheckCooldown > 0) return;
        this.stateCheckCooldown = HollowRiftConfig.STATE_CHECK_INTERVAL;

        Player nearest = this.level().getNearestPlayer(this, HollowRiftConfig.PORTAL_EXIT_DISTANCE);

        if (this.getRiftState() == HollowRiftConfig.STATE_SMALL) {
            if (nearest != null && this.distanceTo(nearest) <= HollowRiftConfig.PORTAL_ENTER_DISTANCE) {
                this.setRiftState(HollowRiftConfig.STATE_PORTAL);
            }
        } else {
            if (nearest == null || this.distanceTo(nearest) > HollowRiftConfig.PORTAL_EXIT_DISTANCE) {
                this.setRiftState(HollowRiftConfig.STATE_SMALL);
            }
        }
    }

    /** 同步状态的读 */
    public byte getRiftState() {
        return this.entityData.get(RIFT_STATE);
    }

    /** 同步状态的写 */
    public void setRiftState(byte pState) {
        this.entityData.set(RIFT_STATE, pState);
    }

    /** 当前状态对应的目标半径 */
    public float getTargetRadius() {
        return this.getRiftState() == HollowRiftConfig.STATE_PORTAL
                ? HollowRiftConfig.PORTAL_RADIUS
                : HollowRiftConfig.SMALL_RADIUS;
    }

    /** 渲染用的半径：小态/门态之间插值后的值 */
    public float getRiftRadius(float pPartialTick) {
        return Mth.lerp(pPartialTick, this.clientRadiusOld, this.clientRadius);
    }

    @Override
    public boolean hurt(@NotNull DamageSource pSource, float pAmount) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected float getEyeHeight(@NotNull Pose pPose, @NotNull EntityDimensions pDimensions) {
        return pDimensions.height * 0.5F;
    }

    @Override
    public @NotNull EntityDimensions getDimensions(@NotNull Pose pPose) {
        return EntityDimensions.scalable(HollowRiftConfig.WIDTH, HollowRiftConfig.HEIGHT);
    }

    /**
     * 用来做视锥裁剪的包围盒。
     *
     * <p>实际绘制的是一个大 quad（半边长 = 半径 × 2，还要装下辉光和飘离的小黑球），
     * 比实体自身的碰撞箱大得多，所以这里必须放大，否则靠近视野边缘时会被整块裁掉。
     */
    @Override
    public @NotNull AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(HollowRiftConfig.PORTAL_RADIUS * 2.2D);
    }

    /** 多远之内才需要渲染（和原来在 RenderLevelStageEvent 里的剔除距离保持一致） */
    @Override
    public boolean shouldRenderAtSqrDistance(double pDistance) {
        return pDistance < 128.0D * 128.0D;
    }

    @Override
    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
        if (pCompound.contains("RiftState")) {
            this.setRiftState(pCompound.getByte("RiftState"));
        }
        this.clientRadius = this.getTargetRadius();
        this.clientRadiusOld = this.clientRadius;
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag pCompound) {
        pCompound.putByte("RiftState", this.getRiftState());
    }
}
