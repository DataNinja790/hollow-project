package com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollow_thug_assault;

import com.zhousproudphoenix.hollow.Hollow;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class HollowThugAssaultModel extends GeoModel<HollowThugAssaultEntity> {
    // 提前创建出来，直接复用，减少内存开销
    private final ResourceLocation geoRl = new ResourceLocation(Hollow.MOD_ID, HollowThugAssaultConfig.GEO_PATH);
    private final ResourceLocation textureRl = new ResourceLocation(Hollow.MOD_ID, HollowThugAssaultConfig.TEXTURE_PATH);
    private final ResourceLocation animationRl = new ResourceLocation(Hollow.MOD_ID, HollowThugAssaultConfig.ANIMATION_PATH);

    @Override
    public ResourceLocation getModelResource(HollowThugAssaultEntity hollowThugAssaultEntity) {
        return geoRl;
    }

    @Override
    public ResourceLocation getTextureResource(HollowThugAssaultEntity hollowThugAssaultEntity) {
        return textureRl;
    }

    @Override
    public ResourceLocation getAnimationResource(HollowThugAssaultEntity hollowThugAssaultEntity) {
        return animationRl;
    }
}
