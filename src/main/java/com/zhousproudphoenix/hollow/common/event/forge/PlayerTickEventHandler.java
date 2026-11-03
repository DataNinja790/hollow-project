package com.zhousproudphoenix.hollow.common.event.forge;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import com.zhousproudphoenix.hollow.common.manager.PlayerManager;
import com.zhousproudphoenix.hollow.common.network.MessagesRegistration;
import com.zhousproudphoenix.hollow.common.network.s2c.AgentAttributeSyncPacket;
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
        // 判断玩家是否在空洞附近，如果在就传送
        if (player.tickCount % HOLLOW_BOUNDARY_REFRESH_COOLDOWN == 0) {
            HollowAttributeData hollowData = agentAttributeData.getNearestHollow();
            if (hollowData != null && PlayerManager.isOnHollowBoundary(player, hollowData)) {
                PlayerManager.teleportPlayerIntoHollow(player, hollowData);
            }
        }
        if (agentAttributeData.getHollowTeleportEffectCountdown() > 0) {
            System.out.println(agentAttributeData.getHollowTeleportEffectCountdown());
            MessagesRegistration.sendToPlayer(new AgentAttributeSyncPacket(agentAttributeData), (ServerPlayer) player);
            agentAttributeData.decrementHollowTeleportEffectCountdown();
        }
    }
}
