package com.zhousproudphoenix.hollow.common.event.forge;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import com.zhousproudphoenix.hollow.common.manager.HollowManager;
import com.zhousproudphoenix.hollow.common.manager.PlayerManager;
import com.zhousproudphoenix.hollow.common.network.MessagesRegistration;
import com.zhousproudphoenix.hollow.common.network.s2c.AgentAttributeSyncPacket;
import com.zhousproudphoenix.hollow.common.teleport.TeleportSessions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerTickEventHandler {
    // 更新最近空洞数据的间隔
    public static final int HOLLOW_EXPLORATION_REFRESH_INTERVAL = 3 * 20;
    // 判断当前是否在空洞边界的时间间隔
    public static final int HOLLOW_BOUNDARY_REFRESH_COOLDOWN = 10;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        // PlayerTickEvent 每 tick 触发 START 和 END 两次，只处理 END。
        // 之前没有这个判断：倒计时每 tick 掉 2（特效只播 0.5 秒、进度一顿一顿），
        // 侵蚀/探索计数等其他每 tick 逻辑也都在跑双倍。
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (!PlayerManager.isValidServerPlayerInOverworld(player)) {
            return;
        }
        AgentAttributeData agentAttributeData = PlayerManager.getAgentAttributeData(player);
        if (agentAttributeData == null) {
            return;
        }
        // 获取当前玩家的更新搜索距离玩家最近的tick计数
        long hollowExplorationTickCount = agentAttributeData.getHollowExplorationTickCount();
        // 更新玩家离玩家最近的空洞数据
        if (hollowExplorationTickCount == HOLLOW_EXPLORATION_REFRESH_INTERVAL) {
            PlayerManager.updateNearestHollow(player, agentAttributeData);
        }
        // 更新玩家的以太侵蚀负面buff
        PlayerManager.updateEtherBuff(player, agentAttributeData);
        // 更新玩家对于以太侵蚀的状态
        PlayerManager.updateEtherCorruptionState(player, agentAttributeData);
        // 更新玩家的以太侵蚀进度
        PlayerManager.updateEtherCorruption(player, agentAttributeData);
        // 更新搜索距离玩家最近的 tick
        PlayerManager.updateHollowExplorationTickCount(player, agentAttributeData);
        // 判断玩家是否在空洞附近，如果在就开始传送过场（传送本身在过场中段才执行）
        if (player.tickCount % HOLLOW_BOUNDARY_REFRESH_COOLDOWN == 0) {
            HollowAttributeData hollowData = agentAttributeData.getNearestHollow();
            if (hollowData != null && PlayerManager.isOnHollowBoundary(player, hollowData)) {
                BlockPos target = HollowManager.getRandomBlockPosInHollow(
                        (ServerLevel) player.level(), hollowData.getCenterPos(), hollowData.getRadius());
                TeleportSessions.begin((ServerPlayer) player,
                        target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D);
            }
        }
        // 过场期间：钉住玩家、到时传送、到时收尾
        TeleportSessions.tick((ServerPlayer) player);
    }
}
