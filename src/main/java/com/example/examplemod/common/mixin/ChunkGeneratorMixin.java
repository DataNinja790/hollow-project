package com.example.examplemod.common.mixin;

import com.example.examplemod.common.data.HollowAttributeData;
import com.example.examplemod.common.data.savedata.HollowManagerSaveData;
import com.example.examplemod.common.registration.ModBiomes;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Mixin(NoiseBasedChunkGenerator.class)
public class ChunkGeneratorMixin {

    @Inject(method = "createBiomes", at = @At("RETURN"), cancellable = true)
    private void onCreateBiomes(Executor pExecutor,
                                RandomState pRandomState,
                                Blender pBlender,
                                StructureManager pStructureManager,
                                ChunkAccess pChunk,
                                CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir) {

        // 1. 获取原方法返回的 Future 任务
        CompletableFuture<ChunkAccess> originalFuture = cir.getReturnValue();
        if (originalFuture == null) return;

        // 2. 借由 thenApply，在原版异步生成群系【彻底完成后】，再执行我们的空洞群系覆盖
        CompletableFuture<ChunkAccess> modifiedFuture = originalFuture.thenApply(chunk -> {
            try {
                hollow$modifyChunkBiomes(chunk);
            } catch (Exception e) {
                System.err.println("[HollowMod] 修改区块群系发生异常: " + e.getMessage());
            }
            return chunk;
        });

        // 3. 将包装了我们修改逻辑的新 Future 重新注入回返回值中
        cir.setReturnValue(modifiedFuture);
    }

    @Unique
    private void hollow$modifyChunkBiomes(ChunkAccess chunk) {
        // 1. 安全获取 MinecraftServer 实例
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;

        // 2. 获取群系注册表并安全拿到空洞群系 Holder
        Registry<Biome> biomeRegistry = server.registryAccess().registryOrThrow(Registries.BIOME);
        Optional<Holder.Reference<Biome>> hollowHolderOpt = biomeRegistry.getHolder(ModBiomes.HOLLOW_BIOME);
        if (hollowHolderOpt.isEmpty()) {
            return;
        }
        Holder<Biome> hollowBiomeHolder = hollowHolderOpt.get();

        // 3. 安全获取主世界并拿到空洞存储数据
        ServerLevel level = server.getLevel(Level.OVERWORLD);
        if (level == null) return;

        HollowManagerSaveData hollowManagerSaveData = HollowManagerSaveData.get(level);
        if (hollowManagerSaveData.getHollowManagerData() == null) return;

        List<HollowAttributeData> hollowAttributeDataList =
                hollowManagerSaveData.getHollowManagerData().getHollowAttributeDataList();

        if (hollowAttributeDataList == null || hollowAttributeDataList.isEmpty()) return;

        // 4. 获取当前生成的区块基本信息
        ChunkPos chunkPos = chunk.getPos();
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();

        boolean chunkModified = false;
        LevelChunkSection[] sections = chunk.getSections();

        // 5. 遍历区块的每一个 Section 段 (16x16x16)
        for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
            LevelChunkSection section = sections[sectionIndex];
            if (section == null) continue;

            // 6. 强转可写调色板
            if (section.getBiomes() instanceof PalettedContainer<Holder<Biome>> writableContainer) {

                // 计算当前 Section 底部对应的实际世界 Y 坐标
                int sectionMinY = chunk.getMinBuildHeight() + (sectionIndex << 4);

                // 每个 Section 在群系精度下是 4x4x4 的格子（1.15+ 三维群系表示）
                for (int bX = 0; bX < 4; bX++) {
                    int realBlockX = minX + (bX << 2);

                    for (int bZ = 0; bZ < 4; bZ++) {
                        int realBlockZ = minZ + (bZ << 2);

                        for (int bY = 0; bY < 4; bY++) {
                            int realBlockY = sectionMinY + (bY << 2);

                            // 判断该点坐标是否在空洞内
                            if (hollow$isInsideHollowList(realBlockX, realBlockY, realBlockZ, hollowAttributeDataList)) {
                                writableContainer.set(bX, bY, bZ, hollowBiomeHolder);
                                chunkModified = true;
                            }
                        }
                    }
                }
            }
        }

        // 7. 标记区块已修改
        if (chunkModified) {
            chunk.setUnsaved(true);
        }
    }

    @Unique
    private boolean hollow$isInsideHollowList(int bx, int by, int bz, List<HollowAttributeData> dataList) {
        for (HollowAttributeData attributeData : dataList) {
            if (attributeData.getCenterPos() == null) continue;

            long dx = bx - attributeData.getCenterPos().getX();
            long dy = by - attributeData.getCenterPos().getY();
            long dz = bz - attributeData.getCenterPos().getZ();
            long distanceSq = dx * dx + dy * dy + dz * dz;
            long radius = attributeData.getRadius();

            if (distanceSq < radius * radius) {
                return true;
            }
        }
        return false;
    }
}