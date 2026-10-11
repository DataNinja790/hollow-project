package com.zhousproudphoenix.hollow.common.utils;

public class ResourceUtils {
    public final static String ENTITY_ANIMATION_PATH = "animations/";           // 放实体动画的父路径
    public final static String ENTITY_GEO_PATH = "geo/";                        // 放实体建模的父路径
    public final static String ENTITY_TEXTURE_PATH = "textures/entity/";        // 放实体贴图的父路径
    public final static String ENTITY_ANIMATION_SUFFIX = ".animation.json";     // 实体动画文件后缀
    public final static String ENTITY_TEXTURE_SUFFIX = ".png";                  // 实体贴图文件后缀
    public final static String ENTITY_GEO_SUFFIX = ".geo.json";                 // 实体建模文件后缀

    /**
     * 生成实体动画文件路径
     * @param entityId  实体id
     * @return 实体动画文件路径
     */
    public static String getEntityAnimationPath(String entityId) {
        return ENTITY_ANIMATION_PATH + entityId + ENTITY_ANIMATION_SUFFIX;
    }

    /**
     * 生成实体贴图文件路径
     * @param entityId  实体id
     * @return 实体贴图文件路径
     */
    public static String getEntityTexturePath(String entityId) {
        return ENTITY_TEXTURE_PATH + entityId + ENTITY_TEXTURE_SUFFIX;
    }

    /**
     * 生成实体建模文件路径
     * @param entityId  实体id
     * @return 实体建模文件路径
     */
    public static String getEntityGeoPath(String entityId) {
        return ENTITY_GEO_PATH + entityId + ENTITY_GEO_SUFFIX;
    }

    /**
     * 生成一份空的动画文件路径
     * @return 实体动画文件路径
     */
    public static String getEntityAnimationPath() {
        return getEntityAnimationPath("empty");
    }
}
