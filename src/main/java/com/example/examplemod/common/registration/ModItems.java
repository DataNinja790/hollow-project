package com.example.examplemod.common.registration;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.entity.tyrfing.TyrfingConfig;
import com.example.examplemod.item.HollowTestWandItem;
import com.example.examplemod.item.spawnegg.ModSpawnEggItem;
import com.example.examplemod.item.spawnegg.SpawnEggHelper;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 注册物品的类
 */
public class ModItems {
    // 假设你已经创建好了物品注册器
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ExampleMod.MOD_ID);

    // tyrfing的生成蛋
    public static final RegistryObject<ModSpawnEggItem> TYRFING_SPAWN_EGG = SpawnEggHelper.registerEgg(
            TyrfingConfig.ENTITY_ID,
            ModEntities.TYRFING,
            TyrfingConfig.EGG_PRIMARY,
            TyrfingConfig.EGG_SECONDARY
    );

    public static final RegistryObject<Item> UPLOAD_BIOME =
            ITEMS.register(
                    "upload_biomes",
                    () -> new HollowTestWandItem(new Item.Properties().stacksTo(1))
            );

    /**
     * 把这个注册器挂载到模组总线上
     * @param eventBus 参数
     */
    public static void register(IEventBus eventBus) { ITEMS.register(eventBus); }
}
