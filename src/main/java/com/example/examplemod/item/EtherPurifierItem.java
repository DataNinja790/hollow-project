package com.example.examplemod.item;

import com.example.examplemod.common.data.AgentAttributeData;
import com.example.examplemod.common.registration.ModEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.example.examplemod.common.data.capability.AgentAttributeCapability;
import org.jetbrains.annotations.NotNull;

import static com.example.examplemod.common.data.capability.AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY;

public class EtherPurifierItem extends Item {
    public EtherPurifierItem(Properties properties) {
        super(properties);
    }

    // 当玩家右键点击时触发
    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level,
                                                           Player player,
                                                           @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        AgentAttributeData agentAttributeData = player.getCapability(AGENT_ATTRIBUTE_CAPABILITY).resolve().get();
        // 检查玩家身上是否有以太腐蚀的进度条
        if (agentAttributeData.getEtherCorruption() > 0) {
            // 减少以太侵蚀进度条50点
            player.getCapability(AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY).ifPresent(data -> {
                data.setEtherCorruption(Math.max(data.getEtherCorruption() - 50, 0));
            });
            // 播放一个清脆的“净化”音效
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.5F);
            // 消耗掉一个物品
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResultHolder.success(stack);
        }

        // 如果玩家没腐蚀，就不让使用
        return InteractionResultHolder.pass(stack);
    }
}
