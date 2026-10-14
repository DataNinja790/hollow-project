package com.zhousproudphoenix.hollow.common.effect;

import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import com.zhousproudphoenix.hollow.common.manager.PlayerManager;
import com.zhousproudphoenix.hollow.common.registration.EffectsRegistration;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class EtherWardEffect extends AbstractHollowEffect {
    public static final int EFFECT_COLOR = 0x800080;

    public EtherWardEffect() {
        super(MobEffectCategory.BENEFICIAL, EFFECT_COLOR);
    }

    @Override
    public void onFirstApplied(Player player) {
        if (!PlayerManager.isValidServerPlayerInOverworld(player)) {
            return;
        }
        AgentAttributeData agentAttributeData = PlayerManager.getAgentAttributeData(player);
        if (agentAttributeData == null) {
            return;
        }
        PlayerManager.clearEtherCorruption(player, agentAttributeData);
        PlayerManager.setEtherCorruptionStagnant(agentAttributeData);
    }

    @Override
    public void onRemoved(Player player) {
        if (!PlayerManager.isValidServerPlayerInOverworld(player)) {
            return;
        }
        PlayerManager.setEtherCorruptionDecreasing(PlayerManager.getAgentAttributeData(player));
    }
}
