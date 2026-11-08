package com.zhousproudphoenix.hollow.common.effect;

import com.zhousproudphoenix.hollow.common.registration.EffectsRegistration;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class EtherCorruptionEffect extends AbstractHollowEffect {
    public static final int EFFECT_COLOR = 0x800080;

    public EtherCorruptionEffect() {
        super(MobEffectCategory.HARMFUL, EFFECT_COLOR);
    }

//    1 缓慢 1
//    2 虚弱 I 缓慢 2
//    3 反胃 缓慢 3 视觉扭曲（模拟以太对感知的干扰）
//    4 生命值上限临时削减 缓慢 4
//    5 每 4 秒对自身周围小范围造成一次无视护甲的以太伤害 缓慢 5

    /**
     * 当 isDurationEffectTick 返回 true 时执行
     * @param entity 被附加buff的实体对象
     * @param amplifier 参数
     */
    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide() || !entity.isAlive()) return;
        if (amplifier >= 0) {
            entity.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    10,
                    0,
                    false,
                    true,
                    false
            ));
        }
        if (amplifier >= 1) {
            entity.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    10,
                    1,
                    false,
                    true,
                    false
            ));
            entity.addEffect(new MobEffectInstance(
                    MobEffects.WEAKNESS,
                    10,
                    0,
                    false,
                    true,
                    false
            ));
        }
        if (amplifier >= 2) {
            entity.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    10,
                    2,
                    false,
                    true,
                    false
            ));
        }
        if  (amplifier >= 3) {
            entity.addEffect(new MobEffectInstance(
                    EffectsRegistration.MAX_HEALTH_REDUCTION.get(),
                    10,
                    0,
                    false,
                    true,
                    false
            ));
        }
        if (amplifier >= 4) {
            if (entity instanceof Player player) {
                if (player.tickCount % (20 * 4) == 0) {
                    AABB area = player.getBoundingBox().inflate(2);
                    List<Player> nearbyPlayers = player.level().getEntitiesOfClass(Player.class, area);
                    for (Player target : nearbyPlayers) {
                        if (target.isCreative() || target.isSpectator()) continue;
                        if (!target.isAlive()) continue;
                        target.hurt(player.damageSources().magic(), 1F);
                    }
                }
            }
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
