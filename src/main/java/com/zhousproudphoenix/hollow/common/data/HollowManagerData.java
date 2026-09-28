package com.zhousproudphoenix.hollow.common.data;

import com.zhousproudphoenix.hollow.common.utils.MathUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.RandomSource;
import java.util.ArrayList;
import java.util.List;

public class HollowManagerData implements Data {
    private final List<HollowAttributeData> hollowAttributeDataList;
    private Integer nextHollowSpawnTick;

    /**
     * 无参构造
     */
    public HollowManagerData() {
        hollowAttributeDataList = new ArrayList<>();
        nextHollowSpawnTick = MathUtils.getRandomIntInRange(RandomSource.create(), 24000, 48000);
    }

    /**
     * 存盘方法
     * @param tag 存盘中转站
     */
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

    /**
     * 从存盘读出来的方法
     * @param tag 存盘中转站
     */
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

    /**
     * 打包到网络包的方法
     * @param buffer 网络包
     */
    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeInt(hollowAttributeDataList.size());
        for (HollowAttributeData data : hollowAttributeDataList) {
            data.encode(buffer);
        }
        buffer.writeInt(nextHollowSpawnTick);
    }

    /**
     * 从网络包中解包
     * @param buffer 网络包
     */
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

    public List<HollowAttributeData> getHollowAttributeDataList() {
        return hollowAttributeDataList;
    }

    public Integer getNextHollowSpawnTick() {
        return nextHollowSpawnTick;
    }

    public void setNextHollowSpawnTick(Integer nextHollowSpawnTick) {
        this.nextHollowSpawnTick = nextHollowSpawnTick;
    }
}
