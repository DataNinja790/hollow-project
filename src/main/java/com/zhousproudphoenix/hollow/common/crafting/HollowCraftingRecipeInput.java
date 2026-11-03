package com.zhousproudphoenix.hollow.common.crafting;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Forge 1.20.1：用 Container 代替 1.21.1 的 RecipeInput
 * 只用于把 4 个输入槽传给 Recipe#matches / assemble
 */
public class HollowCraftingRecipeInput implements Container {

    private final List<ItemStack> items;

    public HollowCraftingRecipeInput(List<ItemStack> items) {
        this.items = items;
    }

    @Override public int getContainerSize() { return items.size(); }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) if (!s.isEmpty()) return false;
        return true;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return (slot >= 0 && slot < items.size()) ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override public @NotNull ItemStack removeItem(int slot, int amount) { return ItemStack.EMPTY; }

    @Override public @NotNull ItemStack removeItemNoUpdate(int slot) { return ItemStack.EMPTY; }

    @Override public void setItem(int slot, @NotNull ItemStack stack) { /* 只读 */ }

    @Override public void setChanged() { }

    @Override public boolean stillValid(@NotNull Player player) { return true; }

    @Override public void clearContent() { }
}