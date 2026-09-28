package com.zhousproudphoenix.hollow.client.data;

import com.zhousproudphoenix.hollow.common.data.HollowAttributeData;

import java.util.HashSet;
import java.util.Set;

public class ClientState {
    // 所有玩家附件的空洞数据（去重），用于渲染空洞特效
    private final static Set<HollowAttributeData> HOLLOW_TO_RENDER = new HashSet<HollowAttributeData>();

    public static Set<HollowAttributeData> getHollowAttributeDataSet() {
        return HOLLOW_TO_RENDER;
    }

    /**
     * 清空数据的方法
     */
    public static void clear() {
        HOLLOW_TO_RENDER.clear();
    }
}
