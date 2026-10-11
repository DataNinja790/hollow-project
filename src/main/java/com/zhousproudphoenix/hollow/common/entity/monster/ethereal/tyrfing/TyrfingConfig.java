package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.tyrfing;

import com.zhousproudphoenix.hollow.common.utils.ResourceUtils;

public class TyrfingConfig {
    private TyrfingConfig() {}
    // 提尔锋的注册名称
    public static final String ENTITY_ID = "tyrfing";

    // 实体属性
    public final static Double DEFAULT_MAX_HEALTH = 40.0D;          // 初始血量
    public final static Double DEFAULT_MOVEMENT_SPEED = 0.30D;      // 初始移动速度
    public final static Double DEFAULT_ATTACK_DAMAGE = 20.0D;       // 初始伤害
    public final static Double DEFAULT_FOLLOW_RANGE = 8.0D;         // 初始追踪范围
    public static final double KNOCKBACK_RESISTANCE = 1D;           // 初始击退抗性（为100%，霸体）
    public static final Double ATTACK_CHASE_MULTIPLIER = 1.1D;      // 攻击状态下的ai移速倍率
    public static final Float LOOK_DISTANCE = 10.0F;                // 注视距离（单位是格子）
    public static final Double STROLL_SPEED_MODIFIER = 1.0D;        // 怪物在闲逛状态下的ai速度倍率
    public static final Integer TARGET_SCAN_INTERVAL = 10;          // 扫描周围其它生物的时间间隔

    // 刷怪蛋的颜色配置
    public static final int EGG_PRIMARY = 0x000000;     // 底色
    public static final int EGG_SECONDARY = 0xff00ff;   // 点缀色

    // 模型，动画，材质的资源路径
    public static final String GEO_PATH = ResourceUtils.getEntityGeoPath(ENTITY_ID);                    // 模型文件路径
    public static final String ANIMATION_PATH = ResourceUtils.getEntityAnimationPath(ENTITY_ID);        // 动画文件路径
    public static final String TEXTURE_PATH = ResourceUtils.getEntityTexturePath(ENTITY_ID);            // 贴图文件路径

    // 动画中每个动画的名称
    public static final String RUN_ANIMATION = "Run";               // 奔跑动画
    public static final String WALK_ANIMATION = "Walk";             // 闲逛行走动画
    public static final String STANDBY_ANIMATION = "Standby";       // 待机动画
    public static final String ATTACK_1_ANIMATION = "Attack_1";     // 第一种攻击动画

    // 每个动画的时间长度（单位是豪秒）
    public static final Long RUN_ANIMATION_LENGTH = 667L;           // 0.6667秒
    public static final Long WALK_ANIMATION_LENGTH = 1000L;         // 1秒
    public static final Long STANDBY_ANIMATION_LENGTH = 4000L;      // 4秒
    public static final Long ATTACK_1_ANIMATION_LENGTH = 2500L;     // 2.5秒

    // 动画控制器名称
    public static final String CONTROLLER_NAME = ENTITY_ID + "_controller";      // 基础动画控制（行走动画）

    // mc中建模的高和宽
    public static final float WIDTH = 0.6f;
    public static final float HEIGHT = 1.8f;
}
