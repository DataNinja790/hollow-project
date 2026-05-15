package com.example.examplemod.entity.tyrfing;

import com.example.examplemod.ExampleMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * tyrfing资源导入
 */
public class TyrfingModel extends GeoModel<TyrfingEntity> {
    /**
     * 导入建模文件
     * @param tyrfingEntity
     * @return
     */
    @Override
    public ResourceLocation getModelResource(TyrfingEntity tyrfingEntity) {
        return new ResourceLocation(ExampleMod.MOD_ID, TyrfingConfig.GEO_PATH);
    }

    /**
     * 导入纹理文件
     * @param tyrfingEntity
     * @return
     */
    @Override
    public ResourceLocation getTextureResource(TyrfingEntity tyrfingEntity) {
        return new ResourceLocation(ExampleMod.MOD_ID, TyrfingConfig.TEXTURE_PATH);
    }

    /**
     * 导入动画文件
     * @param tyrfingEntity
     * @return
     */
    @Override
    public ResourceLocation getAnimationResource(TyrfingEntity tyrfingEntity) {
        return new ResourceLocation(ExampleMod.MOD_ID, TyrfingConfig.ANIMATION_PATH);
    }
}
