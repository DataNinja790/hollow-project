package com.example.examplemod.common.event.handler;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.common.data.dto.HollowAttributeDTO;
import com.example.examplemod.common.data.savedata.HollowAttributeSaveData;
import com.example.examplemod.common.data.syncpacket.HollowAttributeSyncPacket;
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
            HollowAttributeDTO hollowAttributeDTO = new HollowAttributeDTO();
            // 生成随机坐标
            BlockPos centerPos = BiomeUtils.generateRandomSurfacePosition(serverLevel.getRandom(), 20000);
            // 设置空洞中心坐标
            hollowAttributeDTO.setCenterPos(centerPos);
            // 设置空洞半径
            hollowAttributeDTO.setRadius(500);
            // 设置空洞名称
            hollowAttributeDTO.setHollowName("0号空洞");
            // 将新空洞添加到空洞列表中
            hollowAttributeDTOList.add(hollowAttributeDTO);
            // 就当前磁盘数据状态设置为脏数据，后续会自动就内存数据保存到磁盘
            hollowAttributeSaveData.setDirty();
            System.out.println("新世界生成0号空洞：" + hollowAttributeDTO);
        }
    }
}
