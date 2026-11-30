package com.zhousproudphoenix.hollow.common.event.forge;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;
import com.zhousproudphoenix.hollow.common.entity.misc.hollowfissureleading.HollowFissureLeadingType;
import com.zhousproudphoenix.hollow.common.manager.HollowManager;
import com.zhousproudphoenix.hollow.common.savedata.HollowManagerSaveData;
import com.zhousproudphoenix.hollow.common.util.MathUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.List;

@Mod.EventBusSubscriber(modid = Hollow.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class WorldTickHandler {
    public static final String DEFAULT_HOLLOW_NAME = "未知空洞";
    // 生成新空洞的时间间隔
    public static final int HOLLOW_SPAWN_INTERVAL = 20 * 60 * 30;
    // 全局裂隙检查间隔
    public static final int GLOBAL_FISSURE_CHECK_INTERVAL = 20 * 60;

    /**
     * 每一刻都触发的事件
     * @param event 世界实例
     */
    @SubscribeEvent
    public static void onWorldTick(TickEvent.LevelTickEvent event) {
        // 判断是不是服务器端，如果不是服务器端直接返回，只在服务器端运行
        if (!(event.side == LogicalSide.SERVER && event.phase == TickEvent.Phase.END)) return;
        Level level = event.level;
        // 判断是不是主世界
        if (level.dimension() != Level.OVERWORLD) return;
        ServerLevel serverLevel = (ServerLevel) level;
        if (level.getGameTime() % HOLLOW_SPAWN_INTERVAL == 0) {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            HollowManager.generateRandomHollow(
                    serverLevel,
                    DEFAULT_HOLLOW_NAME,
                    MathUtil.getRandomIntInRange(server.overworld().getRandom(), 100, 300));
        }
        HollowManagerSaveData saveData = HollowManagerSaveData.get(serverLevel);
        List<HollowAttributeData> hollowDataList = saveData
                .getHollowManagerData()
                .getHollowAttributeDataList();
        for (HollowAttributeData hollowData : hollowDataList) {
            if (hollowData.getTick() % GLOBAL_FISSURE_CHECK_INTERVAL == 0) {
                HollowFissureLeadingType type = HollowFissureLeadingType.getRandom();
                if (HollowManager.canSpawnNewFissure(hollowData, type)) {
                    HollowManager.spawnHollowFissure(serverLevel, hollowData, type);
                }
            }
            hollowData.setTick(hollowData.getTick() + 1);
        }
        saveData.setDirty();
    }
}
