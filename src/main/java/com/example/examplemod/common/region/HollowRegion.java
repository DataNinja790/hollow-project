package com.example.examplemod.common.region;

import com.example.examplemod.common.registration.ModBiomes;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public class HollowRegion extends Region {
    // weight 是权重（1-10），决定了空洞出现的频繁程度。这里设为 4，表示中等偏高频出现
    public HollowRegion(ResourceLocation name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }
    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        this.addModifiedVanillaOverworldBiomes(mapper, builder -> {
            // 【核心渲染逻辑】
            // 告诉系统：在主世界自然生成时，把原版的 PLAINS（平原）和 DARK_FOREST（黑森林）的一部分概率替换为你的空洞
            // 因为平原和黑森林本身在原版里就是一整块、很大、很连贯的，这样你的空洞刷出来也是一大团，非常有视觉震撼力！
            builder.replaceBiome(Biomes.PLAINS, ModBiomes.HOLLOW_BIOME);
            builder.replaceBiome(Biomes.DARK_FOREST, ModBiomes.HOLLOW_BIOME);
        });
    }
}
