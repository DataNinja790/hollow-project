package com.zhousproudphoenix.hollow.client.event.binding;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.registration.ModEntities;
import com.zhousproudphoenix.hollow.entity.monster.ethereal.blastspider.BlastSpiderRenderer;
import com.zhousproudphoenix.hollow.entity.monster.ethereal.dullahan.DullahanRenderer;
import com.zhousproudphoenix.hollow.entity.monster.ethereal.tyrfing.TyrfingRenderer;
import com.zhousproudphoenix.hollow.entity.monster.humanoid.hollow_thug_assault.HollowThugAssaultRenderer;
import com.zhousproudphoenix.hollow.entity.tracker.hollowseeker.HollowSeekerConfig;
import com.zhousproudphoenix.hollow.entity.tracker.hollowseeker.HollowSeekerModel;
import com.zhousproudphoenix.hollow.entity.tracker.hollowseeker.HollowSeekerRenderer;
import com.zhousproudphoenix.hollow.entity.trap.ethercrystal.EtherCrystalRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.zhousproudphoenix.hollow.entity.tracker.hollowseeker.HollowSeekerConfig.HOLLOW_SEEKER_ID;

/**
 * id和渲染器绑定（所有的东西都是这里用id和渲染器绑定）
 */
@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    public static final ModelLayerLocation HOLLOW_SEEKER_LAYER =
            new ModelLayerLocation(
                    new ResourceLocation(Hollow.MOD_ID, HOLLOW_SEEKER_ID),
                    HollowSeekerConfig.MAIN_PART
            );

    /**
     * 原版绑定实体模型的地方
     * @param event 接受的消息
     */
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HOLLOW_SEEKER_LAYER, HollowSeekerModel::createBodyLayer);
    }

    /**
     * 绑定实体的渲染器
     * @param event 接受的消息
     */
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.TYRFING.get(), TyrfingRenderer::new);
        event.registerEntityRenderer(ModEntities.DULLAHAN.get(), DullahanRenderer::new);
        event.registerEntityRenderer(ModEntities.HOLLOW_THUG_ASSAULT.get(), HollowThugAssaultRenderer::new);
        event.registerEntityRenderer(ModEntities.ETHER_CRYSTAL.get(), EtherCrystalRenderer::new);
        event.registerEntityRenderer(ModEntities.BLAST_SPIDER.get(), BlastSpiderRenderer::new);
        event.registerEntityRenderer(ModEntities.HOLLOW_SEEKER.get(), HollowSeekerRenderer::new);
    }
}
