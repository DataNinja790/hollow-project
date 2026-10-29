package com.zhousproudphoenix.hollow.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.zhousproudphoenix.hollow.Hollow;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

/**
 * 模组自定义着色器的注册入口。
 *
 * <p>三个程序共用同一个顶点着色器 {@code hollow_sphere.vsh}（负责把单位球按半径和球心
 * 摆到相机空间），片元阶段分别输出：黑色视界盘、紫色菲涅尔光环、渲染极限切面。
 *
 * <p>Forge 在客户端资源加载（含 F3+T 重载）之后触发 {@link RegisterShadersEvent}，
 * 每次触发都会重新创建 ShaderInstance，因此这里保存的是"回调里给的那个"实例。
 */
@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HollowShaders {

    private static final ResourceLocation CORE_SHADER =
            ResourceLocation.fromNamespaceAndPath(Hollow.MOD_ID, "hollow_core");
    private static final ResourceLocation HALO_SHADER =
            ResourceLocation.fromNamespaceAndPath(Hollow.MOD_ID, "hollow_halo");
    private static final ResourceLocation CUT_SHADER =
            ResourceLocation.fromNamespaceAndPath(Hollow.MOD_ID, "hollow_cut");
    private static final ResourceLocation RIFT_CORE_SHADER =
            ResourceLocation.fromNamespaceAndPath(Hollow.MOD_ID, "rift_core");
    private static final ResourceLocation RIFT_GLOW_SHADER =
            ResourceLocation.fromNamespaceAndPath(Hollow.MOD_ID, "rift_glow");

    @Nullable
    private static ShaderInstance coreShader;
    @Nullable
    private static ShaderInstance haloShader;
    @Nullable
    private static ShaderInstance cutShader;
    @Nullable
    private static ShaderInstance riftCoreShader;
    @Nullable
    private static ShaderInstance riftGlowShader;

    private HollowShaders() {
    }

    /** 黑色视界盘。未就绪时返回 null，调用方需要判空。 */
    @Nullable
    public static ShaderInstance getCoreShader() {
        return coreShader;
    }

    /** 紫色菲涅尔光环。未就绪时返回 null，调用方需要判空。 */
    @Nullable
    public static ShaderInstance getHaloShader() {
        return haloShader;
    }

    /** 渲染极限切面：只补内壁被远裁面裁掉的那部分。未就绪时返回 null。 */
    @Nullable
    public static ShaderInstance getCutShader() {
        return cutShader;
    }

    /** 空洞裂隙的黑核（融球 + 飘离黑球）。未就绪时返回 null。 */
    @Nullable
    public static ShaderInstance getRiftCoreShader() {
        return riftCoreShader;
    }

    /** 空洞裂隙的辉光（四色色散视界线 + 彩色小圆 + 紫雾）。未就绪时返回 null。 */
    @Nullable
    public static ShaderInstance getRiftGlowShader() {
        return riftGlowShader;
    }

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        // 顶点只有位置，没有顶点色：淡出改为 uniform，几何才能真正静态化
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), CORE_SHADER, DefaultVertexFormat.POSITION),
                shader -> coreShader = shader);
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), HALO_SHADER, DefaultVertexFormat.POSITION),
                shader -> haloShader = shader);
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), CUT_SHADER, DefaultVertexFormat.POSITION),
                shader -> cutShader = shader);
        // 空洞裂隙：顶点是单位 quad，形状全部在片元里按 SDF 算
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), RIFT_CORE_SHADER, DefaultVertexFormat.POSITION),
                shader -> riftCoreShader = shader);
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), RIFT_GLOW_SHADER, DefaultVertexFormat.POSITION),
                shader -> riftGlowShader = shader);
    }
}
