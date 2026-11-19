package com.zhousproudphoenix.hollow.client.event.handler;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability;
import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import com.zhousproudphoenix.hollow.common.registration.EffectsRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class EtherCorruptionHudHandler {

    // ---- 进度条几何 ----
    private static final int XP_BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 4;
    /** 进度条相对经验条顶部的上移量（经验条顶部 y ≈ height - 32） */
    private static final int BAR_Y_OFFSET = 8;
    /** 血条/饱食度等原版 overlay 需要上移的距离 */
    private static final int SHIFT_Y = 10;

    // ---- 颜色 ----
    private static final int BORDER_COLOR = 0xFF1A0F1F;
    private static final int BACKGROUND_COLOR = 0xFF2A1A30;
    private static final int FILL_COLOR = 0xFF9B4DFF;       // 紫罗兰
    private static final int FILL_COLOR_LOW = 0xFFE0389E;    // 低进度品红

    private EtherCorruptionHudHandler() {}

    // =========================================================
    // 进度条本体
    // =========================================================
    @SubscribeEvent
    public static void onRenderExperienceBar(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay().id() != VanillaGuiOverlay.EXPERIENCE_BAR.id()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        if (!shouldShowBar(mc)) return;

        AgentAttributeData data = getData(mc);
        long corruption = data.getEtherCorruption();   // 0 ~ 100

        float progress = Math.min(1.0F, corruption / 100.0F);

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        int x = screenWidth / 2 - XP_BAR_WIDTH / 2;
        int y = screenHeight - 32 - BAR_Y_OFFSET;

        GuiGraphics gg = event.getGuiGraphics();

        gg.fill(x - 1, y - 1, x + XP_BAR_WIDTH + 1, y + BAR_HEIGHT + 1, BORDER_COLOR);
        gg.fill(x, y, x + XP_BAR_WIDTH, y + BAR_HEIGHT, BACKGROUND_COLOR);

        int fillWidth = Math.max(0, (int) (XP_BAR_WIDTH * progress));
        if (fillWidth > 0) {
            int color = progress < 0.3F ? FILL_COLOR_LOW : FILL_COLOR;
            gg.fill(x, y, x + fillWidth, y + BAR_HEIGHT, color);
        }
    }

    // =========================================================
    // 血条 / 饱食度 / 盔甲 / 氧气：抬升到进度条上方
    // =========================================================
    @SubscribeEvent
    public static void onVanillaOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (!isShiftedOverlay(event.getOverlay().id())) return;

        GuiGraphics gg = event.getGuiGraphics();
        // 无条件 push，保证 Post 永远有对应的 pop
        gg.pose().pushPose();

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && shouldShowBar(mc)) {
            gg.pose().translate(0.0F, -SHIFT_Y, 0.0F);
        }
    }

    @SubscribeEvent
    public static void onVanillaOverlayPost(RenderGuiOverlayEvent.Post event) {
        if (!isShiftedOverlay(event.getOverlay().id())) return;
        event.getGuiGraphics().pose().popPose();
    }

    // =========================================================
    // 辅助
    // =========================================================
    /** 需要被抬升的原版 overlay（血条、饱食度、盔甲、氧气泡） */
    private static boolean isShiftedOverlay(ResourceLocation id) {
        return id.equals(VanillaGuiOverlay.PLAYER_HEALTH.id())
                || id.equals(VanillaGuiOverlay.FOOD_LEVEL.id())
                || id.equals(VanillaGuiOverlay.ARMOR_LEVEL.id())
                || id.equals(VanillaGuiOverlay.AIR_LEVEL.id());
    }

    /** 有以太侵蚀 Buff，或侵蚀计数器不为零时才算"显示" */
    private static boolean shouldShowBar(Minecraft mc) {
        if (mc.player == null) return false;
        if (mc.player.hasEffect(EffectsRegistration.ETHER_CORRUPTION.get())) return true;
        AgentAttributeData data = getData(mc);
        return data != null && data.getEtherCorruption() > 0;
    }

    private static AgentAttributeData getData(Minecraft mc) {
        return mc.player
                .getCapability(AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY)
                .resolve()
                .orElse(null);
    }
}