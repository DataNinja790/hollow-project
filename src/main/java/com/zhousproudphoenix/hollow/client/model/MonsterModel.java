package com.zhousproudphoenix.hollow.client.model;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.util.ResourceUtil;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

public class MonsterModel<T extends GeoAnimatable> extends GeoModel<T> {
    public final String geoPath;
    public final String animationPath;
    public final String texturePath;

    public MonsterModel(String entityId) {
        geoPath = ResourceUtil.getEntityGeoPath(entityId);
        animationPath = ResourceUtil.getEntityAnimationPath(entityId);
        texturePath = ResourceUtil.getEntityTexturePath(entityId);
    }

    @Override
    public ResourceLocation getModelResource(T t) {
        return new ResourceLocation(Hollow.MOD_ID, geoPath);
    }

    @Override
    public ResourceLocation getTextureResource(T t) {
        return new ResourceLocation(Hollow.MOD_ID, texturePath);
    }

    @Override
    public ResourceLocation getAnimationResource(T t) {
        return new ResourceLocation(Hollow.MOD_ID, animationPath);
    }
}
