package com.example.examplemod.common.binding;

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
    @SubscribeEvent
    public static void entityAttributeEvent(EntityAttributeCreationEvent event) {
        // 把createAttributes绑定到你的实体上
        // ModEntities.TYRFING_ENTITY 使用 DeferredRegister注册出来的RegistryObject
        event.put(ModEntities.TYRFING.get(), TyrfingAttributes.createAttributes().build());
    }

    @SubscribeEvent
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        // 检查当前是不是我们要加入的那个标签页
        // 这里以原版的“生成蛋”栏为例
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            // 将你的刷怪蛋加进去
            event.accept(ModItems.TYRFING_SPAWNEGG);
        }
    }
}
