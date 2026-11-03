package com.zhousproudphoenix.hollow.client.event.handler;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientScreenEffectHandler {
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        mc.player.getCapability(AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY).ifPresent(agentAttributeData -> {
            int countdown = agentAttributeData.getHollowTeleportEffectCountdown();
            if (countdown > 0) {
                System.out.println(countdown);
                renderScreenTeleportEffect(event.getGuiGraphics(), mc, countdown);
            }
        });
    }

    /**
     * 绝区零风格：全屏 2D 放射线特效
     */
    private static void renderScreenTeleportEffect(GuiGraphics guiGraphics, Minecraft mc, int countdown) {
        float maxTime = 20.0F;
        // 获取局部时间，保证丝滑
        float partialTick = mc.getFrameTime();
        float progress = 1.0F - ((float) countdown - partialTick) / maxTime;
        progress = Mth.clamp(progress, 0.0F, 1.0F);

        // 获取屏幕宽高（Gui 坐标）
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        float centerX = width / 2.0F;
        float centerY = height / 2.0F;

        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();

        // 开启混合和关闭深度，让特效覆盖在所有 UI 之上
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        org.joml.Matrix4f matrix = poseStack.last().pose();

        // ==========================================
        // 核心视觉：屏幕放射线 (Speedlines)
        // ==========================================
        // 放射线的最大长度（屏幕对角线的一半左右）
        float maxRadius = (float) Math.sqrt(width * width + height * height) / 2.0F;
        // 当前的冲刺距离（随时间向外冲）
        float currentRadius = progress * maxRadius * 1.2F;
        // 整体透明度（随进度变淡）
        float alpha = 1.0F - progress;

        int lineCount = 80; // 线条数量，拉满屏幕

        for (int i = 0; i < lineCount; i++) {
            // 均匀分布的角度，加一点伪随机偏移制造错落感
            float angle = (float) (i * Math.PI * 2 / lineCount) + (i * 0.17F);
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);

            // 随机线长差
            float lengthMultiplier = 0.6F + (i % 4) * 0.1F;

            // 起点（靠近中心），终点（冲向屏幕边缘）
            float startDist = currentRadius * 0.15F;
            float endDist = currentRadius * lengthMultiplier;

            float x1 = centerX + cos * startDist;
            float y1 = centerY + sin * startDist;
            float x2 = centerX + cos * endDist;
            float y2 = centerY + sin * endDist;

            // 线条宽度（往外变细）
            float thickness = 2.0F + (i % 3) * 3.0F * (1.0F - progress);
            float perpX = -sin * thickness;
            float perpY = cos * thickness;

            // 绝区零配色：青、黄、白
            float r, g, b;
            if (i % 3 == 0) { r = 0.0F; g = 0.9F; b = 1.0F; }      // 青色
            else if (i % 3 == 1) { r = 1.0F; g = 0.9F; b = 0.0F; } // 黄色
            else { r = 1.0F; g = 1.0F; b = 1.0F; }                 // 白色

            // 画线
            buffer.vertex(matrix, x1 - perpX, y1 - perpY, 0).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, x1 + perpX, y1 + perpY, 0).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, x2 + perpX, y2 + perpY, 0).color(r, g, b, 0.0F).endVertex();
            buffer.vertex(matrix, x2 - perpX, y2 - perpY, 0).color(r, g, b, 0.0F).endVertex();
        }

        // ==========================================
        // 中心高光核心 (Flash) - 让开局极其震撼
        // ==========================================
        float coreSize = (1.0F - progress) * 150.0F;
        if (coreSize > 1.0F) {
            // 画一个中心发光的白色方块
            buffer.vertex(matrix, centerX - coreSize, centerY - coreSize, 0).color(1.0F, 1.0F, 1.0F, alpha).endVertex();
            buffer.vertex(matrix, centerX - coreSize, centerY + coreSize, 0).color(1.0F, 1.0F, 1.0F, alpha).endVertex();
            buffer.vertex(matrix, centerX + coreSize, centerY + coreSize, 0).color(1.0F, 1.0F, 1.0F, alpha).endVertex();
            buffer.vertex(matrix, centerX + coreSize, centerY - coreSize, 0).color(1.0F, 1.0F, 1.0F, alpha).endVertex();
        }

        // ==========================================
        // 屏幕四周暗角 (Vignette) - 增加镜头聚焦感
        // ==========================================
        float vignetteAlpha = progress * 0.8F; // 越到后面越暗
        float vignetteWidth = 100.0F;
        // 上
        buffer.vertex(matrix, 0, 0, 0).color(0, 0, 0, vignetteAlpha).endVertex();
        buffer.vertex(matrix, width, 0, 0).color(0, 0, 0, vignetteAlpha).endVertex();
        buffer.vertex(matrix, width, vignetteWidth, 0).color(0, 0, 0, 0).endVertex();
        buffer.vertex(matrix, 0, vignetteWidth, 0).color(0, 0, 0, 0).endVertex();

        tesselator.end();

        // 恢复状态
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }
}
