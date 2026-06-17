package com.example.examplemod.common.registration;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.effect.EtherCorruptionEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ExampleMod.MOD_ID);

    public static final RegistryObject<MobEffect> ETHER_CORRUPTION =
            EFFECTS.register("ether_corruption", EtherCorruptionEffect::new);

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
    }
}
