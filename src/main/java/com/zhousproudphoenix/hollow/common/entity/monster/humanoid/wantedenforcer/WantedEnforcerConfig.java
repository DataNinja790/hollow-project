package com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer;

import com.zhousproudphoenix.hollow.common.util.ResourceUtil;

public class WantedEnforcerConfig {
    // 通缉打手的注册名称
    public final static String WANTED_ENFORCE_ID = "wanted_enforcer";

    // 实体属性
    public final static double MAX_HEALTH = 60.0D;                      // 初始血量
    public final static double ARMOR = 10.0D;                           // 护甲值
    public final static double ARMOR_TOUGHNESS = 2.0D;                  // 盔甲韧性
    public final static double MOVEMENT_SPEED = 0.3D;                   // 初始移动速度
    public final static double STEP_PUNCH_ATTACK_DAMAGE = 10.0D;        // 踏步出拳攻击伤害
    public final static double JUMP_SLAM_ATTACK_DAMAGE = 5.0D;          // 跳砸攻击伤害
    public final static double FOLLOW_RANGE = 16.0D;                    // 初始追踪范围
    public static final double KNOCKBACK_RESISTANCE = 1D;               // 初始击退抗性（为100%，霸体）
    public static final double ATTACK_CHASE_MULTIPLIER = 4.5D;          // 追击状态下的ai移速倍率
    public static final float LOOK_DISTANCE = 32.0F;                    // 注视距离（单位是格子）
    public static final double STROLL_SPEED_MODIFIER = 1.0D;            // 怪物在闲逛状态下的ai速度倍率
    public static final int TARGET_SCAN_INTERVAL = 5;                   // 扫描周围其它生物的时间间隔
    public static final float ATTACK_RADIUS = 9F;                       // 攻击范围

    // 刷怪蛋的颜色配置
    public static final int EGG_PRIMARY = 0x000000;     // 底色
    public static final int EGG_SECONDARY = 0xFF1200;   // 点缀色

    // mc中建模的高和宽
    public static final float WIDTH = 0.8f;
    public static final float HEIGHT = 4f;

    // 动画名称
    public static final String CHASE_ANIMATION = "run";                                 // 追击动画
    public static final String WALK_ANIMATION = "walk";                                 // 闲逛行走动画
    public static final String STANDBY_ANIMATION = "standby";                           // 待机动画
    public static final String STEP_PUNCH_ATTACK_ANIMATION = "step_punch_attack";       // 踏步出拳攻击动画
    public static final String JUMP_SLAM_ATTACK_ANIMATION = "jump_slam_attack";         // 跳砸攻击动画
    public static final String LEFT_DODGE_ANIMATION = "left_dodge";                     // 左位移动画
    public static final String RIGHT_DODGE_ANIMATION = "right_dodge";                   // 右位移动画

    // 动画时长（单位：毫秒）
    public static final int STEP_PUNCH_ATTACK_ANIMATION_LENGTH = 1000;
    public static final int JUMP_SLAM_ATTACK_ANIMATION_LENGTH = 1625;

    // 出伤害刻（单位：刻）
    public static final int STEP_PUNCH_ATTACK_DAMAGE_TICK = 10;

    // 动画控制器名称
    public static final String ANIMATION_CONTROLLER_NAME = WANTED_ENFORCE_ID + "_animation_controller";

    // 实体状态
    public static final byte STANDBY_STATUS = -1;                   // 待机状态
    public static final byte CHASE_STATUS = 0;                      // 追击状态
    public static final byte STEP_PUNCH_ATTACK_STATUS = 1;          // 踏步出拳攻击状态
    public static final byte JUMP_SLAM_ATTACK_STATUS = 2;           // 跳砸攻击状态
    public static final byte LEFT_DODGE_STATUS = 3;                 // 左位移状态
    public static final byte RIGHT_DODGE_STATUS = 4;                // 右位移状态
}
