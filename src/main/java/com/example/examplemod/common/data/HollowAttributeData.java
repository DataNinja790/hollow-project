package com.example.examplemod.common.data;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;

import java.io.Serializable;
import java.util.Objects;

public class HollowAttributeData implements Data {
    private BlockPos centerPos;                     // 空洞圆心坐标
    private int radius;                             // 空洞半径
    private String hollowName;                      // 空洞名称

    /**
     * 无参构造方法
     */
    public HollowAttributeData() {}

    /**
     * 存盘方法
     * @param tag 存盘中转站
     */
    public void saveNBT(CompoundTag tag) {
        tag.put("centerPos", NbtUtils.writeBlockPos(this.centerPos));
        tag.putInt("radius", radius);
        tag.putString("hollowName", hollowName);
    }

    /**
     * 读盘方法
     * @param tag 存盘中转站
     */
    public void loadNBT(CompoundTag tag) {
        this.centerPos = NbtUtils.readBlockPos(tag.getCompound("centerPos"));
        this.radius = tag.getInt("radius");
        this.hollowName = tag.getString("hollowName");
    }

    /**
     * 打包逻辑：将所有数据写入网络缓冲区
     * @param buffer 网络包
     */
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(centerPos);
        buffer.writeInt(radius);
        buffer.writeUtf(hollowName);
    }

    /**
     * 解包逻辑：从缓冲区读取数据并覆盖
     * @param buffer 网络包
     */
    public void decode(FriendlyByteBuf buffer) {
        this.centerPos = buffer.readBlockPos();
        this.radius = buffer.readInt();
        this.hollowName = buffer.readUtf();
    }

    @Override
    public String toString() {
        return "HollowAttributeData{" +
                "centerPos=" + centerPos +
                ", radius=" + radius +
                ", hollowName=" + hollowName +'}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        HollowAttributeData that = (HollowAttributeData) o;
        return radius == that.radius && Objects.equals(centerPos, that.centerPos) && Objects.equals(hollowName, that.hollowName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(centerPos, radius, hollowName);
    }

    public BlockPos getCenterPos() {
        return centerPos;
    }

    public int getRadius() {
        return radius;
    }

    public String getHollowName() {
        return hollowName;
    }

    public void setCenterPos(BlockPos centerPos) {
        this.centerPos = centerPos;
    }

    public void setRadius(int radius) {
        this.radius = radius;
    }

    public void setHollowName(String hollowName) {
        this.hollowName = hollowName;
    }
}
