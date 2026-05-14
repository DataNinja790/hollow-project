package com.example.examplemod.entity;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.constant.EntityNameConstant;
import com.example.examplemod.entity.tyrfing.TyrfingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    // 1. 创建一个 DeferredRegister，专门用来注册实体
    // 这里的 "coolmonster" 必须和你的 mods.toml 里的 modId 一致！
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ExampleMod.MOD_ID);
    // 注册实体
    public static final RegistryObject<EntityType<TyrfingEntity>> TYRFING =
            ENTITY_TYPES.register(EntityNameConstant.TRYFING, () ->
                    // 这里定义了实体的具体属性
                    EntityType.Builder
                            .of(TyrfingEntity::new, MobCategory.MONSTER)
                            // 设置大小：宽0.6，高1.8
                            .sized(0.6f, 1.8f)
                            // 这里的字符串也是 ID，通常和上面保持一致
                            .build(EntityNameConstant.TRYFING)
            );

    // 把这个注册器挂载到模组总线上
    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
