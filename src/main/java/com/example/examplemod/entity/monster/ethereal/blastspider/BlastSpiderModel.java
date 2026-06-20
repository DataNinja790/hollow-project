package com.example.examplemod.entity.monster.ethereal.blastspider;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.entity.monster.ethereal.dullahan.DullahanConfig;
import com.example.examplemod.entity.monster.ethereal.dullahan.DullahanEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BlastSpiderModel extends GeoModel<BlastSpiderEntity> {
    // 提前创建出来，直接复用，减少内存开销
    private final ResourceLocation geoRl = new ResourceLocation(ExampleMod.MOD_ID, BlastSpiderConfig.GEO_PATH);
    private final ResourceLocation textureRl = new ResourceLocation(ExampleMod.MOD_ID, BlastSpiderConfig.TEXTURE_PATH);
    private final ResourceLocation animationRl = new ResourceLocation(ExampleMod.MOD_ID, BlastSpiderConfig.ANIMATION_PATH);

    @Override
    public ResourceLocation getModelResource(BlastSpiderEntity blastSpiderEntity) {
        return geoRl;
    }

    @Override
    public ResourceLocation getTextureResource(BlastSpiderEntity blastSpiderEntity) {
        return textureRl;
    }

    @Override
    public ResourceLocation getAnimationResource(BlastSpiderEntity blastSpiderEntity) {
        return animationRl;
    }
}
