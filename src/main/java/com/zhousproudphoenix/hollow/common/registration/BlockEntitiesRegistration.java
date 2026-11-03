package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.block.hollowcraftingtable.HollowCraftingTableBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BlockEntitiesRegistration {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Hollow.MOD_ID);

    public static final RegistryObject<BlockEntityType<HollowCraftingTableBlockEntity>>
            HOLLOW_CRAFTING_TABLE = BLOCK_ENTITIES.register("hollow_crafting_table",
            () -> BlockEntityType.Builder
                    .of(HollowCraftingTableBlockEntity::new, BlocksRegistration.HOLLOW_CRAFTING_TABLE.get())
                    .build(null));
}