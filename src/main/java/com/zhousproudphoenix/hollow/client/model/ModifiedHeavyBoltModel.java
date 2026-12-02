package com.zhousproudphoenix.hollow.client.model;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.entity.misc.modifiedheavybolt.ModifiedHeavyBoltEntity;
import com.zhousproudphoenix.hollow.common.item.ModifiedHeavyCrossbowItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ModifiedHeavyBoltModel extends GeoModel<ModifiedHeavyBoltEntity> {
    @Override
    public ResourceLocation getModelResource(ModifiedHeavyBoltEntity animatable) {
        return new ResourceLocation(Hollow.MOD_ID, "geo/modified_heavy_bolt.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ModifiedHeavyBoltEntity animatable) {
        return new ResourceLocation(Hollow.MOD_ID, "textures/item/modified_heavy_bolt.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ModifiedHeavyBoltEntity animatable) {
        return new ResourceLocation(Hollow.MOD_ID, "animations/empty.animation.json");
    }
}
