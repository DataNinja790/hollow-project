package com.zhousproudphoenix.hollow.item.spawnegg;

import com.zhousproudphoenix.hollow.common.constant.ItemConstant;
import com.zhousproudphoenix.hollow.common.registration.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * 生成蛋的工具类，自动拼接固定后缀以及注册，在物品注册处可以直接调用这个方法就可以了
 */
public class SpawnEggHelper {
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
        // 核心逻辑：自动拼接 _spawn_egg 后缀
        String eggName = entityRegistryName + ItemConstant.SPAWN_EGG_SUFFIX;
        return ModItems.ITEMS.register(
                eggName,
                () -> new ModSpawnEggItem(entitySupplier, primaryColor, secondaryColor, new Item.Properties())
        );
    }
}
