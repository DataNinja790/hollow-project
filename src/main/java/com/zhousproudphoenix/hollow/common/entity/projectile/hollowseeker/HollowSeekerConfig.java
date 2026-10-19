package com.zhousproudphoenix.hollow.common.entity.projectile.hollowseeker;

import com.zhousproudphoenix.hollow.common.util.ResourceUtils;

public class HollowSeekerConfig {
    private HollowSeekerConfig() {}

    public static final String HOLLOW_SEEKER_ID = "hollow_seeker";

    // 核心实体部件的名称
    public static final String MAIN_PART = "main";

    // mc中建模的高和宽
    public static final float WIDTH = 0.25f;
    public static final float HEIGHT = 0.25f;

    // 材质像素大小
    public static final int PIXEL_WIDTH = 8;
    public static final int PIXEL_HEIGHT = 8;

    public static final String TEXTURE_PATH = ResourceUtils.getEntityTexturePath(HOLLOW_SEEKER_ID);
}
