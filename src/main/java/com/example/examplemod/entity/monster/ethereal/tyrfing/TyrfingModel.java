package com.example.examplemod.entity.monster.ethereal.tyrfing;

import com.example.examplemod.ExampleMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * tyrfing渲染类，每一帧都会渲染一次，来这里拿素材
 */
public class TyrfingModel extends GeoModel<TyrfingEntity> {
    // 提前创建出来，直接复用，减少内存开销
    private final ResourceLocation geoRl = new ResourceLocation(ExampleMod.MOD_ID, TyrfingConfig.GEO_PATH);
    private final ResourceLocation textureRl = new ResourceLocation(ExampleMod.MOD_ID, TyrfingConfig.TEXTURE_PATH);
    private final ResourceLocation animationRl = new ResourceLocation(ExampleMod.MOD_ID, TyrfingConfig.ANIMATION_PATH);

    /**
     * 返回建模文件
     * @param tyrfingEntity tyrfing实体
     * @return 返回值
     */
    @Override
    public ResourceLocation getModelResource(TyrfingEntity tyrfingEntity) {
        return geoRl;
    }

    /**
     * 返回纹理文件
     * @param tyrfingEntity tyrfing实体
     * @return 返回值
     */
    @Override
    public ResourceLocation getTextureResource(TyrfingEntity tyrfingEntity) {
        return textureRl;
    }

    /**
     * 返回动画文件
     * @param tyrfingEntity tyrfing实体
     * @return 返回值
     */
    @Override
    public ResourceLocation getAnimationResource(TyrfingEntity tyrfingEntity) {
        return animationRl;
    }
}
