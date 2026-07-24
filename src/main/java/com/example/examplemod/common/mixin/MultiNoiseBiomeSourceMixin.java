package com.example.examplemod.common.mixin;

import com.example.examplemod.common.data.HollowAttributeData;
import com.example.examplemod.common.data.savedata.HollowManagerSaveData;
import com.example.examplemod.common.registration.ModBiomes;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Mixin(MultiNoiseBiomeSource.class)
public class MultiNoiseBiomeSourceMixin {

    // 使用缓存变量，避免在极高频的异步调用中拖垮服务器性能
    @Unique
    private Holder<Biome> hollow$cachedBiome = null;

    @Unique
    private long hollow$lastCacheTime = 0;

    @Unique
    private List<HollowAttributeData> hollow$cachedDataList = null;

    @Unique
    private java.util.Set<Holder<Biome>> hollow$cachedPossibleBiomes = null;

    @Inject(method = "getNoiseBiome", at = @At("HEAD"), cancellable = true)
    private void onGetNoiseBiome(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        // 1. 坐标转换：getNoiseBiome 的入参 x, y, z 是“群系采样坐标”（1个单位 = 4个方块）
        // 必须左移 2 位 (<< 2) 或者乘以 4，才能转换为实际的世界方块坐标进行距离计算
        int realX = x << 2;
        int realY = y << 2;
        int realZ = z << 2;

        // 2. 尝试更新缓存（内部有时间限制，不会每次都执行）
        hollow$updateCache();

        // 3. 检查缓存数据是否就绪
        if (hollow$cachedBiome != null && hollow$cachedDataList != null && !hollow$cachedDataList.isEmpty()) {
            // 4. 判断当前实际坐标是否在空洞内
            if (hollow$isInsideHollowList(realX, realY, realZ, hollow$cachedDataList)) {
                // 如果在空洞内，直接拦截原版生成，返回我们的自定义群系
                cir.setReturnValue(hollow$cachedBiome);
            }
        }
    }

    @Unique
    private void hollow$updateCache() {
        long currentTime = System.currentTimeMillis();
        // 性能优化：每 5 秒（5000 毫秒）才重新获取一次主世界的数据，避免文件 IO 和线程争抢
        if (currentTime - hollow$lastCacheTime < 5000) {
            return;
        }
        hollow$lastCacheTime = currentTime;

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        // 如果服务器尚未完全启动（世界生成初期可能发生），则跳过
        if (server == null) return;

        // 缓存空洞群系的 Holder
        if (hollow$cachedBiome == null) {
            Registry<Biome> biomeRegistry = server.registryAccess().registryOrThrow(Registries.BIOME);
            Optional<Holder.Reference<Biome>> hollowHolderOpt = biomeRegistry.getHolder(ModBiomes.HOLLOW_BIOME);
            hollowHolderOpt.ifPresent(biomeReference -> hollow$cachedBiome = biomeReference);
        }

        // 缓存空洞数据列表（指定获取主世界数据）
        ServerLevel level = server.getLevel(Level.OVERWORLD);
        if (level == null) return;

        HollowManagerSaveData hollowManagerSaveData = HollowManagerSaveData.get(level);
        if (hollowManagerSaveData != null && hollowManagerSaveData.getHollowManagerData() != null) {
            hollow$cachedDataList = hollowManagerSaveData.getHollowManagerData().getHollowAttributeDataList();
        }
    }

    @Unique
    private boolean hollow$isInsideHollowList(int bx, int by, int bz, List<HollowAttributeData> dataList) {
        // 由于频繁调用，尽量不要在此处实例化新对象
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
