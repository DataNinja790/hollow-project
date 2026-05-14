package com.example.examplemod.entity.tyrfing;

import com.example.examplemod.ExampleMod;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.example.examplemod.entity.ModEntities; // 替换为你实际注册实体的类

// 确保这里的 bus 是 Bus.MOD
@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEventSubscriber {

    @SubscribeEvent
    public static void entityAttributeEvent(EntityAttributeCreationEvent event) {
        // 核心代码：把刚才写的 createAttributes 绑定到你的实体上！
        // ModEntities.TYRFING_ENTITY 是你使用 DeferredRegister 注册出来的 RegistryObject
        event.put(ModEntities.TYRFING.get(), TyrfingEntity.createAttributes().build());
    }
}
