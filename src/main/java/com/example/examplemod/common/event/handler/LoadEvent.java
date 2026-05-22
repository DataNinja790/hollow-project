package com.example.examplemod.common.event.handler;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.data.dto.HollowAttributeDTO;
import com.example.examplemod.common.data.savedata.HollowAttributeSaveData;
import com.example.examplemod.common.data.syncpacket.HollowAttributeSyncPacket;
import com.example.examplemod.common.service.BiomeService;
import com.example.examplemod.common.service.impl.BiomeServiceImpl;
import com.example.examplemod.common.utils.BiomeUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class LoadEvent {
    private static BiomeService biomeService = new BiomeServiceImpl();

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
        HollowAttributeSaveData hollowAttributeSaveData = HollowAttributeSaveData.get((ServerLevel) event.getLevel());
        List<HollowAttributeDTO> hollowAttributeDTOList = hollowAttributeSaveData.getHollowAttributeDTOList();
        // 如果当前世界没有空洞数据，则生成第一个空洞（0号空洞）
        if (hollowAttributeDTOList.isEmpty()) {
            HollowAttributeDTO hollowAttributeDTO = biomeService.generateRandomHollow(
                    serverLevel,
                    "零号空洞",
                    500
            );
            System.out.println("新世界生成0号空洞：" + hollowAttributeDTO);
        }
    }
}
