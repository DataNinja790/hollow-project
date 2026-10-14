package com.zhousproudphoenix.hollow.common.item.armoritem;

import net.minecraft.world.entity.player.Player;

public interface ArmorSetEffect {
    /**
     * 穿上某一个装备时触发的效果
     * @param player 玩家对象
     */
    default void onEquip(Player player) {}

    /**
     * 脱下某一个装备时触发的效果
     * @param player 玩家对象
     */
    default void onUnequip(Player player) {}

    /**
     * 四件套穿齐时触发的效果
     * @param player 玩家对象
     */
    default void onFullSetEquipped(Player player) {}

    /**
     * 变成不满足四件套穿齐时触发的效果
     * @param player 玩家对象
     */
    default void onFullSetBroken(Player player) {}
}
