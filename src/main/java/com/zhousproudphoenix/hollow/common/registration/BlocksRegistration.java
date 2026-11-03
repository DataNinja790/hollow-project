package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.block.hollowcraftingtable.HollowCraftingTableBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BlocksRegistration {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Hollow.MOD_ID);

    // 辉瓷矿
    public static final RegistryObject<Block> PORCEIUME_ORE_BLOCK = BLOCKS.register("porceiume_ore_block",
            () -> new DropExperienceBlock(
                    BlockBehaviour.Properties.of()
                            // 地图显示的颜色
                            .mapColor(MapColor.COLOR_PURPLE)
                            // 挖掘硬度 & 抗炸总值
                            .strength(2F, 6.0F)
                            // 声音类型
                            .sound(SoundType.STONE)
                            // 必须用正确工具挖掘
                            .requiresCorrectToolForDrops(),
                    // 【新增】掉落经验范围：随机 2 ~ 5 点经验
                    UniformInt.of(2, 5)
            ));

    // 辉岭石
    public static final RegistryObject<Block> LUMITE_ORE = BLOCKS.register("lumite_ore",
            () -> new DropExperienceBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .strength(2F, 6.0F)
                            .sound(SoundType.STONE)
                            .requiresCorrectToolForDrops(),
                    UniformInt.of(2, 5)
            ));
    //模组工作台
    public static final RegistryObject<HollowCraftingTableBlock> HOLLOW_CRAFTING_TABLE =
            BLOCKS.register("hollow_crafting_table",
                    () -> new HollowCraftingTableBlock(
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.WOOD)
                                    .instrument(NoteBlockInstrument.BASS)
                                    .strength(2.5f)
                                    .sound(SoundType.WOOD)
                    ));

    /**
     * 把这个注册器挂载到模组总线上
     * @param eventBus 参数
     */
    public static void register(IEventBus eventBus) { BLOCKS.register(eventBus); }
}
