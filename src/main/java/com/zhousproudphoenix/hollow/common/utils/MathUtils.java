package com.zhousproudphoenix.hollow.common.utils;

import net.minecraft.util.RandomSource;

public class MathUtils {
    /**
     * 生成一个在 min 到 max 范围内的随机整数，包含 min 和 max
     * @param random 随机器 (传入 level.getRandom())
     * @param min    最小值
     * @param max    最大值
     * @return min 到 max 之间的一个随机整数，包含 min 和 max
     */
    public static int getRandomIntInRange(RandomSource random, int min, int max) {
        if (min >= max) {
            return min;
        }
        return random.nextInt(max - min + 1) + min;
    }
}
