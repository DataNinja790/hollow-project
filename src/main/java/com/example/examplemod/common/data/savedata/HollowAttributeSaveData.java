package com.example.examplemod.common.data.savedata;

import com.example.examplemod.common.data.dto.HollowAttributeDTO;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class HollowAttributeSaveData extends SavedData {
    private static final String DATA_KEY = "hollow_manager";
    private List<HollowAttributeDTO> hollowAttributeDTOList = new ArrayList<>();

    /**
     * 当内存中没有缓存时，底层是调用默认的构造方法，此时应该初始化这个空洞属性列表
     */
    public HollowAttributeSaveData() {
        hollowAttributeDTOList = new ArrayList<>();
    }

    /**
     * 存盘方法
     * @param pCompoundTag the {@code CompoundTag} to save the {@code SavedData} to
     * @return
     */
    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag pCompoundTag) {
        ListTag hollowListTag = new ListTag();
        for (HollowAttributeDTO hollowAttributeDTO : hollowAttributeDTOList) {
            CompoundTag compoundTag = new CompoundTag();
            if (hollowAttributeDTO.getCenterPos() != null) {
                compoundTag.putInt("hollow_x", hollowAttributeDTO.getCenterPos().getX());
                compoundTag.putInt("hollow_y", hollowAttributeDTO.getCenterPos().getY());
                compoundTag.putInt("hollow_z", hollowAttributeDTO.getCenterPos().getZ());
            }
            if (hollowAttributeDTO.getCenterPos() != null) {
                compoundTag.putInt("hollow_radius", hollowAttributeDTO.getRadius());
            }
            if (hollowAttributeDTO.getHollowName() != null) {
                compoundTag.putString("hollow_name", hollowAttributeDTO.getHollowName());
            }
            hollowListTag.add(compoundTag);
        }
        pCompoundTag.put("hollow_attributes", hollowListTag);
        return pCompoundTag;
    }

    /**
     * 从磁盘加载到内存中并还原成java对象
     * @param pCompoundTag
     * @return
     */
    public static HollowAttributeSaveData load(CompoundTag pCompoundTag) {
        HollowAttributeSaveData hollowAttributeSaveData = new HollowAttributeSaveData();
        ListTag hollowListTag = pCompoundTag.getList("hollow_attributes", 10);
        List<HollowAttributeDTO> hollowAttributeDTOList = new ArrayList<>();
        for (int i = 0; i < hollowListTag.size(); i++) {
            CompoundTag compoundTag = hollowListTag.getCompound(i);
            HollowAttributeDTO hollowAttributeDTO = new HollowAttributeDTO();
            int centerPosX = compoundTag.getInt("hollow_x");
            int centerPosY = compoundTag.getInt("hollow_y");
            int centerPosZ = compoundTag.getInt("hollow_z");
            BlockPos centerPos = new BlockPos(centerPosX, centerPosY, centerPosZ);
            hollowAttributeDTO.setHollowName(compoundTag.getString("hollow_name"));
            hollowAttributeDTO.setRadius(compoundTag.getInt("hollow_radius"));
            hollowAttributeDTO.setCenterPos(centerPos);
            hollowAttributeDTOList.add(hollowAttributeDTO);
        }
        hollowAttributeSaveData.hollowAttributeDTOList = hollowAttributeDTOList;
        return hollowAttributeSaveData;
    }

    /**
     *
     * @param level
     * @return
     */
    public static HollowAttributeSaveData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        DimensionDataStorage storage = overworld.getDataStorage();
        return storage.computeIfAbsent(HollowAttributeSaveData::load, HollowAttributeSaveData::new, DATA_KEY);
    }

    public List<HollowAttributeDTO> getHollowAttributeDTOList() {
        return hollowAttributeDTOList;
    }
}
