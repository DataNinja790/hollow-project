package com.example.examplemod.entity.tyrfing;

import com.example.examplemod.entity.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// 【极其重要】 value = Dist.CLIENT 表示这里的代码只在客户端运行！
// 如果不加这个，放到服务器上启动就会崩溃！
@Mod.EventBusSubscriber(modid = "examplemod", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // 把你的实体和渲染器绑定起来！
        // ModEntities.TYRFING 是你之前注册出的 RegistryObject
        event.registerEntityRenderer(ModEntities.TYRFING.get(), TyrfingRenderer::new);
    }
}
