package com.zhousproudphoenix.hollow.common.item;

import com.zhousproudphoenix.hollow.common.entity.misc.modifiedheavybolt.ModifiedHeavyBoltEntity;
import com.zhousproudphoenix.hollow.common.registration.EntitiesRegistration;
import com.zhousproudphoenix.hollow.common.registration.ItemsRegistration;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

public class ModifiedHeavyBoltItem extends ArrowItem {
    public ModifiedHeavyBoltItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public @NotNull AbstractArrow createArrow(@NotNull Level level,
                                              @NotNull ItemStack stack,
                                              @NotNull LivingEntity shooter) {
        return new ModifiedHeavyBoltEntity(EntitiesRegistration.MODIFIED_HEAVY_BOLT.get(), shooter, level);
    }
}
