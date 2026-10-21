package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan;

import com.zhousproudphoenix.hollow.common.util.ResourceUtils;

public class DullahanConfig {
    // 杜拉罕的注册名称
    public final static String DULLAHAN_ID = "dullahan";

    // 实体属性
    public final static double MAX_HEALTH = 400.0D;                         // 初始血量
    public final static float MOVEMENT_SPEED = 0.22F;                       // 初始移动速度
    public final static float BASIC_ATTACK_DAMAGE = 40.0f;                  // 初始伤害
    public final static float CHARGING_THRUST_ATTACK_DAMAGE = 0.0f;         // 剑突伤害
    public final static float SHIELD_SWEEP_ATTACK_DAMAGE = 0.0f;            // 盾砸伤害
    public final static float SHIELD_BASH_ATTACK_DAMAGE = 0.0f;             // 盾突伤害
    public final static double FOLLOW_RANGE = 25.0D;                        // 初始追踪范围
    public static final double KNOCKBACK_RESISTANCE = 1D;                   // 初始击退抗性（为100%，霸体）
    public static final float ATTACK_CHASE_MULTIPLIER = 4F;                 // 攻击状态下的ai移速倍率
    public static final float LOOK_DISTANCE = 25.0F;                        // 注视距离（单位是格子）
    public static final double STROLL_SPEED_MODIFIER = 1.0D;                // 怪物在闲逛状态下的ai速度倍率
    public static final int TARGET_SCAN_INTERVAL = 10;                      // 扫描周围其它生物的时间间隔（单位刻）

    // mc中建模的高和宽
    public static final float WIDTH = 1.5f;
    public static final float HEIGHT = 4.5f;

    // 刷怪蛋的颜色配置
    public static final int EGG_PRIMARY = 0x000000;     // 底色
    public static final int EGG_SECONDARY = 0x00ff00;   // 点缀色

    // 素材地址
    public final static String GEO_PATH = ResourceUtils.getEntityGeoPath(DULLAHAN_ID);
    public final static String ANIMATION_PATH = ResourceUtils.getEntityAnimationPath(DULLAHAN_ID);
    public final static String TEXTURE_PATH = ResourceUtils.getEntityTexturePath(DULLAHAN_ID);

    // 动画名称
    public static final String CHASE_ANIMATION = "chase";                                   // 奔跑动画
    public static final String WANDER_ANIMATION = "wander";                                 // 闲逛行走动画
    public static final String STANDBY_ANIMATION = "standby";                               // 待机动画
    public static final String BASIC_ATTACK_ANIMATION = "basic_attack";                     // 普通攻击动画
    public static final String SHIELD_BASH_ATTACK_ANIMATION = "shield_bash_attack";         // 举盾攻击动画
    public static final String SHIELD_SWEEP_ATTACK_ANIMATION = "shield_sweep_attack";       // 举盾砸击攻击动画
    public static final String CHARGING_THRUST_ATTACK_ANIMATION = "charging_thrust_attack"; // 举剑冲刺攻击动画

    // 动画时长（毫秒）
    public static final int BASIC_ATTACK_ANIMATION_LENGTH = 1800;
    public static final int SHIELD_BASH_ATTACK_LENGTH = 2667;
    public static final int SHIELD_SWEEP_ATTACK_LENGTH = 3000;
    public static final int CHARGING_THRUST_ATTACK_LENGTH = 6000;

    // 实体状态
    public static final byte STANDBY_STATUS = -1;                           // 待机状态（默认是这个状态，如果没有其它的goal在处理的话）
    public static final byte CHASE_STATUS = 0;                              // 追击状态
    public static final byte BASIC_ATTACK_STATUS = 1;                       // 普通攻击状态
    public static final byte SHIELD_BASH_ATTACK_STATUS = 2;                 // 举盾冲刺攻击状态
    public static final byte SHIELD_SWEEP_ATTACK_STATUS = 3;                // 举盾砸击攻击状态
    public static final byte CHARGING_THRUST_ATTACK_STATUS = 4;             // 举剑冲刺攻击状态

    // 攻击出伤害的是在哪一刻
    public static final int BASIC_ATTACK_DAMAGE_TICK = 18;          // 普通攻击
    public static final int SHIELD_SWEEP_ATTACK_DAMAGE_TICK = 24;   // 举盾砸击攻击

    // 冲刺时刻
    public static final int SHIELD_BASH_ATTACK_DASH_TICK = 20;

    // 动画控制器名称
    public static final String ANIMATION_CONTROLLER_NAME =  DULLAHAN_ID + "_animation_controller";

}
