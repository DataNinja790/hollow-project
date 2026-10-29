#version 150

// 单位 quad（x,y ∈ [-1,1]，z = 0）。顶点完全静态，变换全部由矩阵 uniform 提供：
//
//   RiftTransform = 实体渲染时的 poseStack 矩阵，已经包含
//                   相机视图 × 实体位置 × billboard 朝向（完整正对玩家，含俯仰）
//
// 所以裂隙可以像名牌一样始终正对观察者，而不是只能绕 Y 轴转的竖片。

in vec3 Position;

uniform mat4 ProjMat;
uniform mat4 RiftTransform;
uniform float RiftSize;   // quad 半边长（格）

out vec2 quadUV;

void main() {
    quadUV = Position.xy;
    gl_Position = ProjMat * RiftTransform * vec4(Position.xy * RiftSize, 0.0, 1.0);
}
