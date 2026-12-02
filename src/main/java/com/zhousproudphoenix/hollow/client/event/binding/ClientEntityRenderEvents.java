package com.zhousproudphoenix.hollow.client.event.binding;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.client.model.ModifiedHeavyBoltModel;
import com.zhousproudphoenix.hollow.client.model.MonsterModel;
import com.zhousproudphoenix.hollow.client.model.EtherealModel;
import com.zhousproudphoenix.hollow.client.renderer.*;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.tyrfing.TyrfingConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.HollowThugAssaultConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerConfig;
import com.zhousproudphoenix.hollow.common.registration.EntitiesRegistration;
import com.zhousproudphoenix.hollow.common.entity.projectile.hollowseeker.HollowSeekerConfig;
import com.zhousproudphoenix.hollow.client.model.HollowSeekerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.zhousproudphoenix.hollow.common.entity.projectile.hollowseeker.HollowSeekerConfig.HOLLOW_SEEKER_ID;

/**
 * id和渲染器绑定（所有的东西都是这里用id和渲染器绑定）
 */
@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEntityRenderEvents {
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
        event.registerEntityRenderer(EntitiesRegistration.TYRFING.get(),
                context -> new MonsterRenderer<>(context, new EtherealModel<>(TyrfingConfig.ENTITY_ID)));
        event.registerEntityRenderer(EntitiesRegistration.DULLAHAN.get(),
                context -> new MonsterRenderer<>(context, new EtherealModel<>(DullahanConfig.DULLAHAN_ID)));
        event.registerEntityRenderer(EntitiesRegistration.BLAST_SPIDER.get(),
                context -> new MonsterRenderer<>(context, new EtherealModel<>(BlastSpiderConfig.BLAST_SPIDER_ID)));

        event.registerEntityRenderer(EntitiesRegistration.HOLLOW_THUG_ASSAULT.get(),
                context -> new MonsterRenderer<>(context, new MonsterModel<>(HollowThugAssaultConfig.HOLLOW_THUG_ASSAULT_ID)));
        event.registerEntityRenderer(EntitiesRegistration.WANTED_ENFORCER.get(),
                context -> new MonsterRenderer<>(context, new MonsterModel<>(WantedEnforcerConfig.WANTED_ENFORCE_ID)));

        event.registerEntityRenderer(EntitiesRegistration.MODIFIED_HEAVY_BOLT.get(),
                context -> new ModifiedHeavyBoltRenderer(context, new ModifiedHeavyBoltModel()));

        event.registerEntityRenderer(EntitiesRegistration.ETHER_CRYSTAL.get(), EtherCrystalRenderer::new);
        event.registerEntityRenderer(EntitiesRegistration.HOLLOW_SEEKER.get(), HollowSeekerRenderer::new);
        event.registerEntityRenderer(EntitiesRegistration.MIDDLEMAN.get(), MiddlemanRenderer::new);
        event.registerEntityRenderer(EntitiesRegistration.HOLLOW_RIFT.get(), HollowRiftRenderer::new);
        event.registerEntityRenderer(EntitiesRegistration.HOLLOW_FISSURE_LEADING.get(), HollowFissureLeadingRenderer::new);
    }
}
