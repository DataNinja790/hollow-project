package com.zhousproudphoenix.hollow.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.client.core.CustomRenderTypes;
import com.zhousproudphoenix.hollow.client.core.HollowMesh;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowrift.HollowRiftConfig;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowrift.HollowRiftEntity;
import com.zhousproudphoenix.hollow.common.registration.EntitiesRegistration;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import com.zhousproudphoenix.hollow.client.core.HollowShaders;

/**
 * 空洞裂隙的渲染器。
 *
 * <p>两遍绘制共用同一个单位 quad：
 * <ul>
 *   <li>{@link CustomRenderTypes#RIFT_CORE_TYPE}：黑核（融球 + 飘离黑球），不透明、写深度</li>
 *   <li>{@link CustomRenderTypes#RIFT_GLOW_TYPE}：四色视界线 + 紫雾 + 彩色小圆，加色、不写深度</li>
 * </ul>
 *
 * <p>朝向用 {@code entityRenderDispatcher.cameraOrientation()}，也就是<b>完整正对观察者</b>
 * （连俯仰一起跟），所以玩家从任何角度看，裂隙正面都朝向自己。
 */
public class HollowRiftRenderer extends EntityRenderer<HollowRiftEntity> {
    private static final ResourceLocation EMPTY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Hollow.MOD_ID, "textures/entity/empty.png");
    /** quad 半边长 = 半径 × 这个系数（留出辉光和飘离小球的余量） */
    private static final float QUAD_SCALE = 2.0F;
    /** 大尺寸主体融球数量（Blob0 是中心球，Blob1..5 为大主体球） */
    private static final int MAIN_LOBES = 5;
    /** 中等尺寸边缘沸腾球数量（Blob6..11） */
    private static final int BOIL_BLOBS = 6;
    /** 飘离的黑色小球数量（Blob12..17） */
    private static final int DRIFT_BALLS = 6;
    private static final String[] BLOB_NAMES = {
            "Blob0", "Blob1", "Blob2", "Blob3", "Blob4", "Blob5", "Blob6", "Blob7",
            "Blob8", "Blob9", "Blob10", "Blob11", "Blob12", "Blob13", "Blob14", "Blob15",
            "Blob16", "Blob17"
    };
    private static final String[] SPARK_NAMES = {
            "Spark0", "Spark1", "Spark2", "Spark3", "Spark4", "Spark5", "Spark6", "Spark7"
    };

    public HollowRiftRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(HollowRiftEntity pEntity) {
        return EMPTY_TEXTURE;
    }

    @Override
    public void render(HollowRiftEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        ShaderInstance coreShader = HollowShaders.getRiftCoreShader();
        ShaderInstance glowShader = HollowShaders.getRiftGlowShader();
        if (coreShader == null || glowShader == null) return;

        float radius = entity.getRiftRadius(partialTicks);
        if (radius <= 0.0F) return;

        // 实体分发器已经 translate 到实体（脚底）并乘了实体的 yaw，这里：
        //   1) 抬到实体中心
        //   2) 抵消分发器加的 yaw（裂隙自身不旋转）
        //   3) 用相机的 yaw / pitch 让 quad 完整正对观察者
        //
        // 注意不能用 cameraOrientation()：它让本地 +Z 指向"视线方向"（背离相机），
        // 我们看到的其实是背面 —— 表现就是 yaw 对、俯仰反。这里显式绕 Y 再绕 X，
        // pitch 取负值，+Z 才真正指向相机。
        Camera camera = this.entityRenderDispatcher.camera;
        double liftY = entity.getBbHeight() * 0.5D + Math.max(0.0F, radius - HollowRiftConfig.SMALL_RADIUS) * 0.75D;
        poseStack.pushPose();
        poseStack.translate(0.0D, liftY, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot() - 180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-camera.getYRot()));
        poseStack.mulPose(Axis.XP.rotationDegrees(-camera.getXRot()));

        Matrix4f transform = new Matrix4f(poseStack.last().pose());
        poseStack.popPose();

        float size = radius * QUAD_SCALE;
        float time = (entity.level().getGameTime() + partialTicks) / 20.0F;
        int seed = entity.getId();

        // ---- 第一遍：黑核（纯黑、写深度）----
        setQuadUniforms(coreShader, transform, size, time);
        setBlobs(coreShader, seed, time);
        HollowMesh.drawQuad(CustomRenderTypes.RIFT_CORE_TYPE, coreShader);

        // ---- 第二遍：辉光（加色、不写深度）----
        setQuadUniforms(glowShader, transform, size, time);
        setBlobs(glowShader, seed, time);
        glowShader.safeGetUniform("ColViolet").set(0.550F, 0.260F, 1.000F);
        glowShader.safeGetUniform("ColMagenta").set(0.950F, 0.200F, 0.740F);
        glowShader.safeGetUniform("ColCyan").set(0.160F, 0.880F, 1.000F);
        glowShader.safeGetUniform("ColWarm").set(1.000F, 0.840F, 0.480F);
        setSparks(glowShader, seed, time);
        HollowMesh.drawQuad(CustomRenderTypes.RIFT_GLOW_TYPE, glowShader);
    }

    private static void setQuadUniforms(ShaderInstance shader, Matrix4f transform, float size, float time) {
        shader.safeGetUniform("RiftTransform").set(transform);
        shader.safeGetUniform("RiftSize").set(size);
        shader.safeGetUniform("RiftTime").set(time);
    }

    /**
     * 三层球簇参数（uv 空间，1.0 = quad 半边长）：
     * 中心大核 + 5 个大小错落主体球 + 6 个边缘沸腾球 + 6 个飘离小黑球。
     *
     * <p>随机量来自稳定 hash，不是每帧 rand —— 否则每个球的相位会乱跳、画面闪。
     */
    private static void setBlobs(ShaderInstance shader, int seed, float time) {
        // Layer 2：中心大核 + 5 个大尺寸有机主体球
        float centerBreath = 1.0F + 0.06F * Mth.sin(time * 1.6F);
        setBlob(shader, 0, 0.0F, 0.0F, 0.28F * centerBreath);

        for (int i = 1; i <= MAIN_LOBES; i++) {
            float base = (float) (i * Math.PI * 2.0D / MAIN_LOBES) + 0.30F;
            float jitter = (hash01(seed, i, 5) - 0.5F) * 0.55F;
            float phase = hash01(seed, i, 1) * 6.2831855F;
            float dir = hash01(seed, i, 2) > 0.5F ? 1.0F : -1.0F;
            float spin = dir * (0.04F + hash01(seed, i, 6) * 0.06F);
            float dist = 0.16F + hash01(seed, i, 3) * 0.14F;
            float rad = 0.17F + hash01(seed, i, 4) * 0.09F;

            float angle = base + jitter + spin * time;
            float d = dist + 0.035F * Mth.sin(time * 1.4F + phase);
            float r = rad * (1.0F + 0.16F * Mth.sin(time * 1.9F + phase * 1.3F));

            setBlob(shader, i, Mth.cos(angle) * d, Mth.sin(angle) * d, r);
        }

        // Layer 3：6 个中等边缘沸腾球（周期性从轮廓鼓出再收回）
        for (int k = 0; k < BOIL_BLOBS; k++) {
            int index = MAIN_LOBES + 1 + k;
            float phase = hash01(seed, index, 11);
            float rate = 0.22F + hash01(seed, index, 12) * 0.20F;
            float age = (time * rate + phase) % 1.0F;
            float env = Mth.sin((float) Math.PI * age);

            float base = (float) (k * Math.PI * 2.0D / BOIL_BLOBS) + (hash01(seed, index, 13) - 0.5F) * 0.65F;
            float angle = base + 0.06F * time;
            float dist = 0.28F + age * 0.18F;
            float peak = 0.10F + hash01(seed, index, 14) * 0.075F;
            float r = peak * (0.35F + 0.65F * (float) Math.pow(env, 0.65D));

            setBlob(shader, index, Mth.cos(angle) * dist, Mth.sin(angle) * dist, r);
        }

        // Layer 1：6 个贴近主体的飘离小黑球（大小错落，刚脱离时带轻微液滴粘连）
        for (int j = 0; j < DRIFT_BALLS; j++) {
            int index = MAIN_LOBES + BOIL_BLOBS + 1 + j;
            float phase = hash01(seed, index, 21);
            float rate = 0.18F + hash01(seed, index, 22) * 0.18F;
            float age = (time * rate + phase) % 1.0F;
            float angle = hash01(seed, index, 23) * 6.2831855F + 0.05F * time;
            float dist = 0.42F + age * 0.26F;
            float peak = 0.045F + hash01(seed, index, 24) * 0.070F;
            float r = peak * (float) Math.pow(Mth.sin((float) Math.PI * age), 0.60D);

            setBlob(shader, index, Mth.cos(angle) * dist, Mth.sin(angle) * dist, r);
        }
    }

    /**
     * 彩色霓虹气泡：青蓝 / 品红 / 紫罗兰 / 暖金四色交替，
     * 前 5 颗嵌在黑核表面与边缘，后 3 颗漂在外圈，避免过曝发白。
     */
    private static void setSparks(ShaderInstance shader, int seed, float time) {
        for (int k = 0; k < SPARK_NAMES.length; k++) {
            float phase = hash01(seed, 41 + k, 31);
            float rate = 0.35F + hash01(seed, 41 + k, 32) * 0.35F;
            float age = (time * rate + phase) % 1.0F;
            float s = (float) Math.pow(Mth.sin((float) Math.PI * age), 0.65D);

            float angle = hash01(seed, 41 + k, 33) * 6.2831855F + 0.10F * time;
            float dist = (k < 5)
                    ? (0.24F + 0.18F * hash01(seed, 41 + k, 34))
                    : (0.44F + 0.14F * hash01(seed, 41 + k, 34));
            float peakR = (k % 3 == 0)
                    ? 0.052F
                    : (0.026F + 0.018F * hash01(seed, 41 + k, 35));

            float rad = peakR * s;
            float brightness = 0.92F * (float) Math.pow(s, 0.85D);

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

    /** 只在注册事件里把渲染器挂上去 */
    @Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registrar {
        private Registrar() {
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(EntitiesRegistration.HOLLOW_RIFT.get(), HollowRiftRenderer::new);
        }
    }
}
