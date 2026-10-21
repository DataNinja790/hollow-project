#version 150

// 静态 VBO 用的共享顶点着色器（黑盘和光环共用）。
//
// VBO 里存的是"半径 1、球心在原点"的单位球，实际半径和球心都由 uniform 提供 ——
// 所以空洞半径从 100 改到 300 都不需要重传 VBO，CPU 每帧也不再写任何顶点。
//
// 注意顶点还要按"世界→相机"旋转一次：否则网格的经纬线是钉在相机轴上的，
// 转动视角时三角面会在球面上滑动，轮廓的多边形锯齿会跟着爬（看起来就是抖动）。

in vec3 Position;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 IViewRotMat;    // 相机→世界（drawWithShader 每帧自动填）
uniform vec3 HollowCenter;   // 相机空间球心
uniform float HollowRadius;

out vec3 rayPos;

void main() {
    // IViewRotMat 是"相机→世界"，转置得到"世界→相机"，
    // 让单位球的经纬线锚定在世界坐标上，而不是跟着相机转。
    mat3 toCamera = transpose(IViewRotMat);
    vec3 camPos = toCamera * (Position * HollowRadius) + HollowCenter;

    gl_Position = ProjMat * ModelViewMat * vec4(camPos, 1.0);

    // 片元着色器要在"相机在原点"的空间里解射线，所以传未过 ModelViewMat 的坐标
    rayPos = camPos;
}
