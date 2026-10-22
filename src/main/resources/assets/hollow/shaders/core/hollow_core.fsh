#version 150

// 黑色视界盘。
//
// 不透明度按"该片元到相机的距离"变化：
//   近处（dist <= FadeNear）  → HollowAlpha，完全不透明
//   过渡带（FadeNear~FadeFar）→ 线性降到 0
//   远处（dist >= FadeFar）   → 0，完全消失
//
// alpha 混合的极限就是背景本身，所以远处淡到看不见时不会有硬切边；
// 而近处是 alpha = 1，永远是一块实的黑。

in vec3 rayPos;

uniform float HollowAlpha;   // 近处的不透明度
uniform float FadeNear;      // 到这个距离之前都满不透明
uniform float FadeFar;       // 到这个距离完全透明

out vec4 fragColor;

void main() {
    float alpha = clamp(HollowAlpha, 0.0, 1.0);
    if (FadeFar > FadeNear) {
        alpha *= clamp((FadeFar - length(rayPos)) / (FadeFar - FadeNear), 0.0, 1.0);
    }
    // 淡到几乎看不见就直接丢弃：省填充，也避免半透明像素写深度挡住后面的东西
    if (alpha < 0.004) {
        discard;
    }
    fragColor = vec4(0.0, 0.0, 0.0, alpha);
}
