package com.zhousproudphoenix.hollow.common.registration;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowfissureleading.HollowFissureLeadingEntity;
import com.zhousproudphoenix.hollow.common.entity.misc.middleman.MiddlemanEntity;
import com.zhousproudphoenix.hollow.common.entity.misc.modifiedheavybolt.ModifiedHeavyBoltEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.blastspider.BlastSpiderEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.dullahan.DullahanEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.tyrfing.TyrfingConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.ethereal.tyrfing.TyrfingEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.HollowThugAssaultConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.hollowthugassault.HollowThugAssaultEntity;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerConfig;
import com.zhousproudphoenix.hollow.common.entity.monster.humanoid.wantedenforcer.WantedEnforcerEntity;
import com.zhousproudphoenix.hollow.common.entity.projectile.hollowseeker.HollowSeekerConfig;
import com.zhousproudphoenix.hollow.common.entity.projectile.hollowseeker.HollowSeekerEntity;
import com.zhousproudphoenix.hollow.common.entity.misc.ethercrystal.EtherCrystalConfig;
import com.zhousproudphoenix.hollow.common.entity.misc.ethercrystal.EtherCrystalEntity;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowrift.HollowRiftConfig;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowrift.HollowRiftEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.zhousproudphoenix.hollow.common.entity.misc.hollowfissureleading.HollowFissureLeadingEntity.HOLLOW_FISSURE_LEADING_ID;

/**
 * 注册实体的类
 */
public class EntitiesRegistration {
    // 用来注册实体
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Hollow.MOD_ID);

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

    // 注册hollow_thug_assault
    public static final RegistryObject<EntityType<HollowThugAssaultEntity>> HOLLOW_THUG_ASSAULT =
            ENTITY_TYPES.register(HollowThugAssaultConfig.HOLLOW_THUG_ASSAULT_ID,
                    () -> EntityType.Builder
                            .of(HollowThugAssaultEntity::new, MobCategory.MONSTER)
                            // 设置大小：宽0.6，高1.8
                            .sized(HollowThugAssaultConfig.WIDTH, HollowThugAssaultConfig.HEIGHT)
                            // 这里的字符串也是 ID，通常和上面保持一致
                            .build(HollowThugAssaultConfig.HOLLOW_THUG_ASSAULT_ID)
            );

    // 注册杜拉罕攻击中的以太结晶
    public static final RegistryObject<EntityType<EtherCrystalEntity>> ETHER_CRYSTAL =
            ENTITY_TYPES.register(EtherCrystalConfig.ETHER_CRYSTAL_ID,
                    () -> EntityType.Builder
                            .<EtherCrystalEntity>of(EtherCrystalEntity::new, MobCategory.MISC)
                            .sized(EtherCrystalConfig.WIDTH, EtherCrystalConfig.HEIGHT)
                            // 这里的字符串也是 ID，通常和上面保持一致
                            .build(EtherCrystalConfig.ETHER_CRYSTAL_ID)
            );

    // 注册爆炸蜘蛛
    public static final RegistryObject<EntityType<BlastSpiderEntity>> BLAST_SPIDER =
            ENTITY_TYPES.register(BlastSpiderConfig.BLAST_SPIDER_ID,
                    () -> EntityType.Builder
                            .of(BlastSpiderEntity::new, MobCategory.MONSTER)
                            .sized(BlastSpiderConfig.WIDTH, BlastSpiderConfig.HEIGHT)
                            // 这里的字符串也是 ID，通常和上面保持一致
                            .build(BlastSpiderConfig.BLAST_SPIDER_ID)
            );

    // 注册空洞裂隙（纯外观 + 两态，/summon hollow:hollow_rift 可调出）
    public static final RegistryObject<EntityType<HollowRiftEntity>> HOLLOW_RIFT =
            ENTITY_TYPES.register(HollowRiftConfig.HOLLOW_RIFT_ID,
                    () -> EntityType.Builder
                            .<HollowRiftEntity>of(HollowRiftEntity::new, MobCategory.MISC)
                            .sized(HollowRiftConfig.WIDTH, HollowRiftConfig.HEIGHT)
                            .clientTrackingRange(16)     // 多少格内客户端可见
                            .updateInterval(10)          // 状态同步间隔（tick）
                            // 这里的字符串也是 ID，通常和上面保持一致
                            .build(HollowRiftConfig.HOLLOW_RIFT_ID)
            );

    // 注册通缉打手
    public static final RegistryObject<EntityType<WantedEnforcerEntity>> WANTED_ENFORCER =
            ENTITY_TYPES.register(WantedEnforcerConfig.WANTED_ENFORCE_ID,
                    () -> EntityType.Builder
                            .of(WantedEnforcerEntity::new, MobCategory.MONSTER)
                            .sized(WantedEnforcerConfig.WIDTH, WantedEnforcerConfig.HEIGHT)
                            .build(WantedEnforcerConfig.WANTED_ENFORCE_ID)
            );

    // 注册搜索指定空洞的实体
    public static final RegistryObject<EntityType<HollowSeekerEntity>> HOLLOW_SEEKER =
            ENTITY_TYPES.register(HollowSeekerConfig.HOLLOW_SEEKER_ID,
                    () -> EntityType.Builder
                            .<HollowSeekerEntity>of(HollowSeekerEntity::new, MobCategory.MISC)
                            .sized(HollowSeekerConfig.WIDTH, HollowSeekerConfig.HEIGHT)
                            .clientTrackingRange(10)    // 设置客户端追踪范围（多少格内可见）
                            .updateInterval(1)              // 设置更新频率（单位为 tick，1 表示每一帧都同步）
                            // 这里的字符串也是 ID，通常和上面保持一致
                            .build(HollowSeekerConfig.HOLLOW_SEEKER_ID)
            );

    // 注册中间人
    public static final RegistryObject<EntityType<MiddlemanEntity>> MIDDLEMAN =
            ENTITY_TYPES.register(MiddlemanEntity.MIDDLEMAN_ID, () -> EntityType.Builder
                    .of(MiddlemanEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build(MiddlemanEntity.MIDDLEMAN_ID)
            );

    // 注册空洞裂隙
    public static final RegistryObject<EntityType<HollowFissureLeadingEntity>> HOLLOW_FISSURE_LEADING =
            ENTITY_TYPES.register(HOLLOW_FISSURE_LEADING_ID,
                    () -> EntityType.Builder
                    .of(HollowFissureLeadingEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .noSummon()
                    .build(HOLLOW_FISSURE_LEADING_ID)
            );

    // 注册改装重矢实体
    public static final RegistryObject<EntityType<ModifiedHeavyBoltEntity>> MODIFIED_HEAVY_BOLT =
            ENTITY_TYPES.register("modified_heavy_bolt",
                    () -> EntityType.Builder.<ModifiedHeavyBoltEntity>of(ModifiedHeavyBoltEntity::new, MobCategory.MISC)
                            .sized(0.5f, 0.5f)
                            .clientTrackingRange(4)
                            .updateInterval(20)
                            .build("modified_heavy_bolt"));

    /**
     * 把这个注册器挂载到模组总线上
     * @param eventBus 参数
     */
    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
