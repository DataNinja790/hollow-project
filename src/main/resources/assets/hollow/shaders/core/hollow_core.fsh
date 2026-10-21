#version 150

// 黑色视界盘。几何是同一个单位球，半径和球心来自 uniform。

uniform float HollowAlpha;  // 最大不透明度
uniform float HollowFade;   // 视距淡出

out vec4 fragColor;

void main() {
    fragColor = vec4(0.0, 0.0, 0.0, clamp(HollowAlpha * HollowFade, 0.0, 1.0));
}
