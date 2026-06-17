package com.example.examplemod.entity.trap.ethercrystal;

import com.example.examplemod.entity.monster.ethereal.BaseEtherealEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

public class EtherCrystalTrap extends Entity implements GeoEntity {
    // 当前动画缓存
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // 客户端当前以太结晶的序号
    public static final EntityDataAccessor<Byte> CLIENT_ORDER_NUMBER =
            SynchedEntityData.defineId(EtherCrystalTrap.class, EntityDataSerializers.BYTE);

    // 服务端当前以太结晶的序号
    private final byte serverOrderNumber;

    // 存活倒计时
    private int remainingLifeTick = 40;

    public EtherCrystalTrap(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        serverOrderNumber = 0;
    }

    public EtherCrystalTrap(EntityType<?> pEntityType, Level pLevel, byte serverOrderNumber) {
        super(pEntityType, pLevel);
        this.serverOrderNumber = serverOrderNumber;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(CLIENT_ORDER_NUMBER, serverOrderNumber);
    }

    @Override
    public void tick() {
        if (this.level().isClientSide) {
            clientTick();
        }
        else {
            serverTick();
        }
    }

    private void clientTick() {
        super.tick();
    }

    private void serverTick() {
        System.out.println("EtherCrystalTrap::serverTick：" + serverOrderNumber);
        if (serverOrderNumber != entityData.get(CLIENT_ORDER_NUMBER)) {
            entityData.set(CLIENT_ORDER_NUMBER, serverOrderNumber);
        }
        // 到时间了，直接消失
        if (remainingLifeTick == 0) {
            discard();
        }
        AABB searchArea = this.getBoundingBox().inflate(1.0D);
        List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, searchArea);
        for (LivingEntity target : targets) {
            if (target != null && target.distanceToSqr(this) < 1 && target.isAlive() && !(target instanceof BaseEtherealEntity)) {
                target.hurt(this.damageSources().magic(), 5.0F);
            }
        }
        remainingLifeTick--;
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag pCompound) {

    }

    @Override
    public boolean save(@NotNull CompoundTag pTag) {
        return true;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(new AnimationController<>(this,
                "controller",
                0,
                state -> PlayState.CONTINUE));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
