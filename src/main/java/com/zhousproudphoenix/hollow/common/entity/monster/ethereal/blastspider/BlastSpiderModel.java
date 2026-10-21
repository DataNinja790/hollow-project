package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BlastSpiderModel extends GeoModel<BlastSpiderEntity> {
    // 提前创建出来，直接复用，减少内存开销
    private final ResourceLocation geoRl = new ResourceLocation(Hollow.MOD_ID, BlastSpiderConfig.GEO_PATH);
    private final ResourceLocation textureRl = new ResourceLocation(Hollow.MOD_ID, BlastSpiderConfig.TEXTURE_PATH);
    private final ResourceLocation animationRl = new ResourceLocation(Hollow.MOD_ID, BlastSpiderConfig.ANIMATION_PATH);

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

    /**
     *
     * @param blastSpiderEntity 实体
     * @param textureLocation 纹理文件
     * @return 渲染类型
     */
    @Override
    public RenderType getRenderType(BlastSpiderEntity blastSpiderEntity, ResourceLocation textureLocation) {
        return RenderType.entityCutout(getTextureResource(blastSpiderEntity));
    }
}
