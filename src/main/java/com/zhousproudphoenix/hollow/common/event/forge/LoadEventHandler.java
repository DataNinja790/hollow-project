package com.zhousproudphoenix.hollow.common.event.forge;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import com.zhousproudphoenix.hollow.common.manager.HollowManager;
import com.zhousproudphoenix.hollow.common.savedata.HollowManagerSaveData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class LoadEventHandler {
    public static final String PRIMORDIAL_HOLLOW_NAME = "零号空洞";
    public static final int PRIMORDIAL_HOLLOW_RADIUS = 500;
    /** 0 号空洞距世界出生点的最小距离（格） */
    public static final int PRIMORDIAL_HOLLOW_MIN_DISTANCE = 1100;
    /** 0 号空洞距世界出生点的最大距离（格） */
    public static final int PRIMORDIAL_HOLLOW_MAX_DISTANCE = 1200;

    /**
     * 世界加载后立马执行的初始化
     * @param event 当前世界
     */
    @SubscribeEvent
    public static void onWorldLoad(LevelEvent.Load event) {
        // 确保是服务器端，如果是客户端直接返回
        if (event.getLevel().isClientSide()) return;
        // 获取当前世界
        ServerLevel serverLevel = (ServerLevel) event.getLevel();
        // 判断当前世界是不是主世界，如果不是直接返回
        if (!serverLevel.dimension().equals(Level.OVERWORLD)) return;
        // 获取磁盘中的空洞数据
        HollowManagerSaveData hollowManagerSaveData = HollowManagerSaveData.get(serverLevel);
        List<HollowAttributeData> hollowAttributeDataList =
                hollowManagerSaveData.getHollowManagerData().getHollowAttributeDataList();
        // 如果当前世界没有空洞数据，则生成第一个空洞（0号空洞）
        if (hollowAttributeDataList.isEmpty()) {
            HollowManager.generateHollowNearSpawn(
                    serverLevel,
                    PRIMORDIAL_HOLLOW_NAME,
                    PRIMORDIAL_HOLLOW_RADIUS,
                    PRIMORDIAL_HOLLOW_MIN_DISTANCE,
                    PRIMORDIAL_HOLLOW_MAX_DISTANCE
            );
        }
    }
}
