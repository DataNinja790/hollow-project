package com.example.examplemod.common.event.binding;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.registration.ModEntities;
import com.example.examplemod.entity.tyrfing.TyrfingAttributes;
import com.example.examplemod.common.registration.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * id和属性绑定（如果是需要前后端数据一致的在这里绑定）
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEventSubscriber {
    /**
     * 把createAttributes绑定到你的实体上（绑定tyrfing的属性）
     * @param event 接受的消息
     */
    @SubscribeEvent
    public static void entityAttributeEvent(EntityAttributeCreationEvent event) {
        event.put(ModEntities.TYRFING.get(), TyrfingAttributes.createAttributes().build());
    }

    /**
     * 将tyrfing的生成蛋放到创造的物品栏中
     * @param event 接受的消息
     */
    @SubscribeEvent
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        // 检查当前是不是操作的生成蛋的标签页
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            // 将刷怪蛋加进去
            event.accept(ModItems.TYRFING_SPAWN_EGG);
            event.accept(ModItems.UPLOAD_BIOME);
        }
    }
}
