package com.zhousproudphoenix.hollow.client.renderer;

import com.zhousproudphoenix.hollow.client.model.MonsterModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MonsterRenderer<T extends Entity & GeoAnimatable> extends GeoEntityRenderer<T> {
    public MonsterRenderer(EntityRendererProvider.Context renderManager, MonsterModel<T> entityModel) {
        super(renderManager, entityModel);
    }
}
