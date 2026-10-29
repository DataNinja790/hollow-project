package com.zhousproudphoenix.hollow.client.renderer;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowrift.HollowRiftEntity;
import com.zhousproudphoenix.hollow.common.registration.EntitiesRegistration;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 空洞裂隙的"空渲染器"。
 *
 * <p>裂隙的外观完全由 {@code ClientForgeEvents#drawRifts} 用自定义着色器绘制
 * （静态 quad + billboard uniform），所以这里什么都不画。
 *
 * <p>但仍然必须注册一个渲染器：否则实体渲染分发器在客户端找不到对应渲染器，
 * 会遇到 null 而报错。
 */
public class HollowRiftRenderer extends EntityRenderer<HollowRiftEntity> {

    private static final ResourceLocation EMPTY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Hollow.MOD_ID, "textures/entity/empty.png");

    public HollowRiftRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(HollowRiftEntity pEntity) {
        return EMPTY_TEXTURE;
    }

    /** 只在注册事件里把渲染器挂上去 */
    @Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registrar {
        private Registrar() {
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(EntitiesRegistration.HOLLOW_RIFT.get(), HollowRiftRenderer::new);
        }
    }
}
