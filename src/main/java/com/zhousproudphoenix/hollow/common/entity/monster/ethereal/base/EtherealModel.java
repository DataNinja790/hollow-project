package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.base;

import com.zhousproudphoenix.hollow.common.entity.monster.base.MonsterModel;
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
