package com.zhousproudphoenix.hollow.common.entity.misc.hollowfissureleading;

import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowrift.HollowRiftConfig;
import com.zhousproudphoenix.hollow.common.manager.HollowManager;
import com.zhousproudphoenix.hollow.common.manager.PlayerManager;
import com.zhousproudphoenix.hollow.common.network.MessagesRegistration;
import com.zhousproudphoenix.hollow.common.network.s2c.AgentAttributeSyncPacket;
import com.zhousproudphoenix.hollow.common.registration.BiomesRegistration;
import com.zhousproudphoenix.hollow.common.savedata.HollowManagerSaveData;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
public class HollowFissureLeadingEntity extends Entity {
    public static final String NBT_TYPE = "fissureType";
    public static final String NBT_TARGET_UUID = "targetUuid";
    public static final String NBT_HOLLOW_CENTER_POS = "hollowCenterPos";
    public static final String NBT_CENTER_X = "hollowCenterPosX";
    public static final String NBT_CENTER_Y = "hollowCenterPosY";
    public static final String NBT_CENTER_Z = "hollowCenterPosZ";
    public static final String NBT_RIFT_STATE = "riftState";

    public static final String HOLLOW_FISSURE_LEADING_ID = "hollow_fissure_leading";
    //传送到空洞外部时，在半径基础上额外增加的缓冲距离（格）
    public static final double EXIT_EXTRA_DISTANCE = 20.0D;
    public static final EntityDataAccessor<Byte> RIFT_STATE =
            SynchedEntityData.defineId(HollowFissureLeadingEntity.class, EntityDataSerializers.BYTE);

    private HollowFissureLeadingType hollowFissureLeadingType;
    private UUID targetUuid;
    private HollowAttributeData hollowAttributeData;
    private BlockPos hollowCenterPos;
    // 客户端插值后的当前半径（格）
    private float clientRadius = HollowRiftConfig.SMALL_RADIUS;
    // 上一 tick 的半径，渲染时按 partialTick 再插一次
    private float clientRadiusOld = HollowRiftConfig.SMALL_RADIUS;
    private int stateCheckCooldown;

    public HollowFissureLeadingEntity(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        setNoGravity(true);
        noPhysics = true;
    }

    public HollowFissureLeadingEntity init(
            HollowFissureLeadingType type,
            UUID targetUuid,
            HollowAttributeData hollowAttributeData,
            BlockPos spawnPos,
            ServerLevel level) {
        this.hollowFissureLeadingType = type;
        this.targetUuid = targetUuid;
        this.hollowAttributeData = hollowAttributeData;
        this.hollowCenterPos = hollowAttributeData.getCenterPos();
        moveTo(spawnPos, 0, 0);
        hollowAttributeData
                .getHollowFissureLeading()
                .computeIfAbsent(type, k -> new HashMap<>())
                .put(getUUID(), spawnPos);
        level.addFreshEntity(this);
        return this;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(RIFT_STATE, HollowFissureLeadingConfig.STATE_SMALL);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            clientRadiusOld = clientRadius;
            clientRadius = Mth.lerp(0.18F, clientRadius, getTargetRadius());
        }
        else {
            if (!hollowAttributeData.getHollowFissureLeading().get(hollowFissureLeadingType).containsKey(getUUID())) {
                discard();
            }
            if (!level().getBiome(blockPosition()).is(BiomesRegistration.HOLLOW_BIOME)) {
                hollowAttributeData.getHollowFissureLeading().get(hollowFissureLeadingType).remove(getUUID());
                if (hollowFissureLeadingType == HollowFissureLeadingType.LINKED) {
                    hollowAttributeData.getHollowFissureLeading().get(hollowFissureLeadingType).remove(targetUuid);
                }
                HollowManagerSaveData.get((ServerLevel) level()).setDirty();
            }
            if (tickCount % 10 == 0) {
                List<Player> players = level().getEntitiesOfClass(Player.class, getBoundingBox());
                for (Player player : players) {
                    switch (hollowFissureLeadingType) {
                        case EXIT -> teleportToExit(player);
                        case RANDOM -> teleportToRandomPoint(player);
                        case LINKED -> teleportToLinkedTarget(player);
                    }
                    AgentAttributeData agentAttributeData = PlayerManager.getAgentAttributeData(player);
                    if (agentAttributeData != null) {
                        agentAttributeData.setHollowTeleportEffectCountdown(20);
                    }
                }
            }
            if (--stateCheckCooldown > 0) return;
            stateCheckCooldown = HollowRiftConfig.STATE_CHECK_INTERVAL;
            Player nearest = level().getNearestPlayer(this, HollowRiftConfig.PORTAL_EXIT_DISTANCE);
            if (getRiftState() == HollowRiftConfig.STATE_SMALL) {
                if (nearest != null && distanceTo(nearest) <= HollowRiftConfig.PORTAL_ENTER_DISTANCE) {
                    setRiftState(HollowRiftConfig.STATE_PORTAL);
                }
            }
            else {
                if (nearest == null || distanceTo(nearest) > HollowRiftConfig.PORTAL_EXIT_DISTANCE) {
                    setRiftState(HollowRiftConfig.STATE_SMALL);
                }
            }
        }
    }

    private void teleportToExit(Player player) {
        double cx = hollowAttributeData.getCenterPos().getX() + 0.5;
        double cz = hollowAttributeData.getCenterPos().getZ() + 0.5;
        double px = player.getX();
        double pz = player.getZ();
        double dx = px - cx;
        double dz = pz - cz;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.1D) {
            dx = 1.0D;
            dz = 0.0D;
            distance = 1.0D;
        }
        double dirX = dx / distance;
        double dirZ = dz / distance;
        double targetDistance = hollowAttributeData.getRadius() + EXIT_EXTRA_DISTANCE;
        double targetX = cx + (dirX * targetDistance);
        double targetZ = cz + (dirZ * targetDistance);
        ServerLevel serverLevel = (ServerLevel) level();
        int blockX = (int) Math.floor(targetX);
        int blockZ = (int) Math.floor(targetZ);
        int baseHeight = serverLevel.getChunkSource().getGenerator().getBaseHeight(
                blockX, blockZ,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, // 忽略树叶
                serverLevel,
                serverLevel.getChunkSource().randomState()
        );
        double finalY = baseHeight + 1.0;
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        for (int y = baseHeight + 2; y >= baseHeight - 10; y--) {
            mutablePos.set(blockX, y, blockZ);
            if (!serverLevel.getBlockState(mutablePos).isAir() &&
                    serverLevel.getBlockState(mutablePos.above()).isAir() &&
                    serverLevel.getBlockState(mutablePos.above(2)).isAir()) {
                finalY = y + 1.0;
                break;
            }
        }
        player.teleportTo(targetX, finalY, targetZ);
        player.fallDistance = 0.0F;
    }

    private void teleportToRandomPoint(Player player) {
        ServerLevel serverLevel = (ServerLevel) level();
        BlockPos targetPos = HollowManager.getRandomBlockPosInHollow(serverLevel,
                hollowAttributeData.getCenterPos(),
                hollowAttributeData.getRadius());
        player.teleportTo(targetPos.getX(), targetPos.getY(), targetPos.getZ());
        player.fallDistance = 0.0F;
    }

    private void teleportToLinkedTarget(Player player) {
        BlockPos targetPos = hollowAttributeData
                .getHollowFissureLeading()
                .get(HollowFissureLeadingType.LINKED)
                .get(targetUuid);
        double spawnX = targetPos.getX() + 0.5D;
        double spawnZ = targetPos.getZ() + 0.5D + 2.0D; // 往 Z 轴正方向偏移 2 格
        double spawnY = targetPos.getY();
        double dx = (targetPos.getX() + 0.5D) - spawnX;
        double dz = (targetPos.getZ() + 0.5D) - spawnZ;
        float yaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        player.teleportTo(spawnX, spawnY, spawnZ);
        player.setYRot(yaw);
        player.setXRot(0);
        player.fallDistance = 0.0F;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
        if (pCompound.contains(NBT_TYPE)) {
            hollowFissureLeadingType = HollowFissureLeadingType.byId(pCompound.getInt(NBT_TYPE));
        }
        if (pCompound.hasUUID(NBT_TARGET_UUID)) {
            targetUuid = pCompound.getUUID(NBT_TARGET_UUID);
        }
        if (pCompound.contains(NBT_HOLLOW_CENTER_POS, Tag.TAG_COMPOUND)) {
            CompoundTag centerTag = pCompound.getCompound(NBT_HOLLOW_CENTER_POS);
            hollowCenterPos = new BlockPos(
                    centerTag.getInt(NBT_CENTER_X),
                    centerTag.getInt(NBT_CENTER_Y),
                    centerTag.getInt(NBT_CENTER_Z));
        }
        if (pCompound.contains(NBT_RIFT_STATE)) {
            this.setRiftState(pCompound.getByte(NBT_RIFT_STATE));
        }
        this.clientRadius = this.getTargetRadius();
        this.clientRadiusOld = this.clientRadius;
        ServerLevel serverLevel = (ServerLevel) level();
        List<HollowAttributeData> hollowDataList = HollowManagerSaveData
                .get(serverLevel)
                .getHollowManagerData()
                .getHollowAttributeDataList();
        for (HollowAttributeData hollowData : hollowDataList) {
            if (hollowData.getCenterPos().equals(hollowCenterPos)) {
                hollowAttributeData = hollowData;
                break;
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag pCompound) {
        if (hollowFissureLeadingType != null) {
            pCompound.putInt(NBT_TYPE, this.hollowFissureLeadingType.getId());
        }
        if (targetUuid != null) {
            pCompound.putUUID(NBT_TARGET_UUID, this.targetUuid);
        }
        if (hollowCenterPos != null) {
            CompoundTag centerTag = new CompoundTag();
            centerTag.putInt(NBT_CENTER_X, hollowCenterPos.getX());
            centerTag.putInt(NBT_CENTER_Y, hollowCenterPos.getY());
            centerTag.putInt(NBT_CENTER_Z, hollowCenterPos.getZ());
            pCompound.put(NBT_HOLLOW_CENTER_POS, centerTag);
        }
        pCompound.putByte(NBT_RIFT_STATE, this.getRiftState());
    }

    @Override
    public boolean isInvulnerableTo(@NotNull DamageSource source) {
        return true;
    }

    public byte getRiftState() {
        return this.entityData.get(RIFT_STATE);
    }

    public void setRiftState(byte pState) {
        this.entityData.set(RIFT_STATE, pState);
    }

    public float getTargetRadius() {
        return this.getRiftState() == HollowRiftConfig.STATE_PORTAL
                ? HollowRiftConfig.PORTAL_RADIUS
                : HollowRiftConfig.SMALL_RADIUS;
    }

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

    @Override
    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public void remove() {
        System.out.println("执行清除");
        hollowAttributeData.getHollowFissureLeading().get(hollowFissureLeadingType).remove(getUUID());
        if (hollowFissureLeadingType == HollowFissureLeadingType.LINKED) {
            hollowAttributeData.getHollowFissureLeading().get(hollowFissureLeadingType).remove(targetUuid);
        }
        HollowManagerSaveData.get((ServerLevel) level()).setDirty();
        System.out.println(hollowAttributeData.getHollowFissureLeading().get(hollowFissureLeadingType));
    }
}
