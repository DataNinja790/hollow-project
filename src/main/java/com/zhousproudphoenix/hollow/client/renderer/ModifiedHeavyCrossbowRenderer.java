package com.zhousproudphoenix.hollow.client.renderer;

import com.zhousproudphoenix.hollow.client.model.ModifiedHeavyCrossbowModel;
import com.zhousproudphoenix.hollow.common.item.ModifiedHeavyCrossbowItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class ModifiedHeavyCrossbowRenderer extends GeoItemRenderer<ModifiedHeavyCrossbowItem> {
    public ModifiedHeavyCrossbowRenderer() {
        super(new ModifiedHeavyCrossbowModel());
    }
}
