package com.zhousproudphoenix.hollow.common.entity.trap.ethercrystal;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class EtherCrystalRenderer extends GeoEntityRenderer<EtherCrystalEntity> {
    public EtherCrystalRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new EtherCrystalModel());
    }
}
