package com.zhousproudphoenix.hollow.client.model;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.GeoAnimatable;

public class EtherealModel<T extends GeoAnimatable> extends MonsterModel<T> {
    public EtherealModel(String entityId) {
        super(entityId);
    }

    @Override
    public RenderType getRenderType(T entity, ResourceLocation textureLocation) {
        return RenderType.entityCutout(textureLocation);
    }
}
