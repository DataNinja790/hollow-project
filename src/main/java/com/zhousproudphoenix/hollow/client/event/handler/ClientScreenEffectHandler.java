package com.zhousproudphoenix.hollow.client.event.handler;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.client.teleport.TeleportSequence;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * 传送过场的客户端表现：FOV 曲线 + 小球扩散 + 黑屏。
 *
 * <p>时序全部来自 {@link TeleportSequence}，这里只负责把进度画出来：
 * <ul>
 *   <li>黑色/彩色小球带先后顺序地从屏幕中心依次涌出，向外扩散</li>
 *   <li>FOV 收到最小后黑屏盖满（服务端在那一刻执行传送），随后淡出</li>
 * </ul>
 *
 * <p>用 {@link RenderGuiEvent.Pre} 绘制：盖住世界、但不盖住 HUD（HUD 在之后画）。
 */
@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientScreenEffectHandler {

    /** 小球数量 */
    private static final int BALL_COUNT = 36;

    /** 圆的分段数（16 段：彩边在屏幕上才不会看成折线） */
    private static final int BALL_SEGMENTS = 16;

    /** 沿飞行方向的拉伸系数 */
    private static final float BALL_STRETCH = 1.15F;

    /** 彩边带宽（像素）：环带是 [半径-宽度, 半径+宽度]，所以视觉总宽 = 2 倍 */
    private static final float BALL_RIM_WIDTH = 0.5F;

    /** 球外发光：相对球半径的倍数与强度 */
    private static final float BALL_GLOW_SCALE = 1.25F;
    private static final float BALL_GLOW_ALPHA = 0.12F;

    /** 黄金角：任意数量下分布都接近均匀 */
    private static final float GOLDEN_ANGLE = 2.399963229728653F;

    /** 预计算的圆分段三角函数 */
    private static final float[] SEG_COS = new float[BALL_SEGMENTS];
    private static final float[] SEG_SIN = new float[BALL_SEGMENTS];

    static {
        for (int i = 0; i < BALL_SEGMENTS; i++) {
            double a = i * Math.PI * 2.0 / BALL_SEGMENTS;
            SEG_COS[i] = (float) Math.cos(a);
            SEG_SIN[i] = (float) Math.sin(a);
        }
    }

    /** 四色边缘：和裂隙的视界线同一套色 */
    private static final float[][] PALETTE = {
            {0.608F, 0.302F, 1.000F},   // 紫罗兰
            {0.878F, 0.220F, 0.620F},   // 品红
            {0.184F, 0.847F, 0.878F},   // 青蓝
            {1.000F, 0.784F, 0.353F}    // 暖黄
    };

    // ------------------------------------------------------------------
    // 事件
    // ------------------------------------------------------------------

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        TeleportSequence.tick();
    }

    /** FOV：先拉大、再收窄，全部由过场进度驱动 */
    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (!TeleportSequence.isActive()) return;
        event.setFOV(event.getFOV() * TeleportSequence.fovFactor());
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Pre event) {
        if (!TeleportSequence.isActive()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        renderTeleportOverlay(event.getGuiGraphics(), mc);
    }

    // ------------------------------------------------------------------
    // 绘制
    // ------------------------------------------------------------------

    private static void renderTeleportOverlay(GuiGraphics guiGraphics, Minecraft mc) {
        float blackout = TeleportSequence.blackout();
        float balls = TeleportSequence.ballsProgress();
        if (blackout <= 0.001F && balls <= 0.0F) return;

        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        float centerX = width / 2.0F;
        float centerY = height / 2.0F;
        float maxRadius = (float) Math.sqrt((double) width * width + (double) height * height) / 2.0F;

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        // 手写三角形的绕序在 GUI 坐标系（y 向下）里会被判成背面，必须关剔除
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        Matrix4f matrix = poseStack.last().pose();

        if (balls > 0.0F) {
            drawBalls(buffer, matrix, centerX, centerY, maxRadius, balls);
        }
        if (blackout > 0.001F) {
            drawBlackout(buffer, matrix, width, height, blackout);
        }

        tesselator.end();

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    /**
     * 黑球群：每个球 = 纯黑核心 + 外发光 + 四色彩边。
     *
     * <p>每个球有自己的延迟，{@code local} 错开后依次出现，形成"一波一波涌出"的顺序；
     * 位置 {@code dist = local * speed * 1.3 * maxRadius} 线性向外，没有回退或停顿。
     */
    private static void drawBalls(BufferBuilder buffer, Matrix4f matrix,
                                  float centerX, float centerY,
                                  float maxRadius, float progress) {
        for (int i = 0; i < BALL_COUNT; i++) {
            // 出现顺序：0 ~ 0.45 之间错开
            float delay = hash01(i, 7) * 0.45F;
            float local = Mth.clamp((progress - delay) / Math.max(1.0e-3F, 1.0F - delay), 0.0F, 1.0F);
            if (local <= 0.0F) continue;

            // 淡入 0.12、末尾淡出
            float fade = Mth.clamp(local / 0.12F, 0.0F, 1.0F) * (1.0F - local * local);
            if (fade <= 0.004F) continue;

            double angle = i * GOLDEN_ANGLE + (hash01(i, 1) - 0.5) * 0.45;
            float ux = (float) Math.cos(angle);
            float uy = (float) Math.sin(angle);

            float speed = 0.55F + hash01(i, 2) * 0.85F;
            float dist = local * speed * 1.30F * maxRadius;
            float bx = centerX + ux * dist;
            float by = centerY + uy * dist;

            float radius = (4.0F + hash01(i, 3) * 8.0F) * (1.0F + 0.35F * local);
            float[] color = PALETTE[i % PALETTE.length];

            // 黑核
            for (int s = 0; s < BALL_SEGMENTS; s++) {
                int s1 = (s + 1) % BALL_SEGMENTS;
                buffer.vertex(matrix, bx, by, 0.0F).color(0.0F, 0.0F, 0.0F, fade).endVertex();
                buffer.vertex(matrix, ex(bx, ux, uy, s, radius), ey(by, ux, uy, s, radius), 0.0F)
                        .color(0.0F, 0.0F, 0.0F, fade).endVertex();
                buffer.vertex(matrix, ex(bx, ux, uy, s1, radius), ey(by, ux, uy, s1, radius), 0.0F)
                        .color(0.0F, 0.0F, 0.0F, fade).endVertex();
            }

            // 外发光（洞内是黑背景，没有这层黑球会隐形）
            ringBand(buffer, matrix, bx, by, ux, uy, color, fade,
                    radius, radius * BALL_GLOW_SCALE, BALL_GLOW_ALPHA, 0.0F);

            // 彩边
            ringBand(buffer, matrix, bx, by, ux, uy, color, fade,
                    radius - BALL_RIM_WIDTH, radius, 0.0F, 1.0F);
            ringBand(buffer, matrix, bx, by, ux, uy, color, fade,
                    radius, radius + BALL_RIM_WIDTH, 1.0F, 0.0F);
        }
    }

    /** 全屏黑：两个三角形盖满整个屏幕 */
    private static void drawBlackout(BufferBuilder buffer, Matrix4f matrix,
                                     int width, int height, float alpha) {
        // 注意：quad 的第三个参数是 alpha —— 之前这里全传 0，整层黑屏实际是完全透明的
        quad(buffer, matrix,
                0, 0, alpha,
                width, 0, alpha,
                width, height, alpha,
                0, height, alpha,
                0.0F, 0.0F, 0.0F);
    }

    /** 画一圈环带（内半径 inner → 外半径 outer），alpha 从 aIn 过渡到 aOut */
    private static void ringBand(BufferBuilder buffer, Matrix4f matrix,
                                 float bx, float by, float ux, float uy,
                                 float[] color, float fade,
                                 float inner, float outer, float aIn, float aOut) {
        float r = color[0];
        float g = color[1];
        float b = color[2];
        float ai = aIn * fade;
        float ao = aOut * fade;

        for (int s = 0; s < BALL_SEGMENTS; s++) {
            int s1 = (s + 1) % BALL_SEGMENTS;

            float ix0 = ex(bx, ux, uy, s, inner);
            float iy0 = ey(by, ux, uy, s, inner);
            float ix1 = ex(bx, ux, uy, s1, inner);
            float iy1 = ey(by, ux, uy, s1, inner);
            float ox0 = ex(bx, ux, uy, s, outer);
            float oy0 = ey(by, ux, uy, s, outer);
            float ox1 = ex(bx, ux, uy, s1, outer);
            float oy1 = ey(by, ux, uy, s1, outer);

            buffer.vertex(matrix, ix0, iy0, 0.0F).color(r, g, b, ai).endVertex();
            buffer.vertex(matrix, ox0, oy0, 0.0F).color(r, g, b, ao).endVertex();
            buffer.vertex(matrix, ox1, oy1, 0.0F).color(r, g, b, ao).endVertex();

            buffer.vertex(matrix, ix0, iy0, 0.0F).color(r, g, b, ai).endVertex();
            buffer.vertex(matrix, ox1, oy1, 0.0F).color(r, g, b, ao).endVertex();
            buffer.vertex(matrix, ix1, iy1, 0.0F).color(r, g, b, ai).endVertex();
        }
    }

    /** 椭圆上第 s 段的 X（查表，不调三角函数） */
    private static float ex(float bx, float ux, float uy, int s, float radius) {
        float u = SEG_COS[s] * radius * BALL_STRETCH;
        float v = SEG_SIN[s] * radius;
        return bx + u * ux - v * uy;
    }

    private static float ey(float by, float ux, float uy, int s, float radius) {
        float u = SEG_COS[s] * radius * BALL_STRETCH;
        float v = SEG_SIN[s] * radius;
        return by + u * uy + v * ux;
    }

    /** 用一个 quad（两个三角形） */
    private static void quad(BufferBuilder buffer, Matrix4f matrix,
                             float x1, float y1, float a1,
                             float x2, float y2, float a2,
                             float x3, float y3, float a3,
                             float x4, float y4, float a4,
                             float r, float g, float b) {
        buffer.vertex(matrix, x1, y1, 0.0F).color(r, g, b, a1).endVertex();
        buffer.vertex(matrix, x2, y2, 0.0F).color(r, g, b, a2).endVertex();
        buffer.vertex(matrix, x3, y3, 0.0F).color(r, g, b, a3).endVertex();

        buffer.vertex(matrix, x1, y1, 0.0F).color(r, g, b, a1).endVertex();
        buffer.vertex(matrix, x3, y3, 0.0F).color(r, g, b, a3).endVertex();
        buffer.vertex(matrix, x4, y4, 0.0F).color(r, g, b, a4).endVertex();
    }

    /** 稳定 hash：同一个球每帧的角度/延迟/大小一致，不会抖 */
    private static float hash01(int index, int salt) {
        int h = index * 0x9E3779B9 + salt * 0x85EBCA6B;
        h ^= h >>> 16;
        h *= 0x7FEB352D;
        h ^= h >>> 15;
        h *= 0x846CA68B;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }
}
