package com.example.examplemod.common.service.impl;

import com.example.examplemod.common.data.dto.HollowAttributeDTO;
import com.example.examplemod.common.data.savedata.HollowAttributeSaveData;
import com.example.examplemod.common.service.BiomeService;
import com.example.examplemod.common.utils.BiomeUtils;
import com.example.examplemod.common.utils.MathUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;

public class BiomeServiceImpl implements BiomeService {
    @Override
    public HollowAttributeDTO generateRandomHollow(ServerLevel overworld, String hollowName, Integer radius) {
        HollowAttributeSaveData hollowAttributeSaveData = HollowAttributeSaveData.get(overworld);
        HollowAttributeDTO hollowAttributeDTO = new HollowAttributeDTO();
        // 生成随机坐标
        BlockPos centerPos = BiomeUtils.generateRandomSurfacePosition(overworld, overworld.getRandom(), 20000);
        // 设置空洞中心坐标
        hollowAttributeDTO.setCenterPos(centerPos);
        // 设置空洞半径
        hollowAttributeDTO.setRadius(MathUtils.getRandomIntInRange(RandomSource.create(), 100, 300));
        if (radius != null && radius > 0) {
            // 如果有设置空洞半径，则用外部设置的
            hollowAttributeDTO.setRadius(radius);
        }
        // 设置空洞名称
        hollowAttributeDTO.setHollowName(hollowName);
        // 将新空洞添加到空洞列表中
        hollowAttributeSaveData.getHollowAttributeDTOList().add(hollowAttributeDTO);
        // 就当前磁盘数据状态设置为脏数据，后续会自动就内存数据保存到磁盘
        hollowAttributeSaveData.setDirty();
        return hollowAttributeDTO;
    }
}
