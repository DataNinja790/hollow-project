package com.zhousproudphoenix.hollow.client.event.binding;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability;
import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowfissureleading.HollowFissureLeadingType;
import com.zhousproudphoenix.hollow.common.registration.ItemsRegistration;
import com.zhousproudphoenix.hollow.common.util.MathUtil;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 客户端物品渲染及属性注册
 */
@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientItemRenderEvents {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // 注册自定义指南针的 "angle" 属性
            ItemProperties.register(ItemsRegistration.HOLLOW_FISSURE_COMPASS.get(), new ResourceLocation("angle"),
                    new CompassItemPropertyFunction((level, stack, entity) -> {
                        if (!(entity instanceof Player player)) return null;
                        AgentAttributeData data = player
                                .getCapability(AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY)
                                .resolve().orElse(null);
                        if (data == null || data.getNearestHollow() == null) return null;

                        HollowAttributeData hollow = data.getNearestHollow();
                        BlockPos center = hollow.getCenterPos();
                        double radius = hollow.getRadius();
                        if (player.distanceToSqr(center.getX(), player.getY(), center.getZ()) > radius * radius) {
                            return null;
                        }

                        Map<UUID, BlockPos> exits = hollow.getHollowFissureLeading()
                                .get(HollowFissureLeadingType.EXIT);
                        if (exits == null) return null;

                        BlockPos near = null;
                        double min = Double.MAX_VALUE;
                        for (BlockPos pos : exits.values()) {
                            double d = player.distanceToSqr(Vec3.atCenterOf(pos));
                            if (d < min) { min = d; near = pos; }
                        }
                        return near == null ? null : GlobalPos.of(level.dimension(), near);
                    }));
        });
    }
}
