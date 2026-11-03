package com.zhousproudphoenix.hollow.common.event.mod;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.registration.EntitiesRegistration;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEventsHandler {
    @SubscribeEvent
    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        // 设置trying的生成规则
        event.register(
                EntitiesRegistration.TYRFING.get(),
                // 生成地点设置我陆地
                SpawnPlacements.Type.ON_GROUND,
                // 生成在最高固体方块表面
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                // 生成规则，最基础的，直接生成
                Mob::checkMobSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );

        // 设置dullahan的生成规则
        event.register(
                EntitiesRegistration.DULLAHAN.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );

        // 设置blast_spider的生成规则
        event.register(
                EntitiesRegistration.BLAST_SPIDER.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );

        // 设置hollow_thug_assault的生成规则
        event.register(
                EntitiesRegistration.HOLLOW_THUG_ASSAULT.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );

        // 设置wanted_enforcer的生成规则
        event.register(
                EntitiesRegistration.WANTED_ENFORCER.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
    }
}
