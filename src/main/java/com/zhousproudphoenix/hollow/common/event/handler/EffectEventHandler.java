package com.zhousproudphoenix.hollow.common.event.handler;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.effect.AbstractHollowEffect;
import com.zhousproudphoenix.hollow.common.manager.PlayerManager;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EffectEventHandler {
    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof Player player) || !PlayerManager.isValidServerPlayerInOverworld(player)) {
            return;
        }
        if (event.getOldEffectInstance() != null) {
            return;
        }
        if (!(event.getEffectInstance().getEffect() instanceof AbstractHollowEffect effect)) {
            return;
        }
        effect.onFirstApplied(player);
    }

    @SubscribeEvent
    public static void onEffectRemove(MobEffectEvent.Remove event) {
        if (!(event.getEntity() instanceof Player player) || !PlayerManager.isValidServerPlayerInOverworld(player)) {
            return;
        }
        if (!(event.getEffect() instanceof AbstractHollowEffect effect)) {
            return;
        }
        effect.onRemoved(player);
    }

    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        if (!(event.getEntity() instanceof Player player) || !PlayerManager.isValidServerPlayerInOverworld(player)) {
            return;
        }
        MobEffectInstance instance = event.getEffectInstance();
        if (instance == null) {
            return;
        }
        if (!(instance.getEffect() instanceof AbstractHollowEffect effect)) {
            return;
        }
        effect.onRemoved(player);
    }
}
