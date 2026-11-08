package com.zhousproudphoenix.hollow.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class MaxHealthReductionEffect extends MobEffect {

    // 专属 UUID，用于精确标识这个修饰符。千万不能和其他效果或装备重复
    private static final UUID HEALTH_REDUCTION_UUID = UUID.fromString("d2b38f54-8a2b-4e6c-a5e3-7f4b1c9d8e2a");

    // 每级扣减的血量（2.0D 代表 1 颗心）
    private static final double REDUCTION_PER_LEVEL = 2.0D;

    public MaxHealthReductionEffect() {
        // 分类：HARMFUL (负面效果)，颜色：深红色 (0x990000)
        super(MobEffectCategory.HARMFUL, 0x990000);
    }

    /**
     * 当实体获得此效果（或等级发生变化）时调用
     */
    @Override
    public void addAttributeModifiers(@NotNull LivingEntity entity, @NotNull AttributeMap attributeMap, int amplifier) {
        // 计算扣减量。amplifier 为 0 是 I 级，扣 2 点；amplifier 为 1 是 II 级，扣 4 点。
        double amountToReduce = -REDUCTION_PER_LEVEL * (amplifier + 1);

        AttributeModifier modifier = new AttributeModifier(
                HEALTH_REDUCTION_UUID,
                "max_health_reduction_penalty",
                amountToReduce,
                AttributeModifier.Operation.ADDITION // 直接做加法（因为是负数，所以是减）
        );

        // 获取最大生命值属性并添加修饰符
        AttributeInstance maxHealth = attributeMap.getInstance(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            // 先移除旧的，防止叠加出错
            maxHealth.removeModifier(HEALTH_REDUCTION_UUID);
            maxHealth.addPermanentModifier(modifier);
        }

        // 🚨 极其重要：如果上限减少后，当前血量超出了新上限，必须限制当前血量
        if (entity.getHealth() > entity.getMaxHealth()) {
            entity.setHealth(entity.getMaxHealth());
        }
    }

    /**
     * 当效果结束、被移除、或喝牛奶时调用
     */
    @Override
    public void removeAttributeModifiers(@NotNull LivingEntity entity, @NotNull AttributeMap attributeMap, int amplifier) {
        AttributeInstance maxHealth = attributeMap.getInstance(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            // 精确移除修饰符，血量上限会恢复
            maxHealth.removeModifier(HEALTH_REDUCTION_UUID);
        }
    }
}
