package com.zhousproudphoenix.hollow.common.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public interface IData {
    /**
     * 存盘方法
     * @param tag 存盘中转站
     */
    void saveNBT(CompoundTag tag);

    /**
     * 从存盘读出来的方法
     * @param tag 存盘中转站
     */
    void loadNBT(CompoundTag tag);

    /**
     * 打包到网络包的方法
     * @param buffer 网络包
     */
    void encode(FriendlyByteBuf buffer);

    /**
     * 从网络包中解包
     * @param buffer 网络包
     */
    void decode(FriendlyByteBuf buffer);
}
