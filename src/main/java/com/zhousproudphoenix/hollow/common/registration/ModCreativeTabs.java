package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    // 创建注册器
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Hollow.MOD_ID);

    // 注册你的标签页
    public static final RegistryObject<CreativeModeTab> ETHER_TAB = CREATIVE_MODE_TABS.register("ether_tab", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("item_group.ether_tab"))
                    .icon(() -> new ItemStack(ModItems.HOLLOW_CRAFTING_TABLE.get())) // 你的图标物品
                    .displayItems((params, output) -> {
                        // 在这里以“通用”方式添加你的物品
                        // 减少以太侵蚀的物品
                        output.accept(ModItems.ETHER_PURIFIER.get());
                        // 寻找0号空洞的物品
                        output.accept(ModItems.HOLLOW_SEEKER.get());
                        // 缓和以太结晶
                        output.accept(ModItems.MILD_ETHER_CRYSTAL.get());
                        // 电棍
                        output.accept(ModItems.SIMPLE_SWORD.get());
                        // 辉瓷矿
                        output.accept(ModItems.PORCEIUME_ORE_BLOCK_ITEM.get());
                        // 辉岭石
                        output.accept(ModItems.LUMITE_ORE_ITEM.get());
                        // 辉瓷锭
                        output.accept(ModItems.PORCEIUME_ORE_INGOT.get());
                        // 辉瓷粗矿
                        output.accept(ModItems.PORCEIUME_RAW_ORE.get());
                        // 提尔锋的生成蛋
                        output.accept(ModItems.TYRFING_SPAWN_EGG.get());
                        // 杜拉罕的生成蛋
                        output.accept(ModItems.DULLAHAN_SPAWN_EGG.get());
                        // 爆炸蜘蛛的生成蛋
                        output.accept(ModItems.BLAST_SPIDER_SPAWN_EGG.get());
                        // 暴徒的生成蛋
                        output.accept(ModItems.HOLLOW_THUG_ASSAULT_SPAWN_EGG.get());
                        // 御以太头盔
                        output.accept(ModItems.ETHER_HELMET.get());
                        // 御以太胸甲
                        output.accept(ModItems.ETHER_CHESTPLATE.get());
                        // 御以太腿甲
                        output.accept(ModItems.ETHER_LEGGINGS.get());
                        // 御以太靴
                        output.accept(ModItems.ETHER_BOOTS.get());
                        //基础药粉
                        output.accept(ModItems.BASIC_DRUG_POWDER.get());
                        //祛蚀小宝
                        output.accept(ModItems.CORRUPTION_REMOVER_JR.get());
                        //辉岭石晶
                        output.accept(ModItems.LUMITE_CRYSTAL.get());
                        //弱酸液滴
                        output.accept(ModItems.WEAK_ACID_SOLUTION.get());
                        //阻蚀药剂
                        output.accept(ModItems.CORRUPTION_INHLBLITING_MEDICINE.get());
                        //抗蚀药剂
                        output.accept(ModItems.CORRUPTION_RESIASTANCE_MEDICINE.get());
                        //祛蚀药剂
                        output.accept(ModItems.CORRUPTION_PURGE_MEDICINE.get());
                        //净蚀药剂
                        output.accept(ModItems.CORRUPTION_CLEANSE_MEDICINE.get());
                        //模组工作台
                        output.accept(ModItems.HOLLOW_CRAFTING_TABLE.get());
                    })
                    .build());

    // 通用注册方法，在主类调用
    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
