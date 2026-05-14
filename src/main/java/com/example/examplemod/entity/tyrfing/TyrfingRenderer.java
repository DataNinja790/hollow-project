package com.example.examplemod.entity.tyrfing;

import com.example.examplemod.entity.tyrfing.TyrfingEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TyrfingRenderer extends GeoEntityRenderer<TyrfingEntity> {
    public TyrfingRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new TyrfingModel());
        this.shadowRadius = 0.5f; // 脚底下的阴影大小
    }
}
