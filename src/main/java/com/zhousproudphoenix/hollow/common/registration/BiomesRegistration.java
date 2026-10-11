package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

/**
 * 群系注册
 */
public class BiomesRegistration {
    // 空洞群系注册
    public static final ResourceKey<Biome> HOLLOW_BIOME = ResourceKey.create(
            Registries.BIOME,
            new ResourceLocation(Hollow.MOD_ID, "hollow_biome")
    );
}
