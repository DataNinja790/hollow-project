package com.example.examplemod.entity.tyrfing;

public class TyrfingConfig {
    private TyrfingConfig() {}
    // 提尔锋的注册名称
    public static final String ENTITY_ID = "tyrfing";

    // 刷怪蛋的颜色配置
    public static final int EGG_PRIMARY = 0x000000;     // 底色
    public static final int EGG_SECONDARY = 0xff00ff;   // 点缀色

    // 模型，动画，材质的资源路径
    public static final String GEO_PATH = "geo/tyrfing.geo.json";                           // 模型文件路径
    public static final String ANIMATION_PATH = "animations/tyrfing.animation.json";        // 动画文件路径
    public static final String TEXTURE_PATH = "textures/tyrfing.png";                       // 贴图文件路径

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
    public static final String BASE_CONTROLLER_NAME =  ENTITY_ID + "_base_controller";      // 基础动画控制（行走动画）
    public static final String ATTACK_CONTROLLER_NAME = ENTITY_ID + "attack_controller";    // 攻击动画控制
}
