package com.example.examplemod.client.event.handler;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.client.data.ClientState;
import com.example.examplemod.common.data.AgentAttributeData;
import com.example.examplemod.common.data.capability.AgentAttributeCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEventHandler {
    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientState.clear();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        // 清空旧列表数据
        ClientState.getHollowAttributeDataSet().clear();
        // 遍历所有玩家，把要渲染的空洞数据提出来，并用set去重
        if (Minecraft.getInstance().level != null) {
            for (Player player : Minecraft.getInstance().level.players()) {
                if (!player.isAlive()) continue;
                player.getCapability(AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY).ifPresent(data -> {
                    // 判断当前玩家的距离最近的空洞属性存不存在
                    if (data.getNearestHollow() != null) {
                        // 存在则添加到待渲染列表中
                        ClientState.getHollowAttributeDataSet().add(data.getNearestHollow());
                    }
                });
            }
        }
    }
}
