package com.zhousproudphoenix.hollow.client.teleport;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/**
 * 客户端传送过场的时序状态机。
 *
 * <p>进度 {@link #progress()} 0 → 1 对应整段过场（默认 70 tick = 3.5 秒）：
 * <table>
 *   <tr><th>进度</th><th>内容</th></tr>
 *   <tr><td>0 ~ 0.17</td><td>FOV 拉大（视野变宽，像整屏后缩）</td></tr>
 *   <tr><td>0.17 ~ 0.63</td><td>FOV 收窄，黑色/彩色小球依次从中心涌出并向外扩散</td></tr>
 *   <tr><td>0.63 ~ 0.72</td><td>FOV 到最小，黑屏盖满（服务端在这一刻执行传送）</td></tr>
 *   <tr><td>0.72 ~ 1</td><td>黑屏淡出，玩家已在新位置</td></tr>
 * </table>
 */
public final class TeleportSequence {

    /** FOV 拉大到的倍率（70° → 95°） */
    public static final float FOV_WIDE = 150.0F / 70.0F;

    /** FOV 收窄到的倍率（70° → 45°） */
    public static final float FOV_NARROW = 45.0F / 70.0F;

    /** FOV 拉大结束 / 开始收窄的进度 */
    private static final float FOV_TURN = 0.17F;

    /** FOV 收窄结束的进度 */
    private static final float FOV_MIN_AT = 0.60F;

    /** 黑屏完全变黑的进度 */
    private static final float BLACKOUT_FULL_AT = 0.70F;

    /** 黑屏保持全黑的进度（之后开始淡出）；服务端 TELEPORT_TICK 落在这段里 */
    private static final float BLACKOUT_HOLD_UNTIL = 0.78F;

    private static boolean active;
    private static int startGameTime;
    private static int durationTicks = 70;
    private static double targetX;
    private static double targetY;
    private static double targetZ;

    private TeleportSequence() {
    }

    public static void start(int duration, double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        durationTicks = Math.max(1, duration);
        startGameTime = (int) mc.level.getGameTime();
        targetX = x;
        targetY = y;
        targetZ = z;
        active = true;
    }

    /** 每客户端 tick 调用；进度跑完就收尾 */
    public static void tick() {
        if (!active) return;
        if (progress() >= 1.0F) {
            active = false;
        }
    }

    public static boolean isActive() {
        return active;
    }

    /** 0 ~ 1 的过场进度（带帧内插值） */
    public static float progress() {
        if (!active) return 0.0F;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return 0.0F;
        float elapsed = ((int) mc.level.getGameTime() - startGameTime) + mc.getFrameTime();
        return Mth.clamp(elapsed / durationTicks, 0.0F, 1.0F);
    }

    /** FOV 曲线：先在最小处停一下，然后趁黑屏渐入的这段恢复到正常值 */
    public static float fovFactor() {
        if (!active) return 1.0F;
        float p = progress();
        if (p <= FOV_TURN) {
            // 拉大：1 → FOV_WIDE
            return Mth.lerp(p / FOV_TURN, 1.0F, FOV_WIDE);
        }
        if (p <= FOV_MIN_AT) {
            // 收窄：FOV_WIDE → FOV_NARROW
            float t = (p - FOV_TURN) / (FOV_MIN_AT - FOV_TURN);
            return Mth.lerp(t, FOV_WIDE, FOV_NARROW);
        }
        if (p <= BLACKOUT_FULL_AT) {
            // 黑屏渐入期间恢复到正常 FOV：全黑那一刻已经是 1.0，淡出时不会再有拉伸感
            float t = (p - FOV_MIN_AT) / (BLACKOUT_FULL_AT - FOV_MIN_AT);
            return Mth.lerp(t, FOV_NARROW, 1.0F);
        }
        return 1.0F;
    }

    /** 黑屏不透明度：小球一出现就开始压暗，全黑后保持一小段（传送在这一段里），再淡出 */
    public static float blackout() {
        if (!active) return 0.0F;
        float p = progress();
        if (p < FOV_TURN) {
            return 0.0F;
        }
        if (p < BLACKOUT_FULL_AT) {
            return Mth.clamp((p - FOV_TURN) / (BLACKOUT_FULL_AT - FOV_TURN), 0.0F, 1.0F);
        }
        if (p < BLACKOUT_HOLD_UNTIL) {
            return 1.0F;
        }
        float t = (p - BLACKOUT_HOLD_UNTIL) / (1.0F - BLACKOUT_HOLD_UNTIL);
        return Mth.clamp(1.0F - t, 0.0F, 1.0F);
    }

    /** 小球扩散的局部进度：把 0.17 ~ 0.95 这段映射到 0 ~ 1 */
    public static float ballsProgress() {
        if (!active) return 0.0F;
        float p = progress();
        float from = FOV_TURN;
        float to = 0.95F;
        if (p <= from) return 0.0F;
        return Mth.clamp((p - from) / (to - from), 0.0F, 1.0F);
    }

    public static void stop() {
        active = false;
    }

    public static double getTargetX() {
        return targetX;
    }

    public static double getTargetY() {
        return targetY;
    }

    public static double getTargetZ() {
        return targetZ;
    }
}
