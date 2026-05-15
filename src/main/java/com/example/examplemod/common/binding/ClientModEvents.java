package com.example.examplemod.common.binding;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.registration.ModEntities;
import com.example.examplemod.entity.tyrfing.TyrfingRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * id和渲染器绑定（所有的东西都是这里用id和渲染器绑定）
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // 把你的实体和渲染器绑定起来
        // ModEntities.TYRFING是你之前注册出的 RegistryObject
        event.registerEntityRenderer(ModEntities.TYRFING.get(), TyrfingRenderer::new);
    }
}
