package com.zhousproudphoenix.hollow.common.entity.misc.ethercrystal;

import com.zhousproudphoenix.hollow.common.util.ResourceUtil;

public class EtherCrystalConfig {
    private EtherCrystalConfig() {}

    public static final String ETHER_CRYSTAL_ID = "ether_crystal";

    // mc中建模的高和宽
    public static final float WIDTH = 1.5f;
    public static final float HEIGHT = 4.5f;

    public static final String GEO0_PATH = ResourceUtil.getEntityGeoPath(ETHER_CRYSTAL_ID + "0");
    public static final String GEO1_PATH = ResourceUtil.getEntityGeoPath(ETHER_CRYSTAL_ID + "1");
    public static final String GEO2_PATH = ResourceUtil.getEntityGeoPath(ETHER_CRYSTAL_ID + "2");
    public static final String GEO3_PATH = ResourceUtil.getEntityGeoPath(ETHER_CRYSTAL_ID + "3");

    public static final String TEXTURE0_PATH = ResourceUtil.getEntityTexturePath(ETHER_CRYSTAL_ID + "0");
    public static final String TEXTURE1_PATH = ResourceUtil.getEntityTexturePath(ETHER_CRYSTAL_ID + "1");
    public static final String TEXTURE2_PATH = ResourceUtil.getEntityTexturePath(ETHER_CRYSTAL_ID + "2");
    public static final String TEXTURE3_PATH = ResourceUtil.getEntityTexturePath(ETHER_CRYSTAL_ID + "3");

    public static final String ANIMATION_PATH = ResourceUtil.getEntityAnimationPath();
}
