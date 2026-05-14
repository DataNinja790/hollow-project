package com.example.examplemod.entity.tyrfing;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * tyrfing的属性存放
 */
public class TyrfingAttributes {
    public final static Double DEFAULT_MAX_HEALTH = 40.0D;          // 初始血量
    public final static Double DEFAULT_MOVEMENT_SPEED = 0.30D;      // 初始移动速度
    public final static Double DEFAULT_ATTACK_DAMAGE = 20.0D;       // 初始伤害
    public final static Double DEFAULT_FOLLOW_RANGE = 8.0D;         // 初始追踪范围
    public static final Double ATTACK_CHASE_MULTIPLIER = 1.1D;      // 攻击状态下的ai移速倍率
    public static final Float LOOK_DISTANCE = 10.0F;                // 注视距离（单位是格子）
    public static final Double STROLL_SPEED_MODIFIER = 1.0D;        // 怪物在闲逛状态下的ai速度倍率
    public static final Integer TARGET_SCAN_INTERVAL = 10;          // 扫描周围其它生物的时间间隔

    /**
     * 必须有这个静态方法创建属性
     * @return 实体属性
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                // 设置初始血量上线
                .add(Attributes.MAX_HEALTH, DEFAULT_MAX_HEALTH)
                // 设置初始移动速度
                .add(Attributes.MOVEMENT_SPEED, DEFAULT_MOVEMENT_SPEED)
                // 设置初始伤害
                .add(Attributes.ATTACK_DAMAGE, DEFAULT_ATTACK_DAMAGE)
                // 设置初始追踪范围
                .add(Attributes.FOLLOW_RANGE, DEFAULT_FOLLOW_RANGE);
    }
}
