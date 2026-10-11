package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BlastSpiderRenderer extends GeoEntityRenderer<BlastSpiderEntity> {
    public BlastSpiderRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new BlastSpiderModel());
        // 脚底下的阴影大小
        this.shadowRadius = 0.5f;
    }
}
