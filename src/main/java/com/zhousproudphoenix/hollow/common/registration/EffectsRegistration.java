package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.effect.EtherCorruptionEffect;
import com.zhousproudphoenix.hollow.common.effect.EtherWardEffect;
import com.zhousproudphoenix.hollow.common.effect.MaxHealthReductionEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class EffectsRegistration {
    public static final String ETHER_CORRUPTION_NAME = "ether_corruption";
    public static final String ETHER_WARD_NAME = "ether_ward";
    public static final String MAX_HEALTH_REDUCTION_NAME = "max_health_reduction";

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Hollow.MOD_ID);

    public static final RegistryObject<MobEffect> ETHER_CORRUPTION =
            EFFECTS.register(ETHER_CORRUPTION_NAME, EtherCorruptionEffect::new);

    public static final RegistryObject<MobEffect> ETHER_WARD =
            EFFECTS.register(ETHER_WARD_NAME, EtherWardEffect::new);

    public static final RegistryObject<MobEffect> MAX_HEALTH_REDUCTION =
            EFFECTS.register(MAX_HEALTH_REDUCTION_NAME, MaxHealthReductionEffect::new);

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }
}
