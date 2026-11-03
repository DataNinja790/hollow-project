package com.zhousproudphoenix.hollow.common.event.mod;

import com.mojang.datafixers.util.Pair;
import com.zhousproudphoenix.hollow.Hollow;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID)
public class VillageInjectionHandler {
    // 需要注入的群系列表
    private static final String[] VILLAGE_BIOMES = {"plains", "snowy", "savanna", "desert", "taiga"};
    // 目标模板池的路径格式 (%s 会被替换为群系名)
    private static final String POOL_PATH_FORMAT = "village/%s/houses";
    // 你的自定义结构在 NBT 中的路径 (命名空间:结构名)
    private static final String STRUCTURE_ID = "hollow:coff_cafe";
    // 建筑生成的权重 (数值越大，生成概率越高，原版普通房屋通常为 2-4)
    private static final int GENERATION_WEIGHT = 20;
    // 原版命名空间
    private static final String MINECRAFT_NS = "minecraft";
    // 默认无处理器的名称 (防止长草、破损等)
    private static final String EMPTY_PROCESSOR = "empty";

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        Registry<StructureTemplatePool> templatePoolRegistry = event.getServer().registryAccess()
                .registry(Registries.TEMPLATE_POOL).orElseThrow();
        Registry<StructureProcessorList> processorListRegistry = event.getServer().registryAccess()
                .registry(Registries.PROCESSOR_LIST).orElseThrow();
        for (String biome : VILLAGE_BIOMES) {
            String poolPath = String.format(POOL_PATH_FORMAT, biome);
            addBuildingToPool(
                    templatePoolRegistry,
                    processorListRegistry,
                    new ResourceLocation(MINECRAFT_NS, poolPath),
                    STRUCTURE_ID,
                    GENERATION_WEIGHT
            );
        }
    }

    private static void addBuildingToPool(Registry<StructureTemplatePool> templatePoolRegistry,
                                          Registry<StructureProcessorList> processorListRegistry,
                                          ResourceLocation poolRL,
                                          String nbtPieceRL,
                                          int weight) {
        Holder<StructureProcessorList> emptyProcessorList = processorListRegistry.getHolderOrThrow(
                ResourceKey.create(Registries.PROCESSOR_LIST, new ResourceLocation(MINECRAFT_NS, EMPTY_PROCESSOR))
        );
        StructureTemplatePool pool = templatePoolRegistry.get(poolRL);
        if (pool == null) return;
        SinglePoolElement piece = SinglePoolElement.legacy(nbtPieceRL, emptyProcessorList)
                .apply(StructureTemplatePool.Projection.RIGID);
        for (int i = 0; i < weight; i++) {
            pool.templates.add(piece);
        }
        List<Pair<StructurePoolElement, Integer>> listOfPieceEntries = new ArrayList<>(pool.rawTemplates);
        listOfPieceEntries.add(new Pair<>(piece, weight));
        pool.rawTemplates = listOfPieceEntries;
    }
}