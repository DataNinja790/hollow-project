package com.zhousproudphoenix.hollow.common.data;

import com.zhousproudphoenix.hollow.common.utils.MathUtils;
import lombok.Data;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.RandomSource;
import java.util.ArrayList;
import java.util.List;

@Data
public class HollowManagerData implements IData {
    // NBT 键名常量
    public static final String NBT_HOLLOW_ATTRIBUTE_DATA_LIST = "hollowAttributeDataList";
    public static final String NBT_NEXT_HOLLOW_SPAWN_TICK = "nextHollowSpawnTick";

    private final List<HollowAttributeData> hollowAttributeDataList;    // 空洞数据列表
    private Integer nextHollowSpawnTick;                                // 下一次空洞生成的tick

    public HollowManagerData() {
        hollowAttributeDataList = new ArrayList<>();
        nextHollowSpawnTick = MathUtils.getRandomIntInRange(RandomSource.create(), 24000, 48000);
    }

    @Override
    public void saveNBT(CompoundTag tag) {
        ListTag listTag = new ListTag();
        for (HollowAttributeData data : hollowAttributeDataList) {
            CompoundTag itemTag = new CompoundTag();
            data.saveNBT(itemTag);
            listTag.add(itemTag);
        }
        tag.put(NBT_HOLLOW_ATTRIBUTE_DATA_LIST, listTag);
        tag.putInt(NBT_NEXT_HOLLOW_SPAWN_TICK, nextHollowSpawnTick);
    }

    @Override
    public void loadNBT(CompoundTag tag) {
        hollowAttributeDataList.clear();
        ListTag listTag = tag.getList(NBT_HOLLOW_ATTRIBUTE_DATA_LIST, Tag.TAG_COMPOUND);
        for (int i = 0; i < listTag.size(); i++) {
            HollowAttributeData hollowAttributeData = new HollowAttributeData();
            hollowAttributeData.loadNBT(listTag.getCompound(i));
            hollowAttributeDataList.add(hollowAttributeData);
        }
        nextHollowSpawnTick = tag.getInt(NBT_NEXT_HOLLOW_SPAWN_TICK);
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeInt(hollowAttributeDataList.size());
        for (HollowAttributeData data : hollowAttributeDataList) {
            data.encode(buffer);
        }
        buffer.writeInt(nextHollowSpawnTick);
    }

    @Override
    public void decode(FriendlyByteBuf buffer) {
        hollowAttributeDataList.clear();
        int size = buffer.readInt();
        for (int i = 0; i < size; i++) {
            HollowAttributeData data = new HollowAttributeData();
            data.decode(buffer);
            hollowAttributeDataList.add(data);
        }
        nextHollowSpawnTick = buffer.readInt();
    }
}
