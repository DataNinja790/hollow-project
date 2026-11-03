package com.zhousproudphoenix.hollow.common.entity.misc.hollowfissureleading;

import lombok.Getter;

import java.util.Random;

@Getter
public enum HollowFissureLeadingType {
    EXIT(0),
    RANDOM(1),
    LINKED(2);

    final int id;

    HollowFissureLeadingType(int id) {
        this.id = id;
    }

    public static HollowFissureLeadingType byId(int id) {
        for (HollowFissureLeadingType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return EXIT;
    }

    public static HollowFissureLeadingType getRandom() {
        HollowFissureLeadingType[] types = values();
        return types[(int) (Math.random() * types.length)];
    }

    public int getMaxCount(int radius) {
        return switch (this) {
            case EXIT -> Math.max(1, radius / 100);
            case RANDOM -> Math.max(1, radius / 25);
            case LINKED -> Math.max(2, (radius / 100) * 2);
        };
    }
}
