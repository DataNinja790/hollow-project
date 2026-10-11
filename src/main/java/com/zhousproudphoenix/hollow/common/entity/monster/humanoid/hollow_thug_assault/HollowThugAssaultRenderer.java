package com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollow_thug_assault;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class HollowThugAssaultRenderer extends GeoEntityRenderer<HollowThugAssaultEntity> {
    public HollowThugAssaultRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new HollowThugAssaultModel());
        // 脚底下的阴影大小
        this.shadowRadius = 0.5f;
    }
}
