package com.zhousproudphoenix.hollow.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;

/**
 * 空洞的静态网格。
 *
 * <p>VBO 里存的是"半径 1、球心在原点"的单位球，实际半径和球心交给顶点着色器的 uniform，
 * 所以：
 * <ul>
 *   <li>几何只在第一次绘制时上传一次，之后每帧 CPU 不写任何顶点；</li>
 *   <li>空洞半径变化完全不需要重传；</li>
 *   <li>黑色视界盘和紫色光环共用这同一份 VBO（几何本来就是同一个球）。</li>
 * </ul>
 *
 * <p>代价是逐 quad 的视距裁剪没了 —— 整个球永远提交给 GPU，由视锥裁剪兜底。
 */
public final class HollowMesh {

    /** 经/纬细分数。96 段时轮廓偏差约 0.1 格（半径 200 时），肉眼不可见。 */
    public static final int SEGMENTS = 96;

    private static VertexBuffer buffer;

    /** 空洞裂隙用的单位 quad（x,y ∈ [-1,1]，z = 0） */
    private static VertexBuffer quadBuffer;

    private HollowMesh() {
    }

    /**
     * 用给定 RenderType 的状态绘制整个球。
     *
     * <p>必须在渲染线程调用。注意 uniform 要在调用这个方法之前设好：
     * {@code drawWithShader} 内部会先 apply 着色器再 draw。
     */
    public static void draw(RenderType renderType, ShaderInstance shader) {
        if (buffer == null) {
            buffer = build();
        }

        renderType.setupRenderState();
        buffer.bind();
        // modelview 显式传单位矩阵：我们的顶点在写进 VBO 时已经是"相机空间"坐标，
        // 而 RenderSystem 当前缓存的 modelview 取决于上一个渲染阶段（区块层、实体会压入
        // 自己的变换），照抄它会让空洞摆错位。投影矩阵照抄当前的。
        buffer.drawWithShader(new Matrix4f(),
                new Matrix4f(RenderSystem.getProjectionMatrix()), shader);
        VertexBuffer.unbind();
        renderType.clearRenderState();
    }

    /**
     * 画一个单位 quad（x,y ∈ [-1,1]，z = 0）。
     *
     * <p>billboard 的展开在顶点着色器里做：顶点本身完全静态，位置/朝向/大小全走 uniform。
     * modelview 依旧显式传单位矩阵，理由同 {@link #draw}。
     */
    public static void drawQuad(RenderType renderType, ShaderInstance shader) {
        if (quadBuffer == null) {
            quadBuffer = buildQuad();
        }

        renderType.setupRenderState();
        quadBuffer.bind();
        quadBuffer.drawWithShader(new Matrix4f(),
                new Matrix4f(RenderSystem.getProjectionMatrix()), shader);
        VertexBuffer.unbind();
        renderType.clearRenderState();
    }

    private static VertexBuffer buildQuad() {
        BufferBuilder builder = new BufferBuilder(64);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        vertex(builder, -1.0D, -1.0D, 0.0D);
        vertex(builder, 1.0D, -1.0D, 0.0D);
        vertex(builder, 1.0D, 1.0D, 0.0D);
        vertex(builder, -1.0D, 1.0D, 0.0D);

        VertexBuffer vertexBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        vertexBuffer.bind();
        vertexBuffer.upload(builder.end());
        VertexBuffer.unbind();
        return vertexBuffer;
    }

    private static VertexBuffer build() {
        // 完整球面（纬度 -90°~+90°）。早先只画到 -30°，底部 30% 是空的：
        // 站在空洞外面沿边缘往下看会直接看进那个开口，洞就"消失"并留下一条硬边。
        int bands = SEGMENTS;
        int quads = bands * SEGMENTS;

        BufferBuilder builder = new BufferBuilder(Math.max(quads * 4 * 12, 4096));
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

        // 单位球：y = sin(lat)，截面半径 = cos(lat)
        for (int i = 0; i < SEGMENTS; i++) {
            double lat0 = Math.PI * (-0.5D + (double) i / SEGMENTS);
            double lat1 = Math.PI * (-0.5D + (double) (i + 1) / SEGMENTS);

            double y0 = Math.sin(lat0);
            double y1 = Math.sin(lat1);
            double r0 = Math.cos(lat0);
            double r1 = Math.cos(lat1);

            for (int j = 0; j < SEGMENTS; j++) {
                double lng0 = 2.0D * Math.PI * (double) j / SEGMENTS;
                double lng1 = 2.0D * Math.PI * (double) (j + 1) / SEGMENTS;

                double c0 = Math.cos(lng0);
                double s0 = Math.sin(lng0);
                double c1 = Math.cos(lng1);
                double s1 = Math.sin(lng1);

                vertex(builder, r0 * c0, y0, r0 * s0);
                vertex(builder, r0 * c1, y0, r0 * s1);
                vertex(builder, r1 * c1, y1, r1 * s1);
                vertex(builder, r1 * c0, y1, r1 * s0);
            }
        }

        VertexBuffer vertexBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        // 必须先 bind()：upload() 只绑 GL_ARRAY_BUFFER，属性指针会被写进"当时绑定的那个 VAO"，
        // 不先绑自己的 VAO 就会把属性数组配到别的 VAO 上（原版 LevelRenderer 建天空盘也是这个顺序）
        vertexBuffer.bind();
        vertexBuffer.upload(builder.end());
        VertexBuffer.unbind();
        return vertexBuffer;
    }

    private static void vertex(BufferBuilder builder, double x, double y, double z) {
        builder.vertex((float) x, (float) y, (float) z).endVertex();
    }
}
