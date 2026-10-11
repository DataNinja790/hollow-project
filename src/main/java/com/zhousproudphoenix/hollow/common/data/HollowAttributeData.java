package com.zhousproudphoenix.hollow.common.data;

import lombok.Data;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Objects;

@Data
public class HollowAttributeData implements IData {
    private BlockPos centerPos;                     // 空洞圆心坐标
    private int radius;                             // 空洞半径
    private String hollowName;                      // 空洞名称

    @Override
    public void saveNBT(CompoundTag tag) {
        tag.put("centerPos", NbtUtils.writeBlockPos(this.centerPos));
        tag.putInt("radius", radius);
        tag.putString("hollowName", hollowName);
    }

    @Override
    public void loadNBT(CompoundTag tag) {
        this.centerPos = NbtUtils.readBlockPos(tag.getCompound("centerPos"));
        this.radius = tag.getInt("radius");
        this.hollowName = tag.getString("hollowName");
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(centerPos);
        buffer.writeInt(radius);
        buffer.writeUtf(hollowName);
    }

    @Override
    public void decode(FriendlyByteBuf buffer) {
        this.centerPos = buffer.readBlockPos();
        this.radius = buffer.readInt();
        this.hollowName = buffer.readUtf();
    }
}
