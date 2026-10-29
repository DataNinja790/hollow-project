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

    /**
     * 黑色视界盘：半透明黑，写深度（这样它像以前一样挡住后面的半透明内容）。
     *
     * <p>顶点只有位置 —— 几何存在静态 VBO 里，半径和球心走 uniform。
     */
    public static final RenderType HOLLOW_CORE_TYPE = RenderType.create(
            "hollow_core",
            DefaultVertexFormat.POSITION,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(HollowShaders::getCoreShader))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(false)
    );

    /**
     * 渲染极限切面：和黑盘同一套状态，只是换成 hollow_cut 着色器 ——
     * 它自己按"内壁是否超出远裁面"逐像素决定画不画，所以只会补上被裁掉的那部分。
     */
    public static final RenderType HOLLOW_CUT_TYPE = RenderType.create(
            "hollow_cut",
            DefaultVertexFormat.POSITION,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(HollowShaders::getCutShader))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(false)
    );

    /**
     * 紫色菲涅尔光环：加色混合（SRC_ALPHA, ONE），不写深度，和黑盘共用同一个 VBO。
     *
     * <p>必须和 hollow_halo.json 里的 blend 节点保持一致（srcalpha / one），
     * 因为 ShaderInstance.apply() 会用 JSON 的 blend 覆盖这里的状态。
     */
    public static final RenderType HOLLOW_HALO_TYPE = RenderType.create(
            "hollow_halo",
            DefaultVertexFormat.POSITION,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(HollowShaders::getHaloShader))
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false)
    );

    /**
     * 空洞裂隙的黑核：纯黑不透明、写深度，这样它能正常挡住背后的地形和实体。
     */
    public static final RenderType RIFT_CORE_TYPE = RenderType.create(
            "rift_core",
            DefaultVertexFormat.POSITION,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(HollowShaders::getRiftCoreShader))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(false)
    );

    /**
     * 空洞裂隙的辉光：加色混合、不写深度。
     *
     * <p>和黑核共用同一个 quad、同一份圆参数，深度值完全一致，所以辉光能叠在黑面上
     * （彩色小圆浮在黑面上就是这么来的），又不会互相遮挡。
     */
    public static final RenderType RIFT_GLOW_TYPE = RenderType.create(
            "rift_glow",
            DefaultVertexFormat.POSITION,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(HollowShaders::getRiftGlowShader))
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false)
    );
}
