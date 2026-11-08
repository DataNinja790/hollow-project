package com.zhousproudphoenix.hollow.common.item;

import com.zhousproudphoenix.hollow.common.data.AgentAttributeData;
import com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability;
import com.zhousproudphoenix.hollow.common.manager.PlayerManager;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import static com.zhousproudphoenix.hollow.common.capability.AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY;

public class CorruptionPurgeMedicineItem extends Item {
    public CorruptionPurgeMedicineItem(Properties properties) {super(properties);}
    // 当玩家右键点击时触发
    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level,
                                                           Player player,
                                                           @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!PlayerManager.isValidServerPlayerInOverworld(player)) {
            return InteractionResultHolder.pass(stack);
        }
        AgentAttributeData agentAttributeData = PlayerManager.getAgentAttributeData(player);
        if (agentAttributeData == null
                || agentAttributeData.getEtherCorruption() == 0
                && agentAttributeData.getEtherCorruptionLevel() == -1) {
            return InteractionResultHolder.pass(stack);
        }
        // 减少以太等级二级，清空以太侵蚀，并获得生命值回复1和抗性1持续10秒
        agentAttributeData.decrementEtherCorruptionLevel();
        agentAttributeData.decrementEtherCorruptionLevel();
        agentAttributeData.setEtherCorruption(0);
        MobEffectInstance regeneration = new MobEffectInstance(
                MobEffects.REGENERATION,
                20 * 10,
                0
        );
        player.addEffect(regeneration);
        MobEffectInstance resistance = new MobEffectInstance(
                MobEffects.DAMAGE_RESISTANCE,
                20 * 10,
                0
        );
        player.addEffect(resistance);
        // 播放一个清脆的“净化”音效
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.5F);
        // 消耗掉一个物品
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.success(stack);
    }
}
