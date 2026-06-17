package com.example.examplemod.common.registration;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.constant.ItemConstant;
import com.example.examplemod.entity.monster.ethereal.dullahan.DullahanConfig;
import com.example.examplemod.entity.monster.ethereal.tyrfing.TyrfingConfig;
import com.example.examplemod.item.EtherPurifierItem;
import com.example.examplemod.item.spawnegg.ModSpawnEggItem;
import com.example.examplemod.item.spawnegg.SpawnEggHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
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

    // tyrfing的生成蛋
    public static final RegistryObject<ModSpawnEggItem> DULLAHAN_SPAWN_EGG = SpawnEggHelper.registerEgg(
            DullahanConfig.DULLAHAN_ID,
            ModEntities.DULLAHAN,
            DullahanConfig.EGG_PRIMARY,
            DullahanConfig.EGG_SECONDARY
    );

    // 电棍
    public static final RegistryObject<Item> SIMPLE_SWORD = ITEMS.register(ItemConstant.STUN_BATON,
            () -> new SwordItem(
                    Tiers.IRON,                 // 直接白嫖原版的铁制等级（决定了耐久是250，能修补等）
                    3,                          // 额外攻击力（铁剑基础攻击力是 3，加起来总伤害是 6）
                    -2.4f,                      // 攻速修正（固定填 -2.4f，这样最终攻速就是标准的 1.6）
                    new Item.Properties()       // 物品基础属性
            ));

    // 以太侵蚀进度条减少的物品
    public static final RegistryObject<Item> ETHER_PURIFIER = ITEMS.register("ether_purifier", () ->
            new EtherPurifierItem(new Item.Properties()
                    .stacksTo(16)       // 可以堆叠，方便玩家携带
                    .rarity(Rarity.UNCOMMON))        // 设定为“不常见”品质
    );

    /**
     * 把这个注册器挂载到模组总线上
     * @param eventBus 参数
     */
    public static void register(IEventBus eventBus) { ITEMS.register(eventBus); }
}
