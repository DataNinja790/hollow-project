package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.tyrfing;

import com.zhousproudphoenix.hollow.Hollow;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import software.bernie.geckolib.model.GeoModel;

/**
 * tyrfing渲染类，每一帧都会渲染一次，来这里拿素材
 */
public class TyrfingModel extends GeoModel<TyrfingEntity> {
    // 提前创建出来，直接复用，减少内存开销
    private final ResourceLocation geoRl = new ResourceLocation(Hollow.MOD_ID, TyrfingConfig.GEO_PATH);
    private final ResourceLocation textureRl = new ResourceLocation(Hollow.MOD_ID, TyrfingConfig.TEXTURE_PATH);
    private final ResourceLocation animationRl = new ResourceLocation(Hollow.MOD_ID, TyrfingConfig.ANIMATION_PATH);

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

    /**
     *
     * @param tyrfingEntity 实体
     * @param textureLocation 纹理文件
     * @return 渲染类型
     */
    @Override
    public RenderType getRenderType(TyrfingEntity tyrfingEntity, ResourceLocation textureLocation) {
        return RenderType.entityCutout(getTextureResource(tyrfingEntity));
    }
}
