package com.zhousproudphoenix.hollow.common.event.handler;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import com.zhousproudphoenix.hollow.common.manager.PlayerManager;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerTickEventHandler {
    // 刷新最近空洞的间隔
    public static final int HOLLOW_EXPLORATION_REFRESH_INTERVAL = 3 * 20;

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
            System.out.println(agentAttributeData);
        }
        // 更新玩家的以太侵蚀负面buff
        PlayerManager.updateEtherBuff(player, agentAttributeData);
        // 更新玩家对于以太侵蚀的状态
        PlayerManager.updateEtherCorruptionState(player, agentAttributeData);
        // 更新玩家的以太侵蚀进度
        PlayerManager.updateEtherCorruption(player, agentAttributeData);
        // 更新搜索距离玩家最近的 tick
        PlayerManager.updateHollowExplorationTickCount(player, agentAttributeData);
    }
}
