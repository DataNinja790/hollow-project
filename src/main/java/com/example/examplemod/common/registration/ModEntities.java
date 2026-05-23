package com.example.examplemod.common.registration;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.entity.ethereal.dullahan.DullahanConfig;
import com.example.examplemod.entity.ethereal.dullahan.DullahanEntity;
import com.example.examplemod.entity.ethereal.tyrfing.TyrfingConfig;
import com.example.examplemod.entity.ethereal.tyrfing.TyrfingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 注册实体的类
 */
public class ModEntities {
    // 用来注册实体
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ExampleMod.MOD_ID);

    // 注册tyrfing
    public static final RegistryObject<EntityType<TyrfingEntity>> TYRFING =
            ENTITY_TYPES.register(TyrfingConfig.ENTITY_ID,
                    () -> EntityType.Builder
                            .of(TyrfingEntity::new, MobCategory.MONSTER)
                            // 设置大小：宽0.6，高1.8
                            .sized(TyrfingConfig.WIDTH, TyrfingConfig.HEIGHT)
                            // 这里的字符串也是 ID，通常和上面保持一致
                            .build(TyrfingConfig.ENTITY_ID)
            );

    // 注册dullahan
    public static final RegistryObject<EntityType<DullahanEntity>> DULLAHAN =
            ENTITY_TYPES.register(DullahanConfig.DULLAHAN_ID,
                    () -> EntityType.Builder
                            .of(DullahanEntity::new, MobCategory.MONSTER)
                            // 设置大小：宽0.6，高1.8
                            .sized(DullahanConfig.WIDTH, DullahanConfig.HEIGHT)
                            // 这里的字符串也是 ID，通常和上面保持一致
                            .build(DullahanConfig.DULLAHAN_ID)
            );

    /**
     * 把这个注册器挂载到模组总线上
     * @param eventBus 参数
     */
    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
