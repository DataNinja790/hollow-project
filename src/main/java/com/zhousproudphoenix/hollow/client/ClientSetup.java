package com.zhousproudphoenix.hollow.client;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.client.screen.HollowCraftingTableScreen;
import com.zhousproudphoenix.hollow.common.registration.MenusRegistration;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(
        modid = Hollow.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void registerScreens(FMLClientSetupEvent event) {
        // 必须 enqueueWork，否则 RegistryObject 可能还没填充
        event.enqueueWork(() -> {
            MenuScreens.register(
                    MenusRegistration.HOLLOW_CRAFTING_TABLE.get(),
                    HollowCraftingTableScreen::new
            );
        });
    }
}