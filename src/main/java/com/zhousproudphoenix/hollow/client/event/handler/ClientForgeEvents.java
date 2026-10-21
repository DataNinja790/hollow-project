package com.zhousproudphoenix.hollow.client.event.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.client.renderer.CustomRenderTypes;
import com.zhousproudphoenix.hollow.client.renderer.HollowMesh;
import com.zhousproudphoenix.hollow.client.renderer.HollowShaders;
import com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeEvents {

    /** 视界盘（黑色）的最大不透明度 */
    private static final float CORE_MAX_ALPHA = 1.0F;

    /** 远处淡出的区间长度（格） */
    private static final double FADE_ZONE = 32.0D;

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        // 目前只渲染距离玩家最近的那一个空洞
        mc.player.getCapability(AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY).ifPresent(agentAttributeData -> {
            HollowAttributeData nearestHollow = agentAttributeData.getNearestHollow();
            if (nearestHollow == null) return;
            drawHollow(event, mc, nearestHollow.getCenterPos(), nearestHollow.getRadius());
        });
    }

    /**
     * 绘制一个空洞：黑色视界盘 + 紫色菲涅尔光环，两遍共用同一个静态 VBO。
     *
     * <p>几何只剩一次上传（见 {@link HollowMesh}），每帧 CPU 只做几个 uniform 和两次 draw call。
     */
    private static void drawHollow(RenderLevelStageEvent event, Minecraft mc, BlockPos centerPos, double radius) {
        if (centerPos == null || radius <= 0.0D) return;

        // BlockPos 是方块坐标，取方块中心才和球体对得上
        Vec3 center = Vec3.atCenterOf(centerPos);
        Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
        double distance = cameraPos.distanceTo(center);
        boolean inside = distance <= radius;
        double renderDistance = mc.options.renderDistance().get() * 16.0D;

        // 洞内：视界盘保持满不透明度；洞外：按视距淡出
        float fade = 1.0F;
        if (!inside) {
            double surfaceDistance = distance - radius;
            if (surfaceDistance > renderDistance) return;

            double startFade = renderDistance - FADE_ZONE;
            if (surfaceDistance > startFade) {
                fade = (float) Math.max(0.0D, Math.min(1.0D, (renderDistance - surfaceDistance) / FADE_ZONE));
            }
            // 已经淡到看不见，直接跳过
            if (fade * CORE_MAX_ALPHA < 0.001F) return;
        }

        ShaderInstance coreShader = HollowShaders.getCoreShader();
        ShaderInstance haloShader = HollowShaders.getHaloShader();
        if (coreShader == null) return;

        // pose 矩阵里含相机旋转，用它把"世界里的相对位移"转成"相机空间球心"。
        // 顶点不再经过这个矩阵（几何是静态的），它只用来求这一个值。
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(center.x - cameraPos.x, center.y - cameraPos.y, center.z - cameraPos.z);
        Vector3f centerCam = poseStack.last().pose().transformPosition(new Vector3f());
        poseStack.popPose();

        // 第一遍：黑色视界盘（uniform 必须在 drawWithShader 之前设好）
        coreShader.safeGetUniform("HollowCenter").set(centerCam);
        coreShader.safeGetUniform("HollowRadius").set((float) radius);
        coreShader.safeGetUniform("HollowAlpha").set(CORE_MAX_ALPHA);
        coreShader.safeGetUniform("HollowFade").set(fade);
        HollowMesh.draw(CustomRenderTypes.HOLLOW_CORE_TYPE, coreShader);

        // 第二遍：紫色菲涅尔光环。
        // 这里不再用 CPU 的 inside 开关整块跳过 —— 站在边缘时人眼就在边界上，
        // 稍微一动就会来回翻，光环整块闪烁。着色器靠 length(rayPos) < t 逐像素判断近侧，
        // 洞内视角全部是远侧自然被丢弃，过渡是连续的。
        if (haloShader != null) {
            haloShader.safeGetUniform("HollowCenter").set(centerCam);
            haloShader.safeGetUniform("HollowRadius").set((float) radius);
            haloShader.safeGetUniform("HollowFade").set(fade);
            HollowMesh.draw(CustomRenderTypes.HOLLOW_HALO_TYPE, haloShader);
        }
    }
}
