package com.zhousproudphoenix.hollow.common.utils;

import net.minecraft.util.RandomSource;

public class MathUtils {
    /**
     * 🎯 生成一个在 [min, max] 范围内的随机整数 (包含 min 和 max)
     * @param random 随机器 (传入 level.getRandom())
     * @param min    最小值 (例如 10)
     * @param max    最大值 (例如 50)
     * @return min 到 max 之间的一个随机整数
     */
    public static int getRandomIntInRange(RandomSource random, int min, int max) {
        if (min >= max) {
            return min;
        }
        // 核心公式：nextInt(N) 会生成 0 到 N-1 的数字。
        // 比如想生成 10 到 50，先算出差值 40。
        // nextInt(41) 会生成 0~40，最后加上底薪 10，就变成了 10~50。
        return random.nextInt(max - min + 1) + min;
    }
}
