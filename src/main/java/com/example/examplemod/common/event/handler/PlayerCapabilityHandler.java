package com.example.examplemod.common.event.handler;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.data.capability.AgentAttributeCapability;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerCapabilityHandler {
    // 获取自定义属性的令牌
    public static final ResourceLocation AGENT_ATTRIBUTE_ID =
            new ResourceLocation(ExampleMod.MOD_ID, "agent_attributes");

    /**
     * 绑定自定义属性到实体
     * @param event 绑定事件
     */
    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            // 挂载属性到玩家身上
            event.addCapability(AGENT_ATTRIBUTE_ID, new AgentAttributeCapability());
        }
    }
}
