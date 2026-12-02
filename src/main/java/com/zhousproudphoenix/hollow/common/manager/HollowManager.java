package com.zhousproudphoenix.hollow.common.manager;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowfissureleading.HollowFissureLeadingEntity;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowfissureleading.HollowFissureLeadingType;
import com.zhousproudphoenix.hollow.common.registration.EntitiesRegistration;
import com.zhousproudphoenix.hollow.common.savedata.HollowManagerSaveData;
import com.zhousproudphoenix.hollow.common.util.MathUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class HollowManager {
    /** 0 号空洞到世界出生点的最小距离（格） */
    public static final int PRIMORDIAL_MIN_DISTANCE = 1100;
    /** 0 号空洞到世界出生点的最大距离（格） */
    public static final int PRIMORDIAL_MAX_DISTANCE = 1200;
    /** 出生点环形采样的尝试次数 */
    private static final int NEAR_SPAWN_ATTEMPTS = 96;

    /**
     * 在指定的圆柱体区域内，强制将该区域的生物群系（Biome）转换为目标群系，并在新转换的区域内随机生成指定的矿石。
     * @param serverLevel   目标服务端世界实例（通常是主世界）
     * @param center 圆柱体区域的中心坐标（X, Z 决定圆心，Y 在此方法中仅作参考，会遍历整个世界高度）
     * @param radius 圆柱体的水平半径（方块数）
     * @param targetBiomeKey 要转换成的目标生物群系的注册键（ResourceKey）
     * @param targetOre 要生成的矿石方块状态（如 {@code Blocks.DIAMOND_ORE.defaultBlockState()}）
     * @param oreChance 矿石生成概率（0.0f ~ 1.0f，仅在原本是石头的方块上生效）
     */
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

    /**
     * 在主世界中随机寻找一个符合条件（非海洋、不与现有空洞重叠）的空洞生成点，
     * 并自动将其对齐到该 X-Z 坐标下的真实地表高度（Y轴）。
     * @param overworld    目标服务端维度（必须是主世界 ServerLevel，因为需要调用其地形生成器）
     * @param random       随机数生成器（通常传入 {@code level.getRandom()} 或 {@code player.getRandom()}）
     * @param safeLimit    安全生成半径限制（X 和 Z 坐标将在 -safeLimit 到 +safeLimit 之间随机）
     * @param hollowName   该空洞的名称（用于后续记录或标识）
     * @param attributes   当前已存在的所有空洞列表（用于防止新空洞与旧空洞生成位置重叠）
     * @param radius       该空洞的半径大小
     * @return 一个包含了中心坐标、半径和名称的完整 {@link HollowAttributeData} 实例。
     *         注意：如果重试次数耗尽仍未找到完美位置，将返回最后一次尝试的坐标（可能存在轻微瑕疵）。
     */
    public static HollowAttributeData generateRandomSurfacePosition(ServerLevel overworld,
                                                                    RandomSource random,
                                                                    int safeLimit,
                                                                    String hollowName,
                                                                    List<HollowAttributeData> attributes,
                                                                    int radius) {
        HollowAttributeData hollowAttributeData = new HollowAttributeData();
        BlockPos centerPos = null;
        for (int i = 0; i < 3; i++) {
            int x = random.nextInt(safeLimit * 2 + 1) - safeLimit;
            int z = random.nextInt(safeLimit * 2 + 1) - safeLimit;
            centerPos = new BlockPos(x, 0, z);
            hollowAttributeData.setCenterPos(centerPos);
            hollowAttributeData.setRadius(radius);
            if (isLandRatioSufficient(overworld, hollowAttributeData) && !overlapsWithAnyHollow(hollowAttributeData, attributes)) {
                break;
            }
        }
        int y = overworld.getChunkSource().getGenerator().getBaseHeight(
                centerPos.getX(),
                centerPos.getZ(),
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                overworld,
                overworld.getChunkSource().randomState()
        );
        hollowAttributeData.setCenterPos(new BlockPos(centerPos.getX(), y, centerPos.getZ()));
        hollowAttributeData.setHollowName(hollowName);
        return hollowAttributeData;
    }

    /**
     * 判断一个空洞的范围内部，陆地的占比是否大于70%
     * @param level 世界实例
     * @param attributeData 空洞数据
     * @return 是否大于70%
     */
    public static boolean isLandRatioSufficient(ServerLevel level, HollowAttributeData attributeData) {
        BlockPos centerPos = attributeData.getCenterPos();
        int radius = attributeData.getRadius();
        int landCount = 0;
        int totalSamples = 0;
        int step = Math.max(4, radius / 8);
        for (int dx = -radius; dx <= radius; dx += step) {
            for (int dz = -radius; dz <= radius; dz += step) {
                int x = centerPos.getX() + dx;
                int z = centerPos.getZ() + dz;
                Holder<Biome> biome = level.getChunkSource()
                        .getGenerator()
                        .getBiomeSource()
                        .getNoiseBiome(x >> 2, 63 >> 2, z >> 2, level.getChunkSource().randomState().sampler());
                if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER)) {
                    totalSamples++;
                    continue;
                }
                landCount++;
                totalSamples++;
            }
        }
        if (totalSamples == 0) {
            return false;
        }
        return (float) landCount / totalSamples >= 0.7f;
    }

    /**
     * 检查候选空洞是否与已有的任何空洞发生空间重叠
     * @param candidate 待生成的新空洞数据
     * @param existingHollows 已存在的空洞列表
     * @return true 表示发生重叠，不能在此生成；false 表示安全
     */
    public static boolean overlapsWithAnyHollow(HollowAttributeData candidate, List<HollowAttributeData> existingHollows) {
        for (HollowAttributeData existing : existingHollows) {
            // 计算两个空洞中心点的三维距离平方
            double distanceSqr = MathUtil.getHorizontalDistanceSqr(candidate.getCenterPos(), existing.getCenterPos());
            double radiusSum = candidate.getRadius() + existing.getRadius() + 10.0;
            double radiusSumSqr = radiusSum * radiusSum;
            if (distanceSqr < radiusSumSqr) {
                return true;
            }
        }
        return false;
    }

    /**
     * 生成空洞的方法
     * @param overworld 当前世界的实例
     * @param hollowName 空洞名称
     * @param radius 空洞半径
     */
    public static void generateRandomHollow(ServerLevel overworld, String hollowName, int radius) {
        List<HollowAttributeData> hollowAttributeDataList = HollowManagerSaveData
                .get(overworld)
                .getHollowManagerData()
                .getHollowAttributeDataList();
        HollowAttributeData hollowData = generateRandomSurfacePosition(
                overworld,
                overworld.getRandom(),
                20000,
                hollowName,
                hollowAttributeDataList,
                radius);
        applyNewHollow(overworld, hollowData, hollowAttributeDataList);
    }

    /**
     * 在距离世界出生点 [minDist, maxDist] 的环带内寻找合适的空洞中心。
     * 联机时所有玩家共享同一个世界出生点（{@link ServerLevel#getSharedSpawnPos()}），
     * 用它做锚点可以保证每个玩家看到的 0 号空洞位置一致。
     *
     * @param level    主世界
     * @param name     空洞名称
     * @param radius   空洞半径
     * @param minDist  距出生点的最小距离（格）
     * @param maxDist  距出生点的最大距离（格）
     * @param existing 已有空洞列表（用于避免重叠）
     * @return 找到的空洞数据；环带内全部不可用时退回全图随机
     */
    public static HollowAttributeData generateNearSpawn(ServerLevel level, String name, int radius,
                                                       int minDist, int maxDist,
                                                       List<HollowAttributeData> existing) {
        BlockPos spawn = level.getSharedSpawnPos();
        RandomSource random = level.getRandom();

        for (int i = 0; i < NEAR_SPAWN_ATTEMPTS; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double dist = minDist + random.nextDouble() * (maxDist - minDist);
            int x = spawn.getX() + (int) Math.round(Math.cos(angle) * dist);
            int z = spawn.getZ() + (int) Math.round(Math.sin(angle) * dist);

            HollowAttributeData candidate = new HollowAttributeData();
            candidate.setRadius(radius);
            candidate.setCenterPos(new BlockPos(x, 0, z));

            if (!isLandRatioSufficient(level, candidate)) continue;
            if (overlapsWithAnyHollow(candidate, existing)) continue;

            int y = level.getChunkSource().getGenerator().getBaseHeight(
                    x, z, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    level, level.getChunkSource().randomState());
            candidate.setCenterPos(new BlockPos(x, y, z));
            candidate.setHollowName(name);
            return candidate;
        }

        // 环带内全是海洋、或与已有空洞冲突时，退回全图随机，保证世界加载不会卡住
        return generateRandomSurfacePosition(level, random, 20000, name, existing, radius);
    }

    /**
     * 生成“0 号空洞”：位置限定在出生点附近的环带内，其余流程与 {@link #generateRandomHollow} 一致。
     */
    public static void generateHollowNearSpawn(ServerLevel overworld, String hollowName, int radius,
                                               int minDist, int maxDist) {
        List<HollowAttributeData> hollowAttributeDataList = HollowManagerSaveData
                .get(overworld)
                .getHollowManagerData()
                .getHollowAttributeDataList();
        HollowAttributeData hollowData = generateNearSpawn(
                overworld, hollowName, radius, minDist, maxDist, hollowAttributeDataList);
        applyNewHollow(overworld, hollowData, hollowAttributeDataList);
    }

    /**
     * 新空洞的通用后处理：设置裂隙冷却与 tick、加入列表、标脏、生成一个出口裂隙。
     */
    public static void applyNewHollow(ServerLevel overworld, HollowAttributeData hollowData,
                                      List<HollowAttributeData> hollowAttributeDataList) {
        hollowData.setFissureSpawnCooldown(MathUtil.getRandomIntInRange(overworld.getRandom(), 4, 8) * 20 * 60);
        hollowData.setTick(1);
        // 将新空洞添加到空洞列表中
        hollowAttributeDataList.add(hollowData);
        // 就当前磁盘数据状态设置为脏数据，后续会自动就内存数据保存到磁盘
        HollowManagerSaveData.get(overworld).setDirty();
        // 生成一个出去的空洞裂隙
        spawnHollowFissure(overworld, hollowData, HollowFissureLeadingType.EXIT);
    }

    /**
     * 生成指定空洞内的一个随机坐标
     * @param overworld 主世界对象
     * @param centerPos 空洞中心坐标
     * @param radius 空洞半径
     * @return 空洞内随机的一个坐标
     */
    public static BlockPos getRandomBlockPosInHollow(ServerLevel overworld, BlockPos centerPos, int radius) {
        RandomSource random = overworld.getRandom();
        double angle = random.nextDouble() * Math.PI * 2;
        double r = (radius - 10) * Math.sqrt(random.nextDouble());
        int x = (int) (r * Math.cos(angle)) + centerPos.getX();
        int z = (int) (r * Math.sin(angle)) + centerPos.getZ();
        int y = overworld.getChunkSource().getGenerator().getBaseHeight(
                x, z,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                overworld,
                overworld.getChunkSource().randomState()
        );
        return new BlockPos(x, y, z);
    }

    /**
     * 判断当前hollowData是否可以生成新的空洞裂隙
     * @param hollowData 空洞对象
     * @param fissureLeadingType 裂隙类型
     * @return 是否在空洞中生成这个类型的裂隙
     */
    public static boolean canSpawnNewFissure(HollowAttributeData hollowData, HollowFissureLeadingType fissureLeadingType) {
        Map<UUID, BlockPos> fissureLeadingMap = hollowData.getHollowFissureLeading().get(fissureLeadingType);
        // 旧存档的空洞数据里没有这个字段，读出来是 0 —— 直接取模会抛 ArithmeticException: / by zero，
        // 而且这段在 WorldTickHandler 里每 tick 跑，等于进旧存档必崩。这里夹到最小值 1。
        int cooldown = Math.max(1, hollowData.getFissureSpawnCooldown());
        if (hollowData.getTick() % cooldown != 0) {
            return false;
        }
        if (fissureLeadingMap == null) {
            return true;
        }
        return fissureLeadingMap.size() < fissureLeadingType.getMaxCount(hollowData.getRadius());
    }

    /**
     * 生成随机类型的空洞裂隙
     * @param overworld 主世界对象
     * @param hollowData 空洞数据
     * @param fissureLeadingType 裂隙类型
     */
    public static void spawnHollowFissure(ServerLevel overworld,
                                          HollowAttributeData hollowData,
                                          HollowFissureLeadingType fissureLeadingType) {
        HollowFissureLeadingEntity fissure1 = new HollowFissureLeadingEntity(
                EntitiesRegistration.HOLLOW_FISSURE_LEADING.get(), overworld);
        fissure1.init(
                fissureLeadingType,
                null,
                hollowData,
                getRandomBlockPosInHollow(overworld, hollowData.getCenterPos(), hollowData.getRadius()), overworld);
        if (fissureLeadingType == HollowFissureLeadingType.LINKED) {
            HollowFissureLeadingEntity fissure2 = new HollowFissureLeadingEntity(
                    EntitiesRegistration.HOLLOW_FISSURE_LEADING.get(), overworld);
            fissure2.init(
                    fissureLeadingType,
                    fissure1.getUUID(),
                    hollowData,
                    getRandomBlockPosInHollow(overworld, hollowData.getCenterPos(), hollowData.getRadius()), overworld);
            fissure1.setTargetUuid(fissure2.getUUID());
        }
    }
}
