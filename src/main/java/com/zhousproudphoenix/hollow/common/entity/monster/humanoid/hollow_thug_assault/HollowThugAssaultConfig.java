package com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollow_thug_assault;

import com.zhousproudphoenix.hollow.common.utils.ResourceUtils;

public class HollowThugAssaultConfig {
    // 杜拉罕的注册名称
    public final static String HOLLOW_THUG_ASSAULT_ID = "hollow_thug_assault";

    // 实体属性
    public final static Double MAX_HEALTH = 40.0D;                      // 初始血量
    public final static Double MOVEMENT_SPEED = 0.3D;                   // 初始移动速度
    public final static Double ATTACK_DAMAGE = 20.0D;                   // 初始伤害
    public final static Double FOLLOW_RANGE = 20.0D;                    // 初始追踪范围
    public static final double KNOCKBACK_RESISTANCE = 1D;               // 初始击退抗性（为100%，霸体）
    public static final Double ATTACK_CHASE_MULTIPLIER = 2.5D;          // 攻击状态下的ai移速倍率
    public static final Float LOOK_DISTANCE = 10.0F;                    // 注视距离（单位是格子）
    public static final Double STROLL_SPEED_MODIFIER = 1.0D;            // 怪物在闲逛状态下的ai速度倍率
    public static final Integer TARGET_SCAN_INTERVAL = 5;               // 扫描周围其它生物的时间间隔
    public static final float ATTACK_RADIUS = 9F;                       // 攻击范围

    // 刷怪蛋的颜色配置
    public static final int EGG_PRIMARY = 0x000000;     // 底色
    public static final int EGG_SECONDARY = 0xFFFF00;   // 点缀色

    // mc中建模的高和宽
    public static final float WIDTH = 0.6f;
    public static final float HEIGHT = 1.5f;

    // 素材地址
    public final static String GEO_PATH = ResourceUtils.getEntityGeoPath(HOLLOW_THUG_ASSAULT_ID);
    public final static String ANIMATION_PATH = ResourceUtils.getEntityAnimationPath(HOLLOW_THUG_ASSAULT_ID);
    public final static String TEXTURE_PATH = ResourceUtils.getEntityTexturePath(HOLLOW_THUG_ASSAULT_ID);

    // 动画名称
    public static final String CHASE_ANIMATION = "run";                                 // 追击动画
    public static final String WALK_ANIMATION = "walk";                                 // 闲逛行走动画
    public static final String STANDBY_ANIMATION = "standby";                           // 待机动画
    public static final String BASIC_ATTACK_ANIMATION = "attack";                       // 普通攻击动画

    // 动画时长
    public static final int BASIC_ATTACK_ANIMATION_LENGTH = 2000;

    // 出伤害刻
    public static final int BASIC_ATTACK_DAMAGE_TICK = 10;

    // 动画控制器名称
    public static final String ANIMATION_CONTROLLER_NAME = HOLLOW_THUG_ASSAULT_ID + "_animation_controller";       // 基础动画控制（行走动画）

    // 实体状态
    public static final byte STANDBY_STATUS = -1;                   // 待机状态
    public static final byte CHASE_STATUS = 0;                      // 追击状态
    public static final byte BASIC_ATTACK_STATUS = 1;               // 普通攻击状态
}
