package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.tyrfing.TyrfingEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DullahanModel extends GeoModel<DullahanEntity> {
    // 提前创建出来，直接复用，减少内存开销
    private final ResourceLocation geoRl = new ResourceLocation(Hollow.MOD_ID, DullahanConfig.GEO_PATH);
    private final ResourceLocation textureRl = new ResourceLocation(Hollow.MOD_ID, DullahanConfig.TEXTURE_PATH);
    private final ResourceLocation animationRl = new ResourceLocation(Hollow.MOD_ID, DullahanConfig.ANIMATION_PATH);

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

    /**
     *
     * @param dullahanEntity  实体
     * @param textureLocation 纹理文件
     * @return 渲染类型
     */
    @Override
    public RenderType getRenderType(DullahanEntity dullahanEntity, ResourceLocation textureLocation) {
        return RenderType.entityCutout(getTextureResource(dullahanEntity));
    }
}