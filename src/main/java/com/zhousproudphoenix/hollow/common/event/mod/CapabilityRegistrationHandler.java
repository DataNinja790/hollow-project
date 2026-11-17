package com.zhousproudphoenix.hollow.common.event.mod;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CapabilityRegistrationHandler {
    @SubscribeEvent
    public static void registerCaps(RegisterCapabilitiesEvent event) {
        event.register(AgentAttributeData.class);
    }
}
