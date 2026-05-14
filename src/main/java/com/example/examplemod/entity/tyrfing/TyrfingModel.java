package com.example.examplemod.entity.tyrfing;

import com.example.examplemod.ExampleMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TyrfingModel extends GeoModel<TyrfingEntity> {
    @Override
    public ResourceLocation getModelResource(TyrfingEntity tyrfingEntity) {
        return new ResourceLocation(ExampleMod.MOD_ID, "geo/tyrfing.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(TyrfingEntity tyrfingEntity) {
        return new ResourceLocation(ExampleMod.MOD_ID, "textures/tyrfing.png");
    }

    @Override
    public ResourceLocation getAnimationResource(TyrfingEntity tyrfingEntity) {
        return new ResourceLocation(ExampleMod.MOD_ID, "geo/tyrfing.animation.json");
    }
}
