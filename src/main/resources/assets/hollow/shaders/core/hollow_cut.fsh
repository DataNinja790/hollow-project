#version 150

// 只在"空洞内壁被远裁面裁掉"的地方补一块纯黑切面。
//
// 几何是相机中心、半径 0.98×远裁面的黑球（每个像素深度都等于半径，
// 所以永远不会被远裁面切到）。这个着色器负责把范围收窄到真正需要补的像素：
//
//   1) 这条视线必须穿过空洞（disc >= 0）；
//   2) 空洞在这条视线上的背面交点必须在相机前方（backHit > 0）；
//   3) 背面交点距离必须超过远裁面 —— 否则内壁本身画得出来，不需要补。
//
// 于是切面只出现在"空洞轮廓内、且被裁掉"的那部分，
// 轮廓外的天空、月亮、远山完全不受影响。

in vec3 rayPos;

uniform vec3 SphereCenter;   // 空洞的相机空间球心（注意不是切面自己的球心）
uniform float SphereRadius;  // 空洞半径
uniform float HollowFar;     // 远裁面距离（GameRenderer.getDepthFar()）

out vec4 fragColor;

void main() {
    vec3 d = normalize(rayPos);
    vec3 c = SphereCenter;
    float r = max(SphereRadius, 1.0e-3);

    float t = dot(c, d);
    float disc = t * t - (dot(c, c) - r * r);
    float backHit = t + sqrt(max(disc, 0.0));

    if (disc < 0.0 || backHit <= 0.0 || backHit <= HollowFar) {
        discard;
    }

    fragColor = vec4(0.0, 0.0, 0.0, 1.0);
}
