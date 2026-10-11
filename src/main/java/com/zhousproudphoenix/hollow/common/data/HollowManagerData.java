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
    private final List<HollowAttributeData> hollowAttributeDataList;
    private Integer nextHollowSpawnTick;

    public HollowManagerData() {
        hollowAttributeDataList = new ArrayList<>();
        nextHollowSpawnTick = MathUtils.getRandomIntInRange(RandomSource.create(), 24000, 48000);
    }

    @Override
    public void saveNBT(CompoundTag tag) {
        ListTag listTag = new ListTag();
        for (HollowAttributeData data : hollowAttributeDataList) {
            CompoundTag itemTag = new CompoundTag();
            data.saveNBT(itemTag); // 假设你的数据类有 saveNBT
            listTag.add(itemTag);
        }
        tag.put("hollowAttributeDataList", listTag);
        tag.putInt("nextHollowSpawnTick", nextHollowSpawnTick);
    }

    @Override
    public void loadNBT(CompoundTag tag) {
        hollowAttributeDataList.clear();
        ListTag listTag = tag.getList("hollowAttributeDataList", Tag.TAG_COMPOUND);
        for (int i = 0; i < listTag.size(); i++) {
            HollowAttributeData data = new HollowAttributeData();
            data.loadNBT(listTag.getCompound(i));
            hollowAttributeDataList.add(data);
        }
        nextHollowSpawnTick = tag.getInt("nextHollowSpawnTick");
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
