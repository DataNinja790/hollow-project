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
 * <p>两个程序共用同一个顶点着色器 {@code hollow_sphere.vsh}（负责把单位球按半径和球心
 * 摆到相机空间），片元阶段分别输出黑色视界盘和紫色菲涅尔光环。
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

    @Nullable
    private static ShaderInstance coreShader;
    @Nullable
    private static ShaderInstance haloShader;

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

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        // 顶点只有位置，没有顶点色：淡出改为 uniform，几何才能真正静态化
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), CORE_SHADER, DefaultVertexFormat.POSITION),
                shader -> coreShader = shader);
        event.registerShader(
                new ShaderInstance(event.getResourceProvider(), HALO_SHADER, DefaultVertexFormat.POSITION),
                shader -> haloShader = shader);
    }
}
