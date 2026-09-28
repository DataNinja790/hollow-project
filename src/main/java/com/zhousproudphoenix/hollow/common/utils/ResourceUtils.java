package com.zhousproudphoenix.hollow.common.utils;

import com.zhousproudphoenix.hollow.common.constant.ResourceConstant;

public class ResourceUtils {
    /**
     * 生成实体动画文件路径
     * @param entityId  实体id
     * @return          实体动画文件路径
     */
    public static String getEntityAnimationPath(String entityId) {
        return ResourceConstant.ENTITY_ANIMATION_PATH + entityId + ResourceConstant.ENTITY_ANIMATION_SUFFIX;
    }

    /**
     * 生成实体贴图文件路径
     * @param entityId  实体id
     * @return          实体贴图文件路径
     */
    public static String getEntityTexturePath(String entityId) {
        return ResourceConstant.ENTITY_TEXTURE_PATH + entityId + ResourceConstant.ENTITY_TEXTURE_SUFFIX;
    }

    /**
     * 生成实体建模文件路径
     * @param entityId  实体id
     * @return          实体建模文件路径
     */
    public static String getEntityGeoPath(String entityId) {
        return ResourceConstant.ENTITY_GEO_PATH + entityId + ResourceConstant.ENTITY_GEO_SUFFIX;
    }

    /**
     * 生成一份空的动画文件路径
     * @return          实体动画文件路径
     */
    public static String getEntityAnimationPath() {
        return getEntityAnimationPath("empty");
    }
}
