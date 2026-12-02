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
     * 完全照抄原版 ArrowRenderer 的旋转：模型长轴在 X 上，先 yaw - 90 再绕 Z 俯仰。
     * 这样不依赖 GeckoLib 的模型朝向约定。
     */
    @Override
    protected void applyRotations(ModifiedHeavyBoltEntity entity, PoseStack poseStack,
                                  float ageInTicks, float rotationYaw, float partialTick) {
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot()) - 180.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot())));
        float shake = (float) animatable.shakeTime - partialTick;
        if (shake > 0.0F) {
            float shakeAngle = -Mth.sin(shake * 3.0F) * shake;
            poseStack.mulPose(Axis.XP.rotationDegrees(shakeAngle));
        }
    }
}
