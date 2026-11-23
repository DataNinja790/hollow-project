package com.zhousproudphoenix.hollow.common.manager;

import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import com.zhousproudphoenix.hollow.common.data.EtherCorruptionState;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import com.zhousproudphoenix.hollow.common.registration.BiomesRegistration;
import com.zhousproudphoenix.hollow.common.registration.BlocksRegistration;
import com.zhousproudphoenix.hollow.common.registration.EffectsRegistration;
import com.zhousproudphoenix.hollow.common.network.MessagesRegistration;
import com.zhousproudphoenix.hollow.common.savedata.HollowManagerSaveData;
import com.zhousproudphoenix.hollow.common.network.s2c.AgentAttributeSyncPacket;
import com.zhousproudphoenix.hollow.common.util.MathUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nullable;

import java.util.EnumSet;
import java.util.List;

import static com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY;

public class PlayerManager {
    // 以太侵蚀阈值，到达后玩家获得以太侵蚀负面buff
    public static final long ETHER_CORRUPTION_THRESHOLD = 2;
    // 以太侵蚀 Buff 持续时间（-1 代表无限持续）
    public static final int ETHER_CORRUPTION_DURATION = -1;
    // 以太侵蚀 Buff 等级
    public static final int ETHER_CORRUPTION_AMPLIFIER = 0;
    // 是否是环境效果
    public static final boolean ETHER_CORRUPTION_IS_AMBIENT = false;
    // 是否显示药水粒子效果
    public static final boolean ETHER_CORRUPTION_IS_VISIBLE = true;
    // 是否在玩家屏幕右上角显示 Buff 图标
    public static final boolean ETHER_CORRUPTION_SHOW_ICON = true;
    // 以太侵蚀度的默认值
    public static final long DEFAULT_ETHER_CORRUPTION = 0L;
    // 以太侵蚀Tick计数器的默认值
    public static final long DEFAULT_ETHER_CORRUPTION_TICK_COUNT = 0L;

    /**
     * 判断玩家对象是否有效（非空、未死亡），且处于服务端的主世界环境。
     * @param player 玩家对象
     * @return 满足条件返回 true，否则返回 false
     */
    public static boolean isValidServerPlayerInOverworld(Player player) {
        return player != null
                && !player.isDeadOrDying()
                && !player.level().isClientSide()
                && player.level().dimension().equals(Level.OVERWORLD);
    }

    /**
     * 获取绑定在玩家上的 AgentAttributeData 属性
     * @param player 玩家对象
     * @return AgentAttributeData 属性类
     */
    @Nullable
    public static AgentAttributeData getAgentAttributeData(Player player) {
        if (!isValidServerPlayerInOverworld(player)) {
            return null;
        }
        LazyOptional<AgentAttributeData> optional = player.getCapability(AGENT_ATTRIBUTE_CAPABILITY);
        if (optional.isPresent()) {
            return optional.orElseThrow(IllegalStateException::new);
        }
        return null;
    }

    /**
     * 刷新距离玩家最近的空洞信息
     * @param player 玩家对象
     */
    public static void updateNearestHollow(Player player, AgentAttributeData agentAttributeData) {
        if (!isValidServerPlayerInOverworld(player) || agentAttributeData == null) {
            return;
        }
        HollowAttributeData nearestHollow = null;
        double minDistance = Double.MAX_VALUE;
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerLevel overworld = server.overworld();
        // 获取存储的空洞数据列表
        List<HollowAttributeData> hollowAttributeDataList =
                HollowManagerSaveData.get(overworld)
                        .getHollowManagerData()
                        .getHollowAttributeDataList();
        // 循环找离玩家最近并且已经加载了的空洞中心
        for (HollowAttributeData hollowAttributeData : hollowAttributeDataList) {
            double distance = MathUtil.getHorizontalDistanceSqr(player.blockPosition(), hollowAttributeData.getCenterPos());
            if (distance < minDistance) {
                nearestHollow = hollowAttributeData;
                minDistance = distance;
            }
        }
        if (nearestHollow != null) {
            agentAttributeData.setNearestHollow(nearestHollow);
            // 修改当前空洞范围内的群系并刷新特定的矿石
            HollowManager.forceSetBiomeInCylinder(
                    overworld,
                    nearestHollow.getCenterPos(),
                    nearestHollow.getRadius(),
                    BiomesRegistration.HOLLOW_BIOME,
                    BlocksRegistration.PORCEIUME_ORE_BLOCK.get().defaultBlockState(),
                    0.005f
            );
            // 通知前端画空洞特效
            MessagesRegistration.sendToPlayer(new AgentAttributeSyncPacket(agentAttributeData), (ServerPlayer) player);
        }
        agentAttributeData.setHollowExplorationTickCount(0L);
    }

    /**
     * 更新玩家身上的以太侵蚀负面buff
     * @param player 玩家对象
     */
    public static void updateEtherBuff(Player player, AgentAttributeData agentAttributeData) {
        if (!isValidServerPlayerInOverworld(player) || agentAttributeData == null) {
            return;
        }
        MobEffect effect = EffectsRegistration.ETHER_CORRUPTION.get();
        MobEffectInstance instance = player.getEffect(effect);
        int etherCorruptionLevel = agentAttributeData.getEtherCorruptionLevel();
        if (etherCorruptionLevel >= 0 && etherCorruptionLevel <= 4) {
            if (instance == null) {
                player.addEffect(new MobEffectInstance(
                        effect,
                        ETHER_CORRUPTION_DURATION,
                        etherCorruptionLevel,
                        ETHER_CORRUPTION_IS_AMBIENT,
                        ETHER_CORRUPTION_IS_VISIBLE,
                        ETHER_CORRUPTION_SHOW_ICON
                ));
            }
            else if (instance.getAmplifier() != etherCorruptionLevel) {
                player.removeEffect(effect);
                player.addEffect(new MobEffectInstance(
                        effect,
                        ETHER_CORRUPTION_DURATION,
                        etherCorruptionLevel,
                        ETHER_CORRUPTION_IS_AMBIENT,
                        ETHER_CORRUPTION_IS_VISIBLE,
                        ETHER_CORRUPTION_SHOW_ICON
                ));
            }
        }
        else if (etherCorruptionLevel < 0) {
            player.removeEffect(effect);
        }
    }

    /**
     * 更新是否受到以太侵蚀
     * @param player 玩家对象
     * @param agentAttributeData 绑定在玩家对象上的空洞相关属性
     */
    public static void updateEtherCorruptionState(Player player, AgentAttributeData agentAttributeData) {
        if (!isValidServerPlayerInOverworld(player) || agentAttributeData == null) {
            return;
        }
        EtherCorruptionState state = agentAttributeData.getEtherCorruptionState();
        if (state == null || state == EtherCorruptionState.STAGNANT) {
            return;
        }
        if (player.level().getBiome(player.blockPosition()).is(BiomesRegistration.HOLLOW_BIOME)) {
            agentAttributeData.setEtherCorruptionState(EtherCorruptionState.INCREASING);
        }
        else {
            agentAttributeData.setEtherCorruptionState(EtherCorruptionState.DECREASING);
        }
    }

    /**
     * 更新玩家的以太侵蚀度
     * @param player 玩家
     * @param agentAttributeData 绑定在玩家对象上的空洞相关属性
     */
    public static void updateEtherCorruption(Player player, AgentAttributeData agentAttributeData) {
        if (!isValidServerPlayerInOverworld(player) || agentAttributeData == null) {
            return;
        }
        EtherCorruptionState state = agentAttributeData.getEtherCorruptionState();
        if (state == null || state == EtherCorruptionState.STAGNANT) {
            return;
        }
        long etherCorruption = agentAttributeData.getEtherCorruption();
        if (state == EtherCorruptionState.DECREASING) {
            // 减少以太侵蚀状态
            if (agentAttributeData.getEtherCorruptionLevel() == -1) {
                return;
            }
            if (etherCorruption == 0) {
                agentAttributeData.decrementEtherCorruptionLevel();
                agentAttributeData.setEtherCorruption(100);
            }
            if (agentAttributeData.getRemoveEtherCorruptionTickCount() == 100) {
                agentAttributeData.setRemoveEtherCorruptionTickCount(0);
                agentAttributeData.decrementEtherCorruption();
            }
            agentAttributeData.incrementRemoveEtherCorruptionTickCount();
        }
        else {
            // 增加以太侵蚀状态
            if (agentAttributeData.getEtherCorruptionLevel() == 4) {
                return;
            }
            if (etherCorruption == 100) {
                agentAttributeData.incrementEtherCorruptionLevel();
                agentAttributeData.setEtherCorruption(0);
            }
            long etherCorruptionTickCount = agentAttributeData.getEtherCorruptionTickCount();
            long etherCorruptionTickThreshold = agentAttributeData.getEtherCorruptionTickThreshold();
            if (etherCorruptionTickCount >= etherCorruptionTickThreshold * getTotalEtherRes(agentAttributeData)) {
                agentAttributeData.setEtherCorruptionTickCount(0);
                agentAttributeData.incrementEtherCorruption();
            }
            agentAttributeData.incrementEtherCorruptionTickCount();
        }
    }

    /**
     * 更新搜索距离玩家最近的 tick
     * @param player 玩家
     * @param agentAttributeData 绑定在玩家对象上的空洞相关属性
     */
    public static void updateHollowExplorationTickCount(Player player, AgentAttributeData agentAttributeData) {
        if (!isValidServerPlayerInOverworld(player) || agentAttributeData == null) {
            return;
        }
        agentAttributeData.incrementHollowExplorationTickCount();
    }

    /**
     * 清空玩家所有以太侵蚀相关状态，并移除以太侵蚀 buff
     * @param player 玩家对象
     */
    public static void clearEtherCorruption(Player player, AgentAttributeData agentAttributeData) {
        if (!isValidServerPlayerInOverworld(player) || agentAttributeData == null) {
            return;
        }
        if (player.hasEffect(EffectsRegistration.ETHER_CORRUPTION.get())) {
            player.removeEffect(EffectsRegistration.ETHER_CORRUPTION.get());
        }
        agentAttributeData.setEtherCorruptionTickCount(DEFAULT_ETHER_CORRUPTION);
        agentAttributeData.setEtherCorruption(DEFAULT_ETHER_CORRUPTION_TICK_COUNT);
    }

    /**
     * 设置玩家以太侵蚀状态为不可修改
     * @param agentAttributeData 玩家属性
     */
    public static void setEtherCorruptionStagnant(AgentAttributeData agentAttributeData) {
        if (agentAttributeData == null) {
            return;
        }
        agentAttributeData.setEtherCorruptionState(EtherCorruptionState.STAGNANT);
    }

    /**
     * 设置玩家以太侵蚀状态为减少
     * @param agentAttributeData 玩家属性
     */
    public static void setEtherCorruptionDecreasing(AgentAttributeData agentAttributeData) {
        if (agentAttributeData == null) {
            return;
        }
        agentAttributeData.setEtherCorruptionState(EtherCorruptionState.DECREASING);
    }

    /**
     * 获取玩家当前生效的总以太抗性
     * @param agentAttributeData 玩家属性
     * @return 总以太抗性
     */
    public static float getTotalEtherRes(AgentAttributeData agentAttributeData) {
        return agentAttributeData.getEtherRes() + agentAttributeData.getCachedArmorEtherRes();
    }

    /**
     * 判断玩家是否在空洞边界附近
     * @param player 玩家对象
     * @param hollowData 空洞对象
     * @return 是否在边界
     */
    public static boolean isOnHollowBoundary(Player player, HollowAttributeData hollowData) {
        if (player == null || hollowData == null) {
            return false;
        }
        BlockPos centerPos = hollowData.getCenterPos();
        double interiorTolerance = 8.0D;
        double exteriorTolerance = 3.0D;
        double distanceSqr = player.distanceToSqr(centerPos.getX(), centerPos.getY(), centerPos.getZ());
        double radius = hollowData.getRadius();
        return (radius + exteriorTolerance) * (radius + exteriorTolerance) >= distanceSqr
                && distanceSqr >= (radius - interiorTolerance) * (radius - interiorTolerance);
    }

    /**
     * 将玩家传送到空洞内部
     * @param player 玩家对象
     * @param hollowData 空洞对象
     */
    public static void teleportPlayerIntoHollow(Player player, HollowAttributeData hollowData) {
        if (!PlayerManager.isValidServerPlayerInOverworld(player) || hollowData == null) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) player.level();
        BlockPos teleportPos = HollowManager.getRandomBlockPosInHollow(
                serverLevel,
                hollowData.getCenterPos(),
                hollowData.getRadius()
        );
        player.teleportTo(
                serverLevel,
                teleportPos.getX(),
                teleportPos.getY(),
                teleportPos.getZ(),
                EnumSet.noneOf(RelativeMovement.class),
                player.getYRot(),
                player.getXRot()
        );
    }
}
