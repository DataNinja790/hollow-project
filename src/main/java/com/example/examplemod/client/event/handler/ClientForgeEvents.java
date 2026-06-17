package com.example.examplemod.client.event.handler;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.client.data.ClientState;
import com.example.examplemod.client.renderer.CustomRenderTypes;
import com.example.examplemod.common.data.AgentAttributeData;
import com.example.examplemod.common.data.HollowAttributeData;
import com.example.examplemod.common.data.capability.AgentAttributeCapability;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeEvents {
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        // 获取当前玩家对象
        LocalPlayer player = mc.player;
        if (player == null) return;
        // 获取当前玩家的距离最近空洞的数据，并渲染出来
        player.getCapability(AgentAttributeCapability.AGENT_ATTRIBUTE_CAPABILITY).ifPresent(agentAttributeData -> {
            HollowAttributeData nearestHollow = agentAttributeData.getNearestHollow();
            // 判断是否存在距离玩家最近的空洞数据
            if (nearestHollow == null) return;
            // 画空洞特效
            drawHollowOverlay(event, nearestHollow.getCenterPos(), nearestHollow.getRadius());
        });
    }

    /**
     * 渲染空洞特效
     * @param event
     * @param center
     * @param radius
     */
    private static void drawHollowOverlay(RenderLevelStageEvent event, BlockPos center, double radius) {
        if (event == null || center == null || radius <= 0) return;
        float targetWorldX = center.getX();
        float targetWorldY = center.getY();
        float targetWorldZ = center.getZ();
        float maxAlpha = 0.85f; // 球体原本的最大透明度

        // 2. 获取位置与基础距离
        Minecraft mc = Minecraft.getInstance();
        Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
        Vec3 targetPos = new Vec3(targetWorldX, targetWorldY, targetWorldZ);
        double distanceToTarget = cameraPos.distanceTo(targetPos);

        // 3. 🎯 状态判定：玩家是否已经进入了球体内部（“洞”内）
        boolean isPlayerInside = distanceToTarget <= radius;

        double maxRenderDistance = mc.options.renderDistance().get() * 16.0;
        float currentAlpha = maxAlpha;

        // 4. 如果在球体外部，才执行视距和动态透明度计算
        if (!isPlayerInside) {
            // 如果整个球体都超出了视距，直接不画
            if ((distanceToTarget - radius) > maxRenderDistance) {
                return;
            }

            // 计算动态淡入淡出透明度（边界前 32 格开始淡入）
            double fadeZone = 32.0;
            double startFadeDistance = maxRenderDistance - fadeZone;

            if ((distanceToTarget - radius) > startFadeDistance) {
                double ratio = (maxRenderDistance - (distanceToTarget - radius)) / fadeZone;
                ratio = Math.max(0.0, Math.min(1.0, ratio));
                currentAlpha = (float) (maxAlpha * ratio);
            }

            // 如果极度透明，隐藏渲染以节省 CPU
            if (currentAlpha < 0.001f) return;
        }

        // 5. 矩阵变换偏移
        double relativeX = targetWorldX - cameraPos.x;
        double relativeY = targetWorldY - cameraPos.y;
        double relativeZ = targetWorldZ - cameraPos.z;

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(relativeX, relativeY, relativeZ);

        Matrix4f finalMatrix = poseStack.last().pose();
        var bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer builder = bufferSource.getBuffer(CustomRenderTypes.CUSTOM_SPHERE_TYPE);

        int segments = 200;
        // 6. 渲染球体核心循环
        for (int i = segments / 3; i < segments; i++) {
            double lat0 = Math.PI * (-0.5 + (double) i / segments);
            double lat1 = Math.PI * (-0.5 + (double) (i + 1) / segments);

            double y0 = radius * Math.sin(lat0);
            double y1 = radius * Math.sin(lat1);
            double r0 = radius * Math.cos(lat0);
            double r1 = radius * Math.cos(lat1);

            for (int j = 0; j < segments; j++) {
                double lng0 = 2 * Math.PI * (double) j / segments;
                double lng1 = 2 * Math.PI * (double) (j + 1) / segments;

                double x00 = r0 * Math.cos(lng0); double z00 = r0 * Math.sin(lng0);
                double x10 = r0 * Math.cos(lng1); double z10 = r0 * Math.sin(lng1);
                double x01 = r1 * Math.cos(lng0); double z01 = r1 * Math.sin(lng0);
                double x11 = r1 * Math.cos(lng1); double z11 = r1 * Math.sin(lng1);
                // 🎯 核心判定分流
                if (isPlayerInside) {
                    // 如果玩家在里面，不需要进行任何距离裁剪，直接绘制完整内壁
                    writeVertex(builder, finalMatrix, x00, y0, z00, 0f, 0f, 0f, currentAlpha);
                    writeVertex(builder, finalMatrix, x10, y0, z10, 0f, 0f, 0f, currentAlpha);
                    writeVertex(builder, finalMatrix, x11, y1, z11, 0f, 0f, 0f, currentAlpha);
                    writeVertex(builder, finalMatrix, x01, y1, z01, 0f, 0f, 0f, currentAlpha);
                } else {
                    // 如果玩家在外面，推导世界绝对坐标进行【顶点视距裁剪】
                    Vec3 p00 = new Vec3(targetWorldX + x00, targetWorldY + y0, targetWorldZ + z00);
                    Vec3 p10 = new Vec3(targetWorldX + x10, targetWorldY + y0, targetWorldZ + z10);
                    Vec3 p11 = new Vec3(targetWorldX + x11, targetWorldY + y1, targetWorldZ + z11);
                    Vec3 p01 = new Vec3(targetWorldX + x01, targetWorldY + y1, targetWorldZ + z01);

                    // 4个顶点都在视距内才渲染
                    if (cameraPos.distanceTo(p00) <= maxRenderDistance &&
                            cameraPos.distanceTo(p10) <= maxRenderDistance &&
                            cameraPos.distanceTo(p11) <= maxRenderDistance &&
                            cameraPos.distanceTo(p01) <= maxRenderDistance) {

                        writeVertex(builder, finalMatrix, x00, y0, z00, 0f, 0f, 0f, currentAlpha);
                        writeVertex(builder, finalMatrix, x10, y0, z10, 0f, 0f, 0f, currentAlpha);
                        writeVertex(builder, finalMatrix, x11, y1, z11, 0f, 0f, 0f, currentAlpha);
                        writeVertex(builder, finalMatrix, x01, y1, z01, 0f, 0f, 0f, currentAlpha);
                    }
                }
            }
        }

        bufferSource.endBatch(CustomRenderTypes.CUSTOM_SPHERE_TYPE);
        poseStack.popPose();
    }

    /**
     * 辅助渲染空洞特效
     * @param builder
     * @param matrix
     * @param x
     * @param y
     * @param z
     * @param r
     * @param g
     * @param b
     * @param a
     */
    private static void writeVertex(VertexConsumer builder, Matrix4f matrix, double x, double y, double z, float r, float g, float b, float a) {
        builder.vertex(matrix, (float) x, (float) y, (float) z)
                .color(r, g, b, a)
                .endVertex();
    }
}