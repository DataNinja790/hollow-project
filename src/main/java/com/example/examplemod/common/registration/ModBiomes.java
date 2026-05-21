package com.example.examplemod.common.registration;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.constant.BiomeNameConstant;
import com.example.examplemod.common.region.HollowRegion;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import terrablender.api.Regions;

/**
 * 群系注册
 */
public class ModBiomes {
    // 空洞群系注册
    public static final ResourceKey<Biome> HOLLOW_BIOME =
            ResourceKey.create(
                    Registries.BIOME,
                    new ResourceLocation(ExampleMod.MOD_ID, BiomeNameConstant.HOLLOW_BIOME)
            );

    public static void register() {
        Regions.register(new HollowRegion(new ResourceLocation(ExampleMod.MOD_ID, BiomeNameConstant.HOLLOW_BIOME), 0));
    }
}
