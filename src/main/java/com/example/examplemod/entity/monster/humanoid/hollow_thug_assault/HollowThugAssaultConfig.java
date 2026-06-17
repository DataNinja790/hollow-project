package com.example.examplemod.entity.monster.humanoid.hollow_thug_assault;

import com.example.examplemod.common.utils.ResourceUtils;

public class HollowThugAssaultConfig {
    // 杜拉罕的注册名称
    public final static String ID = "hollow_thug_assault";

    // 实体属性
    public final static Double DEFAULT_MAX_HEALTH = 40.0D;              // 初始血量
    public final static Double DEFAULT_MOVEMENT_SPEED = 0.3D;           // 初始移动速度
    public final static Double DEFAULT_ATTACK_DAMAGE = 20.0D;           // 初始伤害
    public final static Double DEFAULT_FOLLOW_RANGE = 8.0D;             // 初始追踪范围
    public static final Double ATTACK_CHASE_MULTIPLIER = 1.1D;          // 攻击状态下的ai移速倍率
    public static final Float LOOK_DISTANCE = 10.0F;                    // 注视距离（单位是格子）
    public static final Double STROLL_SPEED_MODIFIER = 1.0D;            // 怪物在闲逛状态下的ai速度倍率
    public static final Integer TARGET_SCAN_INTERVAL = 10;              // 扫描周围其它生物的时间间隔

    // 刷怪蛋的颜色配置
    public static final int EGG_PRIMARY = 0x000000;     // 底色
    public static final int EGG_SECONDARY = 0x00ff00;   // 点缀色

    // 素材地址
    public final static String GEO_PATH = ResourceUtils.getEntityGeoPath(ID);
    public final static String ANIMATION_PATH = ResourceUtils.getEntityAnimationPath(ID);
    public final static String TEXTURE_PATH = ResourceUtils.getEntityTexturePath(ID);

    // 动画名称
    public static final String RUN_ANIMATION = "animation";                 // 奔跑动画
    public static final String WALK_ANIMATION = "walk";                     // 闲逛行走动画
    public static final String STANDBY_ANIMATION = "animation2";            // 待机动画
    public static final String ATTACK_1_ANIMATION = "attack_1";             // 第一种攻击动画

    // 动画控制器名称
    public static final String BASE_CONTROLLER_NAME = ID + "_base_controller";       // 基础动画控制（行走动画）

    // mc中建模的高和宽
    public static final float WIDTH = 0.6f;
    public static final float HEIGHT = 4.5f;
}
