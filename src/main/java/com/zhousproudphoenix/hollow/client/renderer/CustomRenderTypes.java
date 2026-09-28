package com.zhousproudphoenix.hollow.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

// 🎯 关键：继承 RenderType 就能白嫖里面所有的 protected 属性
public abstract class CustomRenderTypes extends RenderType {

    // 哪怕用不到，也必须写一个伪造的构造函数来满足 Java 的编译要求
    public CustomRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }

    // 🎯 现在的状态设置再也不会报错了！直接使用常量名称即可
    public static final RenderType CUSTOM_SPHERE_TYPE = RenderType.create(
            "custom_sphere",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            false,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY) // 👈 原本报错，现在可以直接用
                    .setCullState(NO_CULL)                          // 👈 直接用
                    .setDepthTestState(LEQUAL_DEPTH_TEST)           // 👈 直接用
                    .createCompositeState(false)
    );
}