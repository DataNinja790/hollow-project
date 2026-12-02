package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.tyrfing.TyrfingConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.HollowThugAssaultConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerConfig;
import com.zhousproudphoenix.hollow.common.item.*;
import com.zhousproudphoenix.hollow.common.item.armoritem.etherward.EtherWardArmorItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * 注册物品的类
 */
public class ItemsRegistration {
    // 生成蛋的固定后缀
    public static final String SPAWN_EGG_SUFFIX = "_spawn_egg";
    // 假设你已经创建好了物品注册器
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Hollow.MOD_ID);

    // tyrfing的生成蛋
    public static final RegistryObject<ModSpawnEggItem> TYRFING_SPAWN_EGG = registerEgg(
            TyrfingConfig.ENTITY_ID,
            EntitiesRegistration.TYRFING,
            TyrfingConfig.EGG_PRIMARY,
            TyrfingConfig.EGG_SECONDARY
    );

    // dullahan的生成蛋
    public static final RegistryObject<ModSpawnEggItem> DULLAHAN_SPAWN_EGG = registerEgg(
            DullahanConfig.DULLAHAN_ID,
            EntitiesRegistration.DULLAHAN,
            DullahanConfig.EGG_PRIMARY,
            DullahanConfig.EGG_SECONDARY
    );

    // blastspider的生成蛋
    public static final RegistryObject<ModSpawnEggItem> BLAST_SPIDER_SPAWN_EGG = registerEgg(
            BlastSpiderConfig.BLAST_SPIDER_ID,
            EntitiesRegistration.BLAST_SPIDER,
            BlastSpiderConfig.EGG_PRIMARY,
            BlastSpiderConfig.EGG_SECONDARY
    );

    // hollowthugassault的生成蛋
    public static final RegistryObject<ModSpawnEggItem> HOLLOW_THUG_ASSAULT_SPAWN_EGG = registerEgg(
            HollowThugAssaultConfig.HOLLOW_THUG_ASSAULT_ID,
            EntitiesRegistration.HOLLOW_THUG_ASSAULT,
            HollowThugAssaultConfig.EGG_PRIMARY,
            HollowThugAssaultConfig.EGG_SECONDARY
    );

    // wantedenforce的生成蛋
    public static final RegistryObject<ModSpawnEggItem> WANTED_ENFORCER_SPAWN_EGG = registerEgg(
            WantedEnforcerConfig.WANTED_ENFORCE_ID,
            EntitiesRegistration.WANTED_ENFORCER,
            WantedEnforcerConfig.EGG_PRIMARY,
            WantedEnforcerConfig.EGG_SECONDARY
    );

    // 电棍
    public static final RegistryObject<Item> STUN_BATON = ITEMS.register("stun_baton",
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
    public static final RegistryObject<Item> PORCEIUME_ORE_BLOCK_ITEM = ItemsRegistration.ITEMS.register("porceiume_ore_block",
            () -> new BlockItem(BlocksRegistration.PORCEIUME_ORE_BLOCK.get(), new Item.Properties()));

    // 辉岭石
    public static final RegistryObject<Item> LUMITE_ORE_ITEM = ItemsRegistration.ITEMS.register("lumite_ore",
            () -> new BlockItem(BlocksRegistration.LUMITE_ORE.get(), new Item.Properties()));

    // 注册辉瓷锭
    public static final RegistryObject<Item> PORCEIUME_ORE_INGOT = ITEMS.register("porceiume_ore_ingot",
            () -> new Item(new Item.Properties()));

    // 注册辉瓷粗矿
    public static final RegistryObject<Item> PORCEIUME_RAW_ORE = ITEMS.register("porceiume_raw_ore",
            () -> new Item(new Item.Properties()));

    // 御以太头盔
    public static final RegistryObject<Item> ETHER_HELMET = ITEMS.register("ether_ward_helmet",
            () -> new EtherWardArmorItem(ArmorItem.Type.HELMET, new Item.Properties()));

    // 御以太胸甲
    public static final RegistryObject<Item> ETHER_CHESTPLATE = ITEMS.register("ether_ward_chestplate",
            () -> new EtherWardArmorItem(ArmorItem.Type.CHESTPLATE, new Item.Properties()));

    // 御以太腿甲
    public static final RegistryObject<Item> ETHER_LEGGINGS = ITEMS.register("ether_ward_leggings",
            () -> new EtherWardArmorItem(ArmorItem.Type.LEGGINGS, new Item.Properties()));

    // 御以太靴
    public static final RegistryObject<Item> ETHER_BOOTS = ITEMS.register("ether_ward_boots",
            () -> new EtherWardArmorItem(ArmorItem.Type.BOOTS, new Item.Properties()));

    //基础药粉末
    public  static final RegistryObject<Item> BASIC_DRUG_POWDER = ITEMS.register("basic_drug_powder",
            () -> new Item(new Item.Properties()));

    //祛蚀小宝
    public  static final RegistryObject<Item> CORRUPTION_REMOVER_JR = ITEMS.register("corruption_remover_jr",
            () -> new Item(new Item.Properties()));

    //辉岭石晶
    public static final RegistryObject<Item> LUMITE_CRYSTAL = ITEMS.register("lumite_crystal",
            () -> new Item(new Item.Properties()));

    //弱酸液滴
    public static final RegistryObject<Item> WEAK_ACID_SOLUTION = ITEMS.register("weak_acid_solution",
            () -> new Item(new Item.Properties()));

    //阻蚀药剂
    public  static final RegistryObject<CorruptionInhlblitingMedicineItem> CORRUPTION_INHLBLITING_MEDICINE =
            ITEMS.register("corruption_inhlbliting_medicine",() -> new CorruptionInhlblitingMedicineItem(
                    new Item.Properties()
                            .stacksTo(16)       // 可以堆叠，方便玩家携带
                            .rarity(Rarity.COMMON))        // 设定为“白色”品质
            );

    //抗蚀药剂
    public  static final RegistryObject<CorruptionResistanceMedicineItem> CORRUPTION_RESIASTANCE_MEDICINE =
            ITEMS.register("corruption_resistance_medicine",() -> new CorruptionResistanceMedicineItem(
                    new Item.Properties()
                            .stacksTo(16)       // 可以堆叠，方便玩家携带
                            .rarity(Rarity.RARE))        // 设定为“青色”品质
            );

    //净蚀药剂
    public  static final RegistryObject<CorruptionCleanseMedichineItem> CORRUPTION_CLEANSE_MEDICINE =
            ITEMS.register("corruption_cleanse_medicine",() -> new CorruptionCleanseMedichineItem(
                    new Item.Properties()
                            .stacksTo(16)       // 可以堆叠，方便玩家携带
                            .rarity(Rarity.UNCOMMON))       // 设定为“黄色”品质
            );

    //祛蚀药剂
    public  static final RegistryObject<CorruptionPurgeMedicineItem> CORRUPTION_PURGE_MEDICINE =
            ITEMS.register("corruption_purge_medicine",() -> new CorruptionPurgeMedicineItem(
                    new Item.Properties()
                            .stacksTo(16)       // 可以堆叠，方便玩家携带
                            .rarity(Rarity.EPIC))        // 设定为“紫色”品质
            );

    // 方块物品：必须显式 new BlockItem
    public static final RegistryObject<Item> HOLLOW_CRAFTING_TABLE =
            ITEMS.register("hollow_crafting_table",
                    () -> new BlockItem(BlocksRegistration.HOLLOW_CRAFTING_TABLE.get(),
                            new Item.Properties()));

    // 注册“丁尼”货币
    public static final RegistryObject<Item> DENNY = ITEMS.register("denny",
            () -> new Item(new Item.Properties().stacksTo(Integer.MAX_VALUE)));

    // 注册"指向空洞裂隙出口的指南针"
    public static final RegistryObject<Item> HOLLOW_FISSURE_COMPASS = ITEMS.register("hollow_fissure_compass",
            () -> new Item(new Item.Properties().stacksTo(1)));

    // 注册“改装重弩"
    public static final RegistryObject<Item> MODIFIED_HEAVY_CROSSBOW = ITEMS.register("modified_heavy_crossbow",
            () -> new ModifiedHeavyCrossbowItem(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.COMMON)));

    // 注册“改装重矢”
    public  static final RegistryObject<ModifiedHeavyBoltItem> MODIFIED_HEAVY_BOLT =
            ITEMS.register("modified_heavy_bolt",
                    () -> new ModifiedHeavyBoltItem(new Item.Properties()
                                    .stacksTo(64)
                                    .rarity(Rarity.RARE)));

    /**
     * 自动化注册生成蛋
     * @param entityRegistryName    实体的原始ID (例如 "tyrfing")
     * @param entitySupplier        实体的 RegistryObject
     * @param primaryColor          底色
     * @param secondaryColor        斑点色
     */
    public static RegistryObject<ModSpawnEggItem> registerEgg(
            String entityRegistryName,
            Supplier<? extends EntityType<? extends Mob>> entitySupplier,
            int primaryColor,
            int secondaryColor) {
        // 自动拼接 _spawn_egg 后缀
        String eggName = entityRegistryName + SPAWN_EGG_SUFFIX;
        return ItemsRegistration.ITEMS.register(
                eggName,
                () -> new ModSpawnEggItem(entitySupplier, primaryColor, secondaryColor, new Item.Properties())
        );
    }

    /**
     * 把这个注册器挂载到模组总线上
     * @param eventBus 参数
     */
    public static void register(IEventBus eventBus) { ITEMS.register(eventBus); }
}
