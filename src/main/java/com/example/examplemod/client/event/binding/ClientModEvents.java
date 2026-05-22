package com.example.examplemod.client.event.binding;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.registration.ModEntities;
import com.example.examplemod.entity.dullahan.DullahanEntity;
import com.example.examplemod.entity.dullahan.DullahanRenderer;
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
    /**
     * 绑定实体的渲染器
     * @param event 接受的消息
     */
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TYRFING.get(), TyrfingRenderer::new);
        event.registerEntityRenderer(ModEntities.DULLAHAN.get(), DullahanRenderer::new);
    }
}
