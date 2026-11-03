package com.zhousproudphoenix.hollow.client.event.handler;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.client.core.CustomRenderTypes;
import com.zhousproudphoenix.hollow.client.core.HollowMesh;
import com.zhousproudphoenix.hollow.client.core.HollowShaders;
import com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientRenderHandler {
    /** 视界盘（黑色）的最大不透明度 */
    private static final float CORE_MAX_ALPHA = 1.0F;
    /** 切面半径相对远裁面的比例。贴着远裁面放，才不会被看成"凭空出现的一堵墙" */
    private static final float CUT_FAR_RATIO = 0.98F;

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        // 必须画在"半透明方块层"（水面、冰、染色玻璃）之前。
        // 那些层会写深度：如果画在它们之后，水面以下的空洞片元深度比水面远，
        // 会被深度测试直接剔掉 —— 表现就是"水面上能看到、水下看不到"。
        // AFTER_ENTITIES 在 translucent 方块层之前、实体之后，
        // 水随后叠上来，于是透过水也能看到空洞。
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        // 目前只渲染距离玩家最近的那一个空洞
        mc.player.getCapability(AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY).ifPresent(agentAttributeData -> {
            HollowAttributeData nearestHollow = agentAttributeData.getNearestHollow();
            if (nearestHollow != null) {
                drawHollow(event, mc, nearestHollow.getCenterPos(), nearestHollow.getRadius());
            }
        });
    }

    /**
     * 绘制一个空洞：渲染极限切面 + 黑色视界盘 + 紫色菲涅尔光环，三遍共用同一个静态 VBO。
     */
    private static void drawHollow(RenderLevelStageEvent event, Minecraft mc, BlockPos centerPos, double radius) {
        if (centerPos == null || radius <= 0.0D) return;

        // BlockPos 是方块坐标，取方块中心才和球体对得上
        Vec3 center = Vec3.atCenterOf(centerPos);
        Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
        double distance = cameraPos.distanceTo(center);
        boolean inside = distance <= radius;
        double renderDistance = mc.options.getEffectiveRenderDistance() * 16.0D;

        // 不透明度按"该片元到相机的距离"变化（着色器里算）：
        //   近处 → CORE_MAX_ALPHA（满不透明）
        //   过渡带 → 线性淡到 0（极限是背景，所以边缘没有硬切）
        // 区间直接挂在视距上：视距边缘完全透明，再往前 2 个区块开始淡入。
        // 于是"渲染开多少区块，就距离玩家多少区块开始出现"，和地形一致。
        double surfaceDistance = distance - radius;
        float depthFar = mc.gameRenderer.getDepthFar();
        float fadeNear;
        float fadeFar;
        if (inside) {
            // 洞内关掉淡出：内壁必须整面实心，远裁面外的缺口由切面补
            fadeNear = 1.0e6F;
            fadeFar = 2.0e6F;
        } else {
            // 空洞的可见范围 = 1.5 倍渲染区块（比地形范围更远，让它在远景里也能露出来）。
            // 表面还在这个范围之外 → 一个片元都看不到
            double hollowRange = renderDistance * 1.5D;
            if (surfaceDistance > hollowRange) return;
            fadeFar = (float) hollowRange;
            fadeNear = (float) (hollowRange - 32.0D);
        }

        ShaderInstance coreShader = HollowShaders.getCoreShader();
        ShaderInstance haloShader = HollowShaders.getHaloShader();
        ShaderInstance cutShader = HollowShaders.getCutShader();
        if (coreShader == null) return;

        // pose 矩阵里含相机旋转，用它把"世界里的相对位移"转成"相机空间球心"。
        // 顶点不再经过这个矩阵（几何是静态的），它只用来求这一个值。
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(center.x - cameraPos.x, center.y - cameraPos.y, center.z - cameraPos.z);
        Vector3f centerCam = poseStack.last().pose().transformPosition(new Vector3f());
        poseStack.popPose();

        // 渲染极限切面：几何是一台以相机为中心、半径贴着远裁面的黑球
        // （球心和相机重合 → 每个像素深度都等于半径，永远不会被远裁面切到）。
        //
        // 具体画哪些像素由 hollow_cut.fsh 逐像素判定：
        // 视线必须穿过空洞、背面交点在相机前方、且背面交点距离超过远裁面。
        // 也就是说它只补"内壁被远裁面裁掉"的那部分，空洞轮廓外的天空/远山完全不受影响。
        //
        // 只在洞内画：洞外空洞在视距边缘就已经淡到透明，那条边看不见，不需要补；
        // 硬补反而会在"空洞本身已经不可见"的距离上单独冒出一块黑斑。
        if (cutShader != null && inside) {
            cutShader.safeGetUniform("HollowCenter").set(0.0F, 0.0F, 0.0F);
            cutShader.safeGetUniform("HollowRadius").set(depthFar * CUT_FAR_RATIO);
            cutShader.safeGetUniform("SphereCenter").set(centerCam);
            cutShader.safeGetUniform("SphereRadius").set((float) radius);
            cutShader.safeGetUniform("HollowFar").set(depthFar);
            HollowMesh.draw(CustomRenderTypes.HOLLOW_CUT_TYPE, cutShader);
        }

        // 第一遍：黑色视界盘（uniform 必须在 drawWithShader 之前设好）
        coreShader.safeGetUniform("HollowCenter").set(centerCam);
        coreShader.safeGetUniform("HollowRadius").set((float) radius);
        coreShader.safeGetUniform("HollowAlpha").set(CORE_MAX_ALPHA);
        coreShader.safeGetUniform("FadeNear").set(fadeNear);
        coreShader.safeGetUniform("FadeFar").set(fadeFar);
        HollowMesh.draw(CustomRenderTypes.HOLLOW_CORE_TYPE, coreShader);

        // 第二遍：紫色菲涅尔光环。
        // 不用 CPU 的 inside 开关整块跳过 —— 站在边缘时人眼就在边界上，
        // 稍微一动就会来回翻，光环整块闪烁。着色器靠 length(rayPos) < t 逐像素判断近侧，
        // 洞内视角全部是远侧自然被丢弃，过渡是连续的。
        if (haloShader != null) {
            haloShader.safeGetUniform("HollowCenter").set(centerCam);
            haloShader.safeGetUniform("HollowRadius").set((float) radius);
            haloShader.safeGetUniform("FadeNear").set(fadeNear);
            haloShader.safeGetUniform("FadeFar").set(fadeFar);
            HollowMesh.draw(CustomRenderTypes.HOLLOW_HALO_TYPE, haloShader);
        }
    }
}
