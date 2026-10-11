package com.zhousproudphoenix.hollow.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class EtherCorruptionEffect extends MobEffect {
    public EtherCorruptionEffect() {
        // 参数：类型（有害/有益/中性），颜色
        super(MobEffectCategory.HARMFUL, 0x800080);
    }

    /**
     * 当isDurationEffectTick返回true时执行
     * @param entity
     * @param amplifier
     */
    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        // 在这里写 Buff 的逻辑，比如每秒扣血、降低移速等
        if (entity.level().isClientSide() || !entity.isAlive()) return;
        if (entity.tickCount % 20 == 0 && amplifier == 1) {
            entity.hurt(entity.damageSources().magic(), 1.0f);
        }
    }

    /**
     * 每一刻执行一次，如果返回true则会执行applyEffectTick
     * @param duration
     * @param amplifier
     * @return
     */
    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
