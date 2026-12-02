package com.zhousproudphoenix.hollow.common.util;

import net.minecraft.world.item.ItemStack;

/**
 * 记录"当前线程正在发射的是哪把弩"。
 * 弩在 use() 里同步调用 performShooting → getArrow → createArrow，
 * 所以用 ThreadLocal 就能在 createArrow 里拿到发射它的那把弩。
 */
public final class CrossbowShotContext {
    private static final ThreadLocal<ItemStack> CURRENT = new ThreadLocal<>();

    private CrossbowShotContext() {
    }

    public static void set(ItemStack stack) {
        CURRENT.set(stack);
    }

    public static ItemStack get() {
        ItemStack stack = CURRENT.get();
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public static void clear() {
        CURRENT.remove();
    }
}