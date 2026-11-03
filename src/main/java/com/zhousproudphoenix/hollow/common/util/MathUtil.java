package com.zhousproudphoenix.hollow.common.util;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

public class MathUtil {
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

    /**
     * 计算两个方块坐标之间的水平距离平方
     * @param pos1 第一个方块坐标
     * @param pos2 第二个方块坐标
     * @return 两个坐标在水平面（X-Z）上的距离平方
     */
    public static double getHorizontalDistanceSqr(BlockPos pos1, BlockPos pos2) {
        double dx = pos1.getX() - pos2.getX();
        double dz = pos1.getZ() - pos2.getZ();
        return dx * dx + dz * dz;
    }
}
