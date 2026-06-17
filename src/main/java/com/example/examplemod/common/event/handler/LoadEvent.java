package com.example.examplemod.common.event.handler;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.data.HollowAttributeData;
import com.example.examplemod.common.data.savedata.HollowManagerSaveData;
import com.example.examplemod.common.service.BiomeService;
import com.example.examplemod.common.service.impl.BiomeServiceImpl;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class LoadEvent {
    private static final BiomeService biomeService = new BiomeServiceImpl();

    /**
     * 世界加载后立马执行的初始化
     * @param event 当前世界
     */
    @SubscribeEvent
    public static void onWorldLoad(LevelEvent.Load event) {
        System.out.println("初始化世界");
        // 确保是服务器端，如果是客户端直接返回
        if (event.getLevel().isClientSide()) return;
        // 获取当前世界
        ServerLevel serverLevel = (ServerLevel) event.getLevel();
        // 判断当前世界是不是主世界，如果不是直接返回
        if (serverLevel.dimension() != Level.OVERWORLD) return;
        // 获取磁盘中的空洞数据
        HollowManagerSaveData hollowManagerSaveData = HollowManagerSaveData.get((ServerLevel) event.getLevel());
        List<HollowAttributeData> hollowAttributeDataList =
                hollowManagerSaveData.getHollowManagerData().getHollowAttributeDataList();
        // 如果当前世界没有空洞数据，则生成第一个空洞（0号空洞）
        if (hollowAttributeDataList.isEmpty()) {
            biomeService.generateRandomHollow(
                    serverLevel,
                    "零号空洞",
                    500
            );
        }
    }
}
