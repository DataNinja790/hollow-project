package com.zhousproudphoenix.hollow.common.entity.misc.hollowrift;

/**
 * 空洞裂隙的常量。
 *
 * <p>外观参数全部集中在这里：融球数量、半径、四色、彩色小圆的规格。
 * 渲染侧（client/renderer）只读这里的值，不在别处硬编码数字。
 */
public final class HollowRiftConfig {

    /** 注册名，同时也是 /summon 用的 ID：hollow:hollow_rift */
    public static final String HOLLOW_RIFT_ID = "hollow_rift";

    /** 碰撞箱（只看不摸，实际不参与碰撞） */
    public static final float WIDTH = 1.0F;
    public static final float HEIGHT = 1.0F;

    // ---- 整体尺寸 ----

    /** 小态半径（格）。直径约 1 格 */
    public static final float SMALL_RADIUS = 0.5F;

    /** 门态半径（格）。玩家靠近后胀开成一扇明显大于玩家身高的传送门（直径约 3.6 格） */
    public static final float PORTAL_RADIUS = 1.8F;

    /** 状态切换半径：进入 / 离开（迟滞，避免边界抖动） */
    public static final double PORTAL_ENTER_DISTANCE = 8.0D;
    public static final double PORTAL_EXIT_DISTANCE = 12.0D;

    /** 状态检查间隔（tick） */
    public static final int STATE_CHECK_INTERVAL = 10;

    // ---- 融球构成 ----

    /** 主体融球数量（1 个中心球 + 环绕球） */
    public static final int CORE_BLOBS = 12;

    /** 飘离的黑色小球数量（独立圆，不参与融合） */
    public static final int DRIFT_BALLS = 8;

    /** 彩色实心小圆数量（紫罗兰 / 暖黄，交替，只出现在外圈） */
    public static final int SPARKS = 8;

    // ---- 四色视界线 ----

    /** 紫罗兰 */
    public static final int SPECTRUM_VIOLET = 0x9B4DFF;
    /** 品红 */
    public static final int SPECTRUM_MAGENTA = 0xE0389E;
    /** 青蓝 */
    public static final int SPECTRUM_CYAN = 0x2FD8E0;
    /** 暖黄 */
    public static final int SPECTRUM_WARM = 0xFFC85A;

    // ---- 状态 ----

    public static final byte STATE_SMALL = 0;
    public static final byte STATE_PORTAL = 1;

    private HollowRiftConfig() {
    }
}
