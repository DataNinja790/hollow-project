package com.zhousproudphoenix.hollow.common.effect;

import com.zhousproudphoenix.hollow.common.manager.PlayerManager;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public abstract class AbstractHollowEffect extends MobEffect {
    protected AbstractHollowEffect(MobEffectCategory pCategory, int pColor) {
        super(pCategory, pColor);
    }

    /**
     * 返回可以消除这个 buff 的物品列表，返回空列表让这个 buff 无法被任何物品消除
     * @return 物品列表
     */
    @Override
    public List<ItemStack> getCurativeItems() {
        return java.util.Collections.emptyList();
    }

    /**
     * buff 附加的时候执行一次的方法
     * @param player 玩家对象
     */
    public void onFirstApplied(Player player, int amplifier) {}

    /**
     * buff 被移除时触发一次
     * @param player 玩家对象
     */
    public void onRemoved(Player player, int amplifier) {}
}
