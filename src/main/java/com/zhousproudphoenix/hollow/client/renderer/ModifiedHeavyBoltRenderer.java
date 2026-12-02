package com.zhousproudphoenix.hollow.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zhousproudphoenix.hollow.client.model.ModifiedHeavyBoltModel;
import com.zhousproudphoenix.hollow.common.entity.misc.modifiedheavybolt.ModifiedHeavyBoltEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ModifiedHeavyBoltRenderer extends GeoEntityRenderer<ModifiedHeavyBoltEntity> {
    public ModifiedHeavyBoltRenderer(EntityRendererProvider.Context renderManager, ModifiedHeavyBoltModel entityModel) {
        super(renderManager, entityModel);
    }

    /**
     * 模型长轴在 Z 轴（箭头朝 -Z / 北）：先绕 Y 旋转 yaw - 180，再绕 X 俯仰。
     */
    @Override
    protected void applyRotations(ModifiedHeavyBoltEntity entity, PoseStack poseStack,
                                  float ageInTicks, float rotationYaw, float partialTick) {
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) - 180.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
        float shake = (float) entity.shakeTime - partialTick;
        if (shake > 0.0F) {
            float shakeAngle = -Mth.sin(shake * 3.0F) * shake;
            poseStack.mulPose(Axis.XP.rotationDegrees(shakeAngle));
        }
    }
}
