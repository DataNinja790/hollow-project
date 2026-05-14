package com.example.examplemod.entity.common;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.entity.tyrfing.TyrfingAttributes;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 实体和属性绑定
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEventSubscriber {
    @SubscribeEvent
    public static void entityAttributeEvent(EntityAttributeCreationEvent event) {
        // 把createAttributes绑定到你的实体上
        // ModEntities.TYRFING_ENTITY 使用 DeferredRegister注册出来的RegistryObject
        event.put(ModEntities.TYRFING.get(), TyrfingAttributes.createAttributes().build());
    }
}
