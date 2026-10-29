#version 150

// 单位 quad（x,y ∈ [-1,1]，z = 0）。顶点完全静态，朝向和位置全部由 uniform 决定：
//
//   camPos = RiftCenter + RiftRight * (x * size) + RiftUp * (y * size)
//
// 这样就得到了"竖直轴锁定的 billboard"：始终正面朝向玩家，但"上"永远是世界的上，
// 玩家抬头低头时不会跟着一起转（否则会像贴在镜头上的 HUD）。

in vec3 Position;

// 顶点已经是相机空间坐标，只差投影；modelview 传的是单位矩阵，不需要乘
uniform mat4 ProjMat;

uniform vec3 RiftCenter;   // 相机空间里的中心
uniform vec3 RiftRight;    // 相机空间里的世界右向（水平）
uniform vec3 RiftUp;       // 相机空间里的世界上向
uniform float RiftSize;    // quad 半边长（格）

out vec2 quadUV;

void main() {
    quadUV = Position.xy;
    vec3 camPos = RiftCenter
            + RiftRight * (Position.x * RiftSize)
            + RiftUp * (Position.y * RiftSize);
    gl_Position = ProjMat * vec4(camPos, 1.0);
}
