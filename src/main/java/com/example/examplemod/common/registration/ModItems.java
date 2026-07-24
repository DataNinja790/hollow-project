package com.example.examplemod.common.registration;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.constant.ItemConstant;
import com.example.examplemod.entity.monster.ethereal.blastspider.BlastSpiderConfig;
import com.example.examplemod.entity.monster.ethereal.dullahan.DullahanConfig;
import com.example.examplemod.entity.monster.ethereal.tyrfing.TyrfingConfig;
import com.example.examplemod.entity.monster.humanoid.hollow_thug_assault.HollowThugAssaultConfig;
import com.example.examplemod.item.*;
import com.example.examplemod.item.spawnegg.ModSpawnEggItem;
import com.example.examplemod.item.spawnegg.SpawnEggHelper;
import net.minecraft.world.item.*;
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

    // dullahan的生成蛋
    public static final RegistryObject<ModSpawnEggItem> DULLAHAN_SPAWN_EGG = SpawnEggHelper.registerEgg(
            DullahanConfig.DULLAHAN_ID,
            ModEntities.DULLAHAN,
            DullahanConfig.EGG_PRIMARY,
            DullahanConfig.EGG_SECONDARY
    );

    // blastspider的生成蛋
    public static final RegistryObject<ModSpawnEggItem> BLAST_SPIDER_SPAWN_EGG = SpawnEggHelper.registerEgg(
            BlastSpiderConfig.BLAST_SPIDER_ID,
            ModEntities.BLAST_SPIDER,
            BlastSpiderConfig.EGG_PRIMARY,
            BlastSpiderConfig.EGG_SECONDARY
    );

    // hollowthugassault的生成蛋
    public static final RegistryObject<ModSpawnEggItem> HOLLOW_THUG_ASSAULT_SPAWN_EGG = SpawnEggHelper.registerEgg(
            HollowThugAssaultConfig.HOLLOW_THUG_ASSAULT_ID,
            ModEntities.HOLLOW_THUG_ASSAULT,
            HollowThugAssaultConfig.EGG_PRIMARY,
            HollowThugAssaultConfig.EGG_SECONDARY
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

    // 搜索0号空洞的
    public static final RegistryObject<Item> HOLLOW_SEEKER = ITEMS.register("hollow_seeker", () ->
            new HollowSeekerItem(new Item.Properties()
                    .stacksTo(16)       // 可以堆叠，方便玩家携带
                    .rarity(Rarity.UNCOMMON))        // 设定为“不常见”品质
    );

    // 缓和以太结晶
    public static final RegistryObject<Item> MILD_ETHER_CRYSTAL = ITEMS.register("mild_ether_crystal", () ->
            new MildEtherCrystalItem(new Item.Properties().stacksTo(64))       // 可以堆叠，方便玩家携带
    );

    // 辉瓷矿
    public static final RegistryObject<Item> PORCEIUME_ORE_BLOCK_ITEM = ModItems.ITEMS.register("porceiume_ore_block",
            () -> new BlockItem(ModBlocks.PORCEIUME_ORE_BLOCK.get(), new Item.Properties()));

    // 辉岭石
    public static final RegistryObject<Item> LUMITE_ORE_ITEM = ModItems.ITEMS.register("lumite_ore",
            () -> new BlockItem(ModBlocks.LUMITE_ORE.get(), new Item.Properties()));

    // 注册辉瓷锭
    public static final RegistryObject<Item> PORCEIUME_ORE_INGOT = ITEMS.register("porceiume_ore_ingot",
            () -> new Item(new Item.Properties()));

    // 注册辉瓷粗矿
    public static final RegistryObject<Item> PORCEIUME_RAW_ORE = ITEMS.register("porceiume_raw_ore",
            () -> new Item(new Item.Properties()));

    // 御以太头盔
    public static final RegistryObject<Item> ETHER_HELMET = ITEMS.register("ether_ward_helmet",
            () -> new EtherWardArmorItem(EtherWardArmor.ETHER_WARD, ArmorItem.Type.HELMET, new Item.Properties()));

    // 御以太胸甲
    public static final RegistryObject<Item> ETHER_CHESTPLATE = ITEMS.register("ether_ward_chestplate",
            () -> new EtherWardArmorItem(EtherWardArmor.ETHER_WARD, ArmorItem.Type.CHESTPLATE, new Item.Properties()));

    // 御以太腿甲
    public static final RegistryObject<Item> ETHER_LEGGINGS = ITEMS.register("ether_ward_leggings",
            () -> new EtherWardArmorItem(EtherWardArmor.ETHER_WARD, ArmorItem.Type.LEGGINGS, new Item.Properties()));

    // 御以太靴
    public static final RegistryObject<Item> ETHER_BOOTS = ITEMS.register("ether_ward_boots",
            () -> new EtherWardArmorItem(EtherWardArmor.ETHER_WARD, ArmorItem.Type.BOOTS, new Item.Properties()));

    /**
     * 把这个注册器挂载到模组总线上
     * @param eventBus 参数
     */
    public static void register(IEventBus eventBus) { ITEMS.register(eventBus); }
}
