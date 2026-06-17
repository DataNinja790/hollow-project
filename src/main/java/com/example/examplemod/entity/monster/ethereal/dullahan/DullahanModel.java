package com.example.examplemod.entity.monster.ethereal.dullahan;

import com.example.examplemod.ExampleMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DullahanModel extends GeoModel<DullahanEntity> {
    // 提前创建出来，直接复用，减少内存开销
    private final ResourceLocation geoRl = new ResourceLocation(ExampleMod.MOD_ID, DullahanConfig.GEO_PATH);
    private final ResourceLocation textureRl = new ResourceLocation(ExampleMod.MOD_ID, DullahanConfig.TEXTURE_PATH);
    private final ResourceLocation animationRl = new ResourceLocation(ExampleMod.MOD_ID, DullahanConfig.ANIMATION_PATH);

    @Override
    public ResourceLocation getModelResource(DullahanEntity dullahanEntity) {
        return geoRl;
    }

    @Override
    public ResourceLocation getTextureResource(DullahanEntity dullahanEntity) {
        return textureRl;
    }

    @Override
    public ResourceLocation getAnimationResource(DullahanEntity dullahanEntity) {
        return animationRl;
    }
}
