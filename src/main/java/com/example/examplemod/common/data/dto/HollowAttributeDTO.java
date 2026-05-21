package com.example.examplemod.common.data.dto;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public class HollowAttributeDTO {
    private BlockPos centerPos;                     // 空洞圆心坐标
    private int radius;                             // 空洞半径
    private String hollowName;                      // 空洞名称

    public HollowAttributeDTO() {}

    public HollowAttributeDTO(BlockPos centerPos, int radius, String hollowName) {
        this.centerPos = centerPos;
        this.radius = radius;
        this.hollowName = hollowName;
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

    @Override
    public String toString() {
        return "HollowAttributeDTO{" + "centerPos=" + centerPos + ", radius=" + radius + ", hollowName=" + hollowName + '}';
    }
}
