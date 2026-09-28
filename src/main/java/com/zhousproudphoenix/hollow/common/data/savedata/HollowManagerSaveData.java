package com.zhousproudphoenix.hollow.common.data.savedata;

import com.zhousproudphoenix.hollow.common.data.HollowManagerData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.jetbrains.annotations.NotNull;

public class HollowManagerSaveData extends SavedData {
    // 存储在磁盘中的文件名
    private static final String DATA_KEY = "hollow_manager";
    // 存储的数据
    private final HollowManagerData hollowManagerData;

    /**
     * 当内存中没有缓存时，底层是调用默认的构造方法，此时应该初始化这个空洞属性列表
     */
    public HollowManagerSaveData() {
        hollowManagerData = new HollowManagerData();
    }

    /**
     * 存盘方法
     * @param pCompoundTag 存盘中转站
     * @return 存盘中转站
     */
    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag pCompoundTag) {
        hollowManagerData.saveNBT(pCompoundTag);
        return pCompoundTag;
    }

    /**
     * 从磁盘加载到内存中并还原成java对象
     * @param pCompoundTag 存盘中转站
     * @return 存盘中转站
     */
    public static HollowManagerSaveData load(CompoundTag pCompoundTag) {
        HollowManagerSaveData hollowManagerSaveData = new HollowManagerSaveData();
        hollowManagerSaveData.getHollowManagerData().loadNBT(pCompoundTag);
        return hollowManagerSaveData;
    }

    /**
     * 外部获取这个HollowManagerSaveData对象的方法
     * @param level 当前世界实例
     * @return 空洞全局对象
     */
    public static HollowManagerSaveData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        DimensionDataStorage storage = overworld.getDataStorage();
        // 如果存在当前需要的磁盘文件，则通过load方法加载出来，否则new一个并返回
        return storage.computeIfAbsent(HollowManagerSaveData::load, HollowManagerSaveData::new, DATA_KEY);
    }

    // get和set方法
    public HollowManagerData getHollowManagerData() {
        return hollowManagerData;
    }
}
