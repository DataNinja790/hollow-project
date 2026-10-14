package com.zhousproudphoenix.hollow.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class EtherCorruptionEffect extends AbstractHollowEffect {
    public static final int EFFECT_COLOR = 0x800080;

    public EtherCorruptionEffect() {
        super(MobEffectCategory.HARMFUL, EFFECT_COLOR);
    }

    /**
     * 当 isDurationEffectTick 返回 true 时执行
     * @param entity 被附加buff的实体对象
     * @param amplifier 参数
     */
    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide() || !entity.isAlive()) return;
        if (entity.tickCount % 20 == 0 && amplifier == 1) {
            entity.hurt(entity.damageSources().magic(), 1.0f);
        }
    }

    /**
     * 每一刻执行一次，如果返回true则会执行applyEffectTick
     * @param duration 参数
     * @param amplifier 参数
     * @return 是否执行 applyEffectTick 方法
     */
    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
