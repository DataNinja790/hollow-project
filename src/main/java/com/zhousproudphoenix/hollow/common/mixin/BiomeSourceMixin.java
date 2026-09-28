package com.zhousproudphoenix.hollow.common.mixin;

import com.zhousproudphoenix.hollow.common.registration.ModBiomes;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Mixin(BiomeSource.class)
public class BiomeSourceMixin {

    @Unique
    private Holder<Biome> hollow$cachedBiome = null;

    @Unique
    private Set<Holder<Biome>> hollow$cachedPossibleBiomes = null;

    @Unique
    private long hollow$lastCacheTime = 0;

    // 防止日志在控制台疯狂刷屏的锁
    @Unique
    private boolean hollow$hasLoggedInjection = false;

    @Inject(method = "possibleBiomes", at = @At("RETURN"), cancellable = true)
    private void onPossibleBiomes(CallbackInfoReturnable<Set<Holder<Biome>>> cir) {
        // 关键安全检查：只针对主世界群系源生效
        if (!((Object) this instanceof MultiNoiseBiomeSource)) {
            return;
        }

        hollow$updateBiomeCache();

        Set<Holder<Biome>> original = cir.getReturnValue();

        if (hollow$cachedBiome != null && !original.contains(hollow$cachedBiome)) {
            if (hollow$cachedPossibleBiomes == null) {
                hollow$cachedPossibleBiomes = new HashSet<>(original);
                hollow$cachedPossibleBiomes.add(hollow$cachedBiome);
            }
            cir.setReturnValue(hollow$cachedPossibleBiomes);

            // 控制台提示注入成功，只打印一次
            if (!hollow$hasLoggedInjection) {
                hollow$hasLoggedInjection = true;
            }
        }
    }

    @Unique
    private void hollow$updateBiomeCache() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - hollow$lastCacheTime < 5000 && hollow$cachedBiome != null) {
            return;
        }
        hollow$lastCacheTime = currentTime;

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;

        if (hollow$cachedBiome == null) {
            Registry<Biome> biomeRegistry = server.registryAccess().registryOrThrow(Registries.BIOME);
            Optional<Holder.Reference<Biome>> hollowHolderOpt = biomeRegistry.getHolder(ModBiomes.HOLLOW_BIOME);

            if (hollowHolderOpt.isPresent()) {
                hollow$cachedBiome = hollowHolderOpt.get();
            }
        }
    }
}