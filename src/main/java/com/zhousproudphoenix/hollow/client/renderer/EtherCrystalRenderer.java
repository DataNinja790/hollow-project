package com.zhousproudphoenix.hollow.client.renderer;

import com.zhousproudphoenix.hollow.client.model.EtherCrystalModel;
import com.zhousproudphoenix.hollow.common.entity.misc.ethercrystal.EtherCrystalEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class EtherCrystalRenderer extends GeoEntityRenderer<EtherCrystalEntity> {
    public EtherCrystalRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new EtherCrystalModel());
    }
}
