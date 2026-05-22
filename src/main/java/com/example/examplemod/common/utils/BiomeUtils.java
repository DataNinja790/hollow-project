package com.example.examplemod.common.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashSet;
import java.util.Set;

public class BiomeUtils {
    public static void forceSetBiomeInCylinder(ServerLevel serverLevel,
                                               BlockPos center,
                                               int radius,
                                               ResourceKey<Biome> targetBiomeKey) {
        // 1. 从注册表捞出目标群系实例
        Holder<Biome> targetBiomeHolder = serverLevel.registryAccess()
                .registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(targetBiomeKey);
        Set<LevelChunk> modifiedChunks = new HashSet<>();
        int radiusSqr = radius * radius;
        int centerX = center.getX();
        int centerZ = center.getZ();
        // 2. 核心暴力覆写：X 和 Z 步长为 4 (群系存储精度 4x4x4)
        for (int x = centerX - radius; x <= centerX + radius; x += 4) {
            for (int z = centerZ - radius; z <= centerZ + radius; z += 4) {
                int dx = x - centerX;
                int dz = z - centerZ;
                // 欧几里得距离判定（正圆）
                if (dx * dx + dz * dz <= radiusSqr
                        && serverLevel.isLoaded(new BlockPos(x, 0, z))
                        && serverLevel.getBiome(new BlockPos(x, 0, z)) != targetBiomeKey) {
                    // 纵向刷满整个世界高度
                    for (int y = serverLevel.getMinBuildHeight(); y < serverLevel.getMaxBuildHeight(); y += 4) {
                        BlockPos targetPos = new BlockPos(x, y, z);
                        LevelChunk chunk = serverLevel.getChunkAt(targetPos);
                        int sectionIndex = serverLevel.getSectionIndex(y);
                        LevelChunkSection[] sections = chunk.getSections();

                        if (sectionIndex >= 0 && sectionIndex < sections.length) {
                            LevelChunkSection section = sections[sectionIndex];
                            @SuppressWarnings("unchecked")
                            PalettedContainer<Holder<Biome>> biomeContainer = (PalettedContainer<Holder<Biome>>) section.getBiomes();

                            if (biomeContainer != null) {
                                int localX = (x >> 2) & 3;
                                int localY = (y >> 2) & 3;
                                int localZ = (z >> 2) & 3;
                                biomeContainer.set(localX, localY, localZ, targetBiomeHolder);
                            }
                        }
                        chunk.setUnsaved(true);
                        modifiedChunks.add(chunk);
                    }
                }
            }
        }
        // 3. 核心修正：构建网络包并广播给附近的玩家客户端
        for (LevelChunk chunk : modifiedChunks) {
            ClientboundLevelChunkWithLightPacket packet = new ClientboundLevelChunkWithLightPacket(
                    chunk,
                    serverLevel.getLightEngine(),
                    null,
                    null
            );
            serverLevel.getChunkSource().chunkMap.getPlayers(chunk.getPos(), false).forEach(serverPlayer -> {
                serverPlayer.connection.send(packet);
            });
        }
    }

    public static BlockPos getRandomSurfacePos(ServerLevel level, BlockPos center, int minRadius, int maxRadius) {
        // 使用当前世界的随机器，保证随机种子的一致性
        RandomSource random = level.getRandom();

        // 1. 使用极坐标算法（圆环随机）：这样能保证坐标均匀分布在一个圆环区域内
        double angle = random.nextDouble() * 2 * Math.PI; // 随机角度 (0 ~ 360度)
        int distance = minRadius + random.nextInt(maxRadius - minRadius + 1); // 随机距离

        // 算出了最终的 X 和 Z
        int targetX = center.getX() + (int) (Math.cos(angle) * distance);
        int targetZ = center.getZ() + (int) (Math.sin(angle) * distance);

        // 2. 🎯 核心黑科技：利用原版高度图，从天上下降扫描，找到真实的物理地表！
        // MOTION_BLOCKING_NO_LEAVES 意思是：忽略树叶，但碰到石头、泥土、木头等实体方块就停下
        int targetY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, targetX, targetZ);

        return new BlockPos(targetX, targetY, targetZ);
    }

    public static BlockPos generateRandomSurfacePosition(ServerLevel overworld, RandomSource random, int safeLimit) {
        // random.nextInt(N) 会生成 0 到 N-1 的随机数
        // 比如 safeLimit 是 10000，我们要生成 -10000 到 +10000 的数
        int x = random.nextInt(safeLimit * 2 + 1) - safeLimit;
        int z = random.nextInt(safeLimit * 2 + 1) - safeLimit;
        // 获取当前空洞中心的高度
        int y = overworld.getChunkSource().getGenerator().getBaseHeight(
                x,
                z,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                overworld,
                overworld.getChunkSource().randomState()
        );
        return new BlockPos(x, y, z);
    }

    public static double getHorizontalDistanceSqr(BlockPos pos1, BlockPos pos2) {
        double dx = pos1.getX() - pos2.getX();
        double dz = pos1.getZ() - pos2.getZ();
        return dx * dx + dz * dz;
    }
}
