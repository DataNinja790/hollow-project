package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DullahanRenderer extends GeoEntityRenderer<DullahanEntity> {
    public DullahanRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DullahanModel());
        // 脚底下的阴影大小
        this.shadowRadius = 0.5f;
    }
}
