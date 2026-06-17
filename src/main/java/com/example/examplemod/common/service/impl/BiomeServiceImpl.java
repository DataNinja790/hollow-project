package com.example.examplemod.common.service.impl;

import com.example.examplemod.common.data.HollowAttributeData;
import com.example.examplemod.common.data.savedata.HollowManagerSaveData;
import com.example.examplemod.common.service.BiomeService;
import com.example.examplemod.common.utils.BiomeUtils;
import com.example.examplemod.common.utils.MathUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

public class BiomeServiceImpl implements BiomeService {
    /**
     * 生成空洞的方法
     * @param overworld     当前世界的实例
     * @param hollowName    空洞名称
     * @param radius        空洞半径
     * @return              空洞对象
     */
    @Override
    public HollowAttributeData generateRandomHollow(ServerLevel overworld, String hollowName, Integer radius) {
        HollowManagerSaveData hollowManagerSaveData = HollowManagerSaveData.get(overworld);
        HollowAttributeData hollowAttributeData = new HollowAttributeData();
        // 生成随机坐标
        BlockPos centerPos = BiomeUtils.generateRandomSurfacePosition(overworld, overworld.getRandom(), 20000);
        // 设置空洞中心坐标
        hollowAttributeData.setCenterPos(centerPos);
        // 设置空洞半径
        hollowAttributeData.setRadius(MathUtils.getRandomIntInRange(RandomSource.create(), 100, 300));
        if (radius != null && radius > 0) {
            // 如果有设置空洞半径，则用外部设置的
            hollowAttributeData.setRadius(radius);
        }
        // 设置空洞名称
        hollowAttributeData.setHollowName(hollowName);
        // 将新空洞添加到空洞列表中
        hollowManagerSaveData.getHollowManagerData().getHollowAttributeDataList().add(hollowAttributeData);
        // 就当前磁盘数据状态设置为脏数据，后续会自动就内存数据保存到磁盘
        hollowManagerSaveData.setDirty();
        return hollowAttributeData;
    }
}
