package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.tyrfing;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * tyrfing的渲染器类
 */
public class TyrfingRenderer extends GeoEntityRenderer<TyrfingEntity> {
    /**
     * 构造方法，直接调用父类就可以了
     * @param renderManager 参数
     */
    public TyrfingRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new TyrfingModel());
        // 脚底下的阴影大小
        this.shadowRadius = 0.5f;
    }
}
