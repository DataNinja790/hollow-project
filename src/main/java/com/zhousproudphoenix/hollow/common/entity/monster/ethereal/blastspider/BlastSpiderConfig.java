package com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider;

import com.zhousproudphoenix.hollow.common.utils.ResourceUtils;

public class BlastSpiderConfig {
    // 爆炸蜘蛛id
    public final static String BLAST_SPIDER_ID = "blast_spider";

    // 属性
    public final static Double MAX_HEALTH = 40.0D;                          // 初始血量
    public final static float MOVEMENT_SPEED = 0.4F;                        // 初始移动速度
    public final static Double ATTACK_DAMAGE = 60.0D;                       // 初始伤害
    public final static Double FOLLOW_RANGE = 25.0D;                        // 初始追踪范围
    public static final double KNOCKBACK_RESISTANCE = 1D;                   // 初始击退抗性（为100%，霸体）
    public static final float ATTACK_CHASE_MULTIPLIER = 1F;                 // 攻击状态下的ai移速倍率
    public static final Float LOOK_DISTANCE = 10.0F;                        // 注视距离（单位是格子）
    public static final Double STROLL_SPEED_MODIFIER = 1.0D;                // 怪物在闲逛状态下的ai速度倍率
    public static final Integer TARGET_SCAN_INTERVAL = 10;                  // 扫描周围其它生物的时间间隔（单位刻）
    public static final float BOOM_ATTACK_RADIUS = 5.0F;                    // 延迟爆炸攻击范围
    public static final float NOW_BOOM_ATTACK_RADIUS = 3.0F;                // 瞬爆攻击范围

    // mc中建模的高和宽
    public static final float WIDTH = 1f;
    public static final float HEIGHT = 1f;

    // 刷怪蛋的颜色配置
    public static final int EGG_PRIMARY = 0x000000;     // 底色
    public static final int EGG_SECONDARY = 0x00FFFF;   // 点缀色

    // 素材路径
    public final static String GEO_PATH = ResourceUtils.getEntityGeoPath(BLAST_SPIDER_ID);
    public final static String ANIMATION_PATH = ResourceUtils.getEntityAnimationPath(BLAST_SPIDER_ID);
    public final static String TEXTURE_PATH = ResourceUtils.getEntityTexturePath(BLAST_SPIDER_ID);

    // 动画控制器名称
    public static final String ANIMATION_CONTROLLER_NAME = BLAST_SPIDER_ID + "_animation_controller";

    // 动画名称
    public static final String WANDER_ANIMATION = "wander";                                 // 行走动画
    public static final String STANDBY_ANIMATION = "standby";                               // 待机动画
    public static final String BOOM_ATTACK_ANIMATION = "boom_attack";                       // 延迟爆炸攻击动画
    public static final String NOW_BOOM_ATTACK_ANIMATION = "now_boom_attack";               // 瞬爆攻击动画

    // 动画时长（毫秒）
    public static final int BOOM_ATTACK_ANIMATION_LENGTH = 2000;
    public static final int NOW_BOOM_ATTACK_ANIMATION_LENGTH = 1750;

    // 实体状态
    public static final byte STANDBY_STATUS = -1;           // 待机状态（默认是这个状态，如果没有其它的goal在处理的话）
    public static final byte CHASE_STATUS = 0;              // 追击状态
    public static final byte BOOM_STATUS = 1;               // 延迟状态
    public static final byte NOW_BOOM_STATUS = 2;           // 瞬爆爆炸状态

}
