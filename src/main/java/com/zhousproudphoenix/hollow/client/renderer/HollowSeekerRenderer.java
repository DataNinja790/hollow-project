package com.zhousproudphoenix.hollow.client.renderer;

import com.zhousproudphoenix.hollow.Hollow;
import com.zhousproudphoenix.hollow.client.event.binding.ClientEntityRenderEvents;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zhousproudphoenix.hollow.client.model.HollowSeekerModel;
import com.zhousproudphoenix.hollow.common.entity.projectile.hollowseeker.HollowSeekerConfig;
import com.zhousproudphoenix.hollow.common.entity.projectile.hollowseeker.HollowSeekerEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class HollowSeekerRenderer extends EntityRenderer<HollowSeekerEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Hollow.MOD_ID, HollowSeekerConfig.TEXTURE_PATH);

    private final HollowSeekerModel<HollowSeekerEntity> model;

    public HollowSeekerRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new HollowSeekerModel<>(context.bakeLayer(ClientEntityRenderEvents.HOLLOW_SEEKER_LAYER));
    }

    /**
     * 这是每一帧都会调用的渲染方法
     * @param entity        当前正在渲染的实体实例
     * @param entityYaw     实体的偏航角（水平旋转角度）
     * @param partialTicks  当前帧与上一游戏 tick 之间的微调时间（用于实现丝滑的平滑插值）
     * @param poseStack     渲染矩阵栈，用于处理模型的位置平移、旋转和缩放变换
     * @param buffer        多重缓冲区源，用来获取绘制特定纹理所需的顶点消费者（VertexConsumer）
     * @param packedLight   混合光照值（打包了方块光和天空光的亮度数据，决定实体明暗度）
     */
    @Override
    public void render(@NotNull HollowSeekerEntity entity,
                       float entityYaw,
                       float partialTicks,
                       PoseStack poseStack,
                       MultiBufferSource buffer,
                       int packedLight) {
        // 保存当前的矩阵状态
        poseStack.pushPose();
        // 强制模型始终面向玩家
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        // 获取渲染缓冲区 (告诉游戏用什么材质去画这个模型)
        VertexConsumer vertexConsumer = buffer.getBuffer(model.renderType(TEXTURE));
        // 绘制
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        // 恢复矩阵状态，防止影响其他实体的渲染
        poseStack.popPose();
        // 调用父类的渲染逻辑
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    /**
     * 返回这个实体的材质贴图
     * @param entity    实体
     * @return          实体的材质贴图
     */
    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull HollowSeekerEntity entity) {
        return TEXTURE;
    }
}
