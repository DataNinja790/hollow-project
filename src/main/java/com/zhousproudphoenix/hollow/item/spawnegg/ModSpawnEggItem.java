package com.zhousproudphoenix.hollow.item.spawnegg;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import java.util.function.Supplier;

/**
 * 生成蛋通用类，用于实体懒加载
 */
public class ModSpawnEggItem extends ForgeSpawnEggItem {
    /**
     *
     * @param entityTypeIn      实体类型
     * @param primaryColorIn    蛋的底色
     * @param secondaryColorIn  蛋的点缀色
     * @param builder           基础属性配置
     */
    public ModSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> entityTypeIn,
                           int primaryColorIn,
                           int secondaryColorIn,
                           Item.Properties builder) {
        super(entityTypeIn, primaryColorIn, secondaryColorIn, builder);
    }
}
