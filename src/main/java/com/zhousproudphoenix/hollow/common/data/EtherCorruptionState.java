package com.zhousproudphoenix.hollow.common.data;

import lombok.Getter;

@Getter
public enum EtherCorruptionState {
    // 侵蚀度下降
    DECREASING(-1),
    // 侵蚀度不增加
    STAGNANT(0),
    // 正常增加侵蚀度
    INCREASING(1);

    private final int value;

    EtherCorruptionState(int value) {
        this.value = value;
    }

    /**
     * 根据 value 反查枚举对象
     * @param value 值
     * @return 枚举对象
     */
    public static EtherCorruptionState fromValue(int value) {
        for (EtherCorruptionState state : values()) {
            if (state.value == value) return state;
        }
        return STAGNANT;
    }
}
