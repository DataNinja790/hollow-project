package com.zhousproudphoenix.hollow.common.utils;

import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import com.zhousproudphoenix.hollow.common.savedata.HollowManagerSaveData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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
                                               ResourceKey<Biome> targetBiomeKey,
                                               BlockState targetOre,
                                               float oreChance) {

        Holder<Biome> targetBiomeHolder = serverLevel.registryAccess()
                .registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(targetBiomeKey);

        int radiusSqr = radius * radius;
        int centerX = center.getX();
        int centerZ = center.getZ();
        RandomSource random = serverLevel.getRandom();

        Set<LevelChunk> modifiedChunks = new HashSet<>();

        // 1. 全局复用可变坐标对象 (0 GC 压力)
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        int minHeight = serverLevel.getMinBuildHeight();
        int maxHeight = serverLevel.getMaxBuildHeight();

        // 2. 遍历 4x4x4 Quart 采样点
        for (int x = centerX - radius - 2; x <= centerX + radius + 2; x += 4) {
            int dx = x - centerX;
            int dxSqr = dx * dx;

            for (int z = centerZ - radius - 2; z <= centerZ + radius + 2; z += 4) {
                int dz = z - centerZ;
                int distSqr = dxSqr + dz * dz;

                // 粗略范围过滤
                if (distSqr > radiusSqr + 32) continue;

                // 检查区块是否加载
                int chunkX = x >> 4;
                int chunkZ = z >> 4;
                if (!serverLevel.hasChunk(chunkX, chunkZ)) continue;

                LevelChunk chunk = serverLevel.getChunk(chunkX, chunkZ);
                LevelChunkSection[] sections = chunk.getSections();

                boolean inBiomeRadius = distSqr <= radiusSqr + 8;

                for (int y = minHeight; y < maxHeight; y += 4) {
                    int sectionIndex = serverLevel.getSectionIndex(y);
                    if (sectionIndex < 0 || sectionIndex >= sections.length) continue;

                    LevelChunkSection section = sections[sectionIndex];
                    if (section == null) continue;

                    int localX = (x >> 2) & 3;
                    int localY = (y >> 2) & 3;
                    int localZ = (z >> 2) & 3;

                    PalettedContainer<Holder<Biome>> biomeContainer = (PalettedContainer<Holder<Biome>>) section.getBiomes();
                    Holder<Biome> currentBiome = biomeContainer.get(localX, localY, localZ);

                    // 【关键判断】检查在修改前，该区域是否【已经是】空洞群系
                    boolean wasAlreadyTargetBiome = currentBiome.is(targetBiomeKey);

                    // 核心控制：如果已经是空洞群系，说明过去已经处理过了，直接跳过！不改群系，也不再刷矿石
                    if (wasAlreadyTargetBiome) continue;

                    // --- [模块 A：处理群系] ---
                    // 只有在半径范围内，且之前不是空洞群系的，才进行转换
                    if (inBiomeRadius) {
                        biomeContainer.set(localX, localY, localZ, targetBiomeHolder);
                        chunk.setUnsaved(true);
                        modifiedChunks.add(chunk);

                        // --- [模块 B：处理矿石生成] ---
                        // 只有【新转换】的区域，且 Section 不全是空气时，才进行一次性的 4x4x4 矿石随机生成
                        if (!section.hasOnlyAir()) {
                            for (int bx = 0; bx < 4; bx++) {
                                int realX = x + bx;
                                int bdx = realX - centerX;
                                int bdxSqr = bdx * bdx;

                                for (int bz = 0; bz < 4; bz++) {
                                    int realZ = z + bz;
                                    int bdz = realZ - centerZ;

                                    // 精确判定方块点是否在圆柱内
                                    if (bdxSqr + bdz * bdz > radiusSqr) continue;

                                    for (int by = 0; by < 4; by++) {
                                        int realY = y + by;

                                        mutablePos.set(realX, realY, realZ);
                                        BlockState currentState = chunk.getBlockState(mutablePos);

                                        if (currentState.is(Blocks.STONE) && random.nextFloat() < oreChance) {
                                            chunk.setBlockState(mutablePos, targetOre, false);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. 只有真正发生了【新转换】的 Chunk 才会触发网络发包同步
        if (modifiedChunks.isEmpty()) return;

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

    /**
     * 生成空洞的方法
     * @param overworld     当前世界的实例
     * @param hollowName    空洞名称
     * @param radius        空洞半径
     * @return              空洞对象
     */
    public static HollowAttributeData generateRandomHollow(ServerLevel overworld, String hollowName, Integer radius) {
        HollowManagerSaveData hollowManagerSaveData = HollowManagerSaveData.get(overworld);
        HollowAttributeData hollowAttributeData = new HollowAttributeData();
        // 生成随机坐标
        BlockPos centerPos = BiomeUtils.generateRandomSurfacePosition(overworld, overworld.getRandom(), 20000);
        // 设置空洞中心坐标
        hollowAttributeData.setCenterPos(centerPos);
        // 设置空洞半径
        hollowAttributeData.setRadius(MathUtils.getRandomIntInRange(RandomSource.create(), 100, 300));
        if (radius != null && radius > 0) {
            // 如果有设置空洞半径，则用外部设置的
            hollowAttributeData.setRadius(radius);
        }
        // 设置空洞名称
        hollowAttributeData.setHollowName(hollowName);
        // 将新空洞添加到空洞列表中
        hollowManagerSaveData.getHollowManagerData().getHollowAttributeDataList().add(hollowAttributeData);
        // 就当前磁盘数据状态设置为脏数据，后续会自动就内存数据保存到磁盘
        hollowManagerSaveData.setDirty();
        return hollowAttributeData;
    }
}
