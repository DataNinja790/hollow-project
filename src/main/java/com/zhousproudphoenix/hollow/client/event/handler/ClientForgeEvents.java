package com.zhousproudphoenix.hollow.client.event.handler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.client.renderer.CustomRenderTypes;
import com.zhousproudphoenix.hollow.client.renderer.HollowMesh;
import com.zhousproudphoenix.hollow.client.renderer.HollowShaders;
import com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowrift.HollowRiftEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeEvents {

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
            if (nearestHollow == null) return;
            drawHollow(event, mc, nearestHollow.getCenterPos(), nearestHollow.getRadius());
        });

        // 空洞裂隙：实体只提供位置和状态，外观全部由着色器按 SDF 现算
        drawRifts(event, mc);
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

    // ==================================================================
    // 空洞裂隙
    // ==================================================================

    /** quad 半边长 = 半径 × 这个系数（留出辉光和飘离小球的余量） */
    private static final float RIFT_QUAD_SCALE = 2.0F;

    /** 主体融球数量（Blob0 是中心球，Blob1..9 环绕成团） */
    private static final int RIFT_ORBIT_BLOBS = 9;

    /** 飘离的黑色小球数量（跟在主体球后面编号） */
    private static final int RIFT_DRIFT_BALLS = 8;

    private static final String[] BLOB_NAMES = {
            "Blob0", "Blob1", "Blob2", "Blob3", "Blob4", "Blob5", "Blob6", "Blob7",
            "Blob8", "Blob9", "Blob10", "Blob11", "Blob12", "Blob13", "Blob14", "Blob15",
            "Blob16", "Blob17"
    };

    private static final String[] SPARK_NAMES = {
            "Spark0", "Spark1", "Spark2", "Spark3", "Spark4", "Spark5", "Spark6", "Spark7"
    };

    private static void drawRifts(RenderLevelStageEvent event, Minecraft mc) {
        ShaderInstance coreShader = HollowShaders.getRiftCoreShader();
        ShaderInstance glowShader = HollowShaders.getRiftGlowShader();
        if (coreShader == null || glowShader == null || mc.level == null) return;

        // 时间统一用世界时间（秒），客户端和服务端同步，动画不会随帧率漂移
        float time = (mc.level.getGameTime() + mc.getFrameTime()) / 20.0F;
        Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        float partial = mc.getFrameTime();

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof HollowRiftEntity rift)) continue;
            if (rift.distanceToSqr(cameraPos) > 128.0D * 128.0D) continue;
            drawRift(poseStack, cameraPos, rift, partial, time, coreShader, glowShader);
        }
    }

    private static void drawRift(PoseStack poseStack, Vec3 cameraPos, HollowRiftEntity rift,
                                 float partial, float time,
                                 ShaderInstance coreShader, ShaderInstance glowShader) {
        float radius = rift.getRiftRadius(partial);
        if (radius <= 0.0F) return;

        Vec3 center = rift.position().add(0.0D, rift.getBbHeight() * 0.5D, 0.0D);

        // 球心转到相机空间；世界 up 也转过去，用来构造"竖直轴锁定的 billboard"
        poseStack.pushPose();
        poseStack.translate(center.x - cameraPos.x, center.y - cameraPos.y, center.z - cameraPos.z);
        Matrix4f pose = poseStack.last().pose();
        Vector3f centerCam = pose.transformPosition(new Vector3f());
        Vector3f up = pose.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F)).normalize();
        poseStack.popPose();

        // right = forward × up（相机空间的 forward 恒为 (0,0,-1)）
        Vector3f right = new Vector3f(0.0F, 0.0F, -1.0F).cross(up, new Vector3f());
        if (right.lengthSquared() < 1.0E-6F) {
            // 正上/正下看时 forward 与 up 平行，叉积退化 —— 给个兜底，避免 quad 塌成一条线
            right.set(1.0F, 0.0F, 0.0F);
        } else {
            right.normalize();
        }
        float size = radius * RIFT_QUAD_SCALE;
        int seed = rift.getId();

        // ---- 第一遍：黑核（纯黑、写深度）----
        setRiftQuadUniforms(coreShader, centerCam, right, up, size, time);
        setBlobs(coreShader, seed, time);
        HollowMesh.drawQuad(CustomRenderTypes.RIFT_CORE_TYPE, coreShader);

        // ---- 第二遍：辉光（加色、不写深度）----
        setRiftQuadUniforms(glowShader, centerCam, right, up, size, time);
        setBlobs(glowShader, seed, time);
        glowShader.safeGetUniform("ColViolet").set(0.608F, 0.302F, 1.000F);
        glowShader.safeGetUniform("ColMagenta").set(0.878F, 0.220F, 0.620F);
        glowShader.safeGetUniform("ColCyan").set(0.184F, 0.847F, 0.878F);
        glowShader.safeGetUniform("ColWarm").set(1.000F, 0.784F, 0.353F);
        setSparks(glowShader, seed, time);
        HollowMesh.drawQuad(CustomRenderTypes.RIFT_GLOW_TYPE, glowShader);
    }

    private static void setRiftQuadUniforms(ShaderInstance shader, Vector3f centerCam,
                                            Vector3f right, Vector3f up, float size, float time) {
        shader.safeGetUniform("RiftCenter").set(centerCam);
        shader.safeGetUniform("RiftRight").set(right);
        shader.safeGetUniform("RiftUp").set(up);
        shader.safeGetUniform("RiftSize").set(size);
        shader.safeGetUniform("RiftTime").set(time);
    }

    /**
     * 圆参数全部在这里算（uv 空间，1.0 = quad 半边长）。
     *
     * <p>随机量来自稳定 hash，不是每帧 rand —— 否则每个球的相位会乱跳、画面闪。
     */
    private static void setBlobs(ShaderInstance shader, int seed, float time) {
        // 中心球：让团块是实心的，不然中间会空
        float centerBreath = 1.0F + 0.10F * Mth.sin(time * 1.5F);
        setBlob(shader, 0, 0.0F, 0.0F, 0.22F * centerBreath);

        // 环绕的 9 个球：球心摊在一个环上，彼此只轻微重叠。
        // 关键是"圆心距 / 半径和 ≈ 0.7"：太密会糊成一个圆，太疏会露出尖角（割裂感）。
        // 9 个球 + 半径 0.16~0.20 时，凹陷深度约 0.07，配 SMIN_K = 0.10 刚好圆滑过渡。
        for (int i = 1; i <= RIFT_ORBIT_BLOBS; i++) {
            float base = (float) (i * Math.PI * 2.0D / RIFT_ORBIT_BLOBS);
            float jitter = (hash01(seed, i, 5) - 0.5F) * 0.45F;
            float phase = hash01(seed, i, 1) * 6.2831855F;
            float spin = 0.03F + hash01(seed, i, 2) * 0.07F;
            float dist = 0.30F + hash01(seed, i, 3) * 0.08F;
            float rad = 0.15F + hash01(seed, i, 4) * 0.06F;

            float angle = base + jitter + spin * time;
            float d = dist + 0.020F * Mth.sin(time * 1.3F + phase * 1.7F);
            float r = rad * (1.0F + 0.14F * Mth.sin(time * 1.7F + phase));

            setBlob(shader, i,
                    Mth.cos(angle) * d,
                    Mth.sin(angle) * d,
                    r);
        }

        // 飘离的黑色小球：从主体边缘生出、向外漂、半径从 0 胀开再回到 0（直接消失）。
        // 每个球的峰值半径各不相同（0.035~0.10），飘出来才不是一个模子刻的。
        for (int j = 0; j < RIFT_DRIFT_BALLS; j++) {
            int index = RIFT_ORBIT_BLOBS + 1 + j;
            float phase = hash01(seed, index, 11);
            float rate = 0.14F + hash01(seed, index, 12) * 0.16F;
            float age = (time * rate + phase) % 1.0F;
            float angle = hash01(seed, index, 13) * 6.2831855F + 0.04F * time;
            float dist = 0.50F + age * 0.30F;
            float peak = 0.035F + hash01(seed, index, 14) * 0.065F;
            float r = peak * (float) Math.pow(Mth.sin((float) Math.PI * age), 0.7D);

            setBlob(shader, index,
                    Mth.cos(angle) * dist,
                    Mth.sin(angle) * dist,
                    r);
        }
    }

    /**
     * 彩色实心小圆：紫罗兰 / 暖黄交替（着色器里按索引奇偶取色）。
     * 只出现在轮廓外圈，不会跑到裂隙中央；生命周期 = 半径和亮度同时从 0 胀开、再收回 0。
     */
    private static void setSparks(ShaderInstance shader, int seed, float time) {
        for (int k = 0; k < SPARK_NAMES.length; k++) {
            float phase = hash01(seed, 31 + k, 21);
            float rate = 0.50F + hash01(seed, 31 + k, 22) * 0.60F;
            float age = (time * rate + phase) % 1.0F;
            float s = (float) Math.pow(Mth.sin((float) Math.PI * age), 0.7D);

            float angle = hash01(seed, 31 + k, 23) * 6.2831855F + 0.08F * time;
            float dist = 0.52F + 0.10F * hash01(seed, 31 + k, 24);

            float rad = 0.042F * s;
            float brightness = 1.5F * (float) Math.pow(s, 1.5D);

            shader.safeGetUniform(SPARK_NAMES[k]).set(
                    Mth.cos(angle) * dist,
                    Mth.sin(angle) * dist,
                    rad,
                    brightness);
        }
    }

    private static void setBlob(ShaderInstance shader, int index, float x, float y, float radius) {
        shader.safeGetUniform(BLOB_NAMES[index]).set(x, y, radius, 0.0F);
    }

    /** 稳定 hash（同一颗裂隙、同一个球，每帧结果都一样） */
    private static float hash01(int seed, int index, int salt) {
        int h = seed * 0x9E3779B9 ^ index * 0x85EBCA6B ^ salt * 0xC2B2AE35;
        h ^= h >>> 16;
        h *= 0x7FEB352D;
        h ^= h >>> 15;
        h *= 0x846CA68B;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }
}
