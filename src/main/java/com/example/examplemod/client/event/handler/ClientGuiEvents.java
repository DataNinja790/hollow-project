package com.example.examplemod.client.event.handler;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.data.AgentAttributeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.example.examplemod.common.data.capability.AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientGuiEvents {
    @SubscribeEvent
    public static void onRenderGui(RenderGuiOverlayEvent.Post event) {
        // 确保渲染的是主 GUI 层 (避免在 F3 菜单或聊天框里也显示)
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;
        // 获取玩家的以太侵蚀
        long etherCorruption = player.getCapability(AGENT_ATTRIBUTE_CAPABILITY)
                .map(AgentAttributeData::getEtherCorruption)
                .orElse(1L);
    }
}
