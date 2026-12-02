package com.zhousproudphoenix.hollow.common.entity.misc.modifiedheavybolt;

import com.zhousproudphoenix.hollow.common.registration.ItemsRegistration;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ModifiedHeavyBoltEntity extends AbstractArrow implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ModifiedHeavyBoltEntity(EntityType<? extends ModifiedHeavyBoltEntity> type, Level level) {
        super(type, level);
    }

    public ModifiedHeavyBoltEntity(EntityType<? extends ModifiedHeavyBoltEntity> type, LivingEntity shooter, Level level) {
        super(type, shooter, level);
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide) return;
        if (result.getEntity() instanceof LivingEntity target) {

        }
    }

    @Override
    protected @NotNull ItemStack getPickupItem() {
        return new ItemStack(ItemsRegistration.MODIFIED_HEAVY_BOLT.get());
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
