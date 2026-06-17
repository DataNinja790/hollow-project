package com.example.examplemod.common.registration;

import com.example.examplemod.ExampleMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    // 1. 创建注册器
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExampleMod.MOD_ID);

    // 2. 注册你的标签页
    public static final RegistryObject<CreativeModeTab> ETHER_TAB = CREATIVE_MODE_TABS.register("ether_tab", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("item_group.ether_tab"))
                    .icon(() -> new ItemStack(ModItems.ETHER_PURIFIER.get())) // 你的图标物品
                    .displayItems((params, output) -> {
                        // 在这里以“通用”方式添加你的物品
                        // 减少以太侵蚀的物品
                        output.accept(ModItems.ETHER_PURIFIER.get());
                        // 电棍
                        output.accept(ModItems.SIMPLE_SWORD.get());
                        // 提尔锋的生成蛋
                        output.accept(ModItems.TYRFING_SPAWN_EGG.get());
                        // 杜拉罕的生成蛋
                        output.accept(ModItems.DULLAHAN_SPAWN_EGG.get());
                    })
                    .build());

    // 3. 通用注册方法，在主类调用
    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
