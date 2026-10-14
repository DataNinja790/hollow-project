package com.zhousproudphoenix.hollow.common.data;

import lombok.Data;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;

@Data
public class HollowAttributeData implements IData {
    // NBT 键名常量
    public static final String NBT_CENTER_POS = "centerPos";
    public static final String NBT_RADIUS = "radius";
    public static final String NBT_HOLLOW_NAME = "hollowName";

    private BlockPos centerPos;                     // 空洞圆心坐标
    private int radius;                             // 空洞半径
    private String hollowName;                      // 空洞名称

    @Override
    public void saveNBT(CompoundTag tag) {
        tag.put(NBT_CENTER_POS, NbtUtils.writeBlockPos(centerPos));
        tag.putInt(NBT_RADIUS, radius);
        tag.putString(NBT_HOLLOW_NAME, hollowName);
    }

    @Override
    public void loadNBT(CompoundTag tag) {
        centerPos = NbtUtils.readBlockPos(tag.getCompound(NBT_CENTER_POS));
        radius = tag.getInt(NBT_RADIUS);
        hollowName = tag.getString(NBT_HOLLOW_NAME);
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(centerPos);
        buffer.writeInt(radius);
        buffer.writeUtf(hollowName);
    }

    @Override
    public void decode(FriendlyByteBuf buffer) {
        centerPos = buffer.readBlockPos();
        radius = buffer.readInt();
        hollowName = buffer.readUtf();
    }
}
