package com.zhousproudphoenix.hollow.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zhousproudphoenix.hollow.common.entity.projectile.hollowseeker.HollowSeekerConfig;
import com.zhousproudphoenix.hollow.common.entity.projectile.hollowseeker.HollowSeekerEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.jetbrains.annotations.NotNull;

public class HollowSeekerModel<T extends HollowSeekerEntity> extends EntityModel<T> {
    private final ModelPart mainPart;

    public HollowSeekerModel(ModelPart root) {
        this.mainPart = root.getChild(HollowSeekerConfig.MAIN_PART);
    }

    /**
     * 建模怎么画的
     */
    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        // 创建一个 8x8 的扁平正方形（厚度为0），完美模拟末影眼的效果
        partdefinition.addOrReplaceChild(HollowSeekerConfig.MAIN_PART,
                CubeListBuilder.create()
                        .texOffs(0, 0) // 从你的贴图 (x:0, y:0) 位置开始读取
                        .addBox((float) -HollowSeekerConfig.PIXEL_WIDTH / 2,
                                (float) -HollowSeekerConfig.PIXEL_HEIGHT / 2,
                                0.0F,
                                HollowSeekerConfig.PIXEL_WIDTH,
                                HollowSeekerConfig.PIXEL_HEIGHT,
                                0.0F), // -4到4是8个像素宽，刚好居中
                PartPose.ZERO); // 位置在中心点
        return LayerDefinition.create(meshdefinition, HollowSeekerConfig.PIXEL_WIDTH, HollowSeekerConfig.PIXEL_HEIGHT);
    }

    @Override
    public void setupAnim(@NotNull T pEntity,
                          float pLimbSwing,
                          float pLimbSwingAmount,
                          float pAgeInTicks,
                          float pNetHeadYaw,
                          float pHeadPitch) {}

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack,
                               @NotNull VertexConsumer vertexConsumer,
                               int packedLight,
                               int packedOverlay,
                               float red,
                               float green,
                               float blue,
                               float alpha) {
        // 将这个部件绘制到屏幕上
        mainPart.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
