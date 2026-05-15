package com.example.examplemod.item.spawnegg;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.RegistryObject;
import javax.annotation.Nullable;
import java.util.function.Supplier;

public class ModSpawnEggItem extends ForgeSpawnEggItem {
    public ModSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> entityTypeIn,
                           int primaryColorIn,
                           int secondaryColorIn,
                           Item.Properties builder) {
        // 将实体类型 Supplier 传入父类构造器
        super(entityTypeIn, primaryColorIn, secondaryColorIn, builder);
    }
}
