package com.zhousproudphoenix.hollow.client.renderer;

import com.google.common.collect.Maps;
import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.client.model.MiddlemanModel;
import com.zhousproudphoenix.hollow.common.entity.misc.middleman.MiddlemanEntity;
import com.zhousproudphoenix.hollow.common.util.ResourceUtil;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import java.util.Map;

public class MiddlemanRenderer extends HumanoidMobRenderer<MiddlemanEntity, PlayerModel<MiddlemanEntity>> {
    private static final Map<String, ResourceLocation> TEXTURE_CACHE = Maps.newHashMap();


    public MiddlemanRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull MiddlemanEntity entity) {
        String assetsName = entity.getAssetsName();
        return TEXTURE_CACHE.computeIfAbsent(assetsName, name ->
                new ResourceLocation(Hollow.MOD_ID, ResourceUtil.getEntityTexturePath(name))
        );
    }
}
