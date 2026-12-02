package com.zhousproudphoenix.hollow.client.model;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.item.ModifiedHeavyCrossbowItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ModifiedHeavyCrossbowModel extends GeoModel<ModifiedHeavyCrossbowItem> {
    @Override
    public ResourceLocation getModelResource(ModifiedHeavyCrossbowItem animatable) {
        return new ResourceLocation(Hollow.MOD_ID, "geo/modified_heavy_crossbow.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ModifiedHeavyCrossbowItem animatable) {
        return new ResourceLocation(Hollow.MOD_ID, "textures/item/modified_heavy_crossbow.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ModifiedHeavyCrossbowItem animatable) {
        return new ResourceLocation(Hollow.MOD_ID, "animations/modified_heavy_crossbow.animation.json");
    }
}
