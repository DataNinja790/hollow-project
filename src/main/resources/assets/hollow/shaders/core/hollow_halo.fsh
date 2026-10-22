#version 150

// 空洞的紫色菲涅尔光环。
//
// 亮度用解析的碰撞参数，而不是"面法线与视线夹角"：
//
//   d = 相机指向该像素的射线方向（相机在原点）
//   t = 球心在该射线上的投影长度
//   b = 球心到这条射线的距离 / 半径
//
// b == 1.0 正好是黑球的轮廓（视界线），跟网格细分无关，
// 也不会出现"比黑球大一圈的第二层壳"或中间那条缝。
//
// 近侧/远侧的判定不依赖法线：近侧交点在 t 之前、远侧在 t 之后，
// 所以 length(rayPos) < t 就是"朝向相机的这一侧"。
// 洞内视角全部是远侧，自然逐像素被丢掉 —— 里外切换完全发生在像素级，
// 不会出现整块光环突然消失的跳变。
//
// 远处发光强度按距离淡出，和黑色视界盘用同一组 FadeNear/FadeFar。

in vec3 rayPos;

uniform vec3 HollowCenter;
uniform float HollowRadius;
uniform float FadeNear;      // 到这个距离之前满亮度
uniform float FadeFar;       // 到这个距离完全消失

out vec4 fragColor;

const float PHOTON_SIGMA = 0.012;  // 光子环宽度（占半径的比例）
const float GLOW_SIGMA   = 0.090;  // 外晕向内扩散的宽度
const float PHOTON_GAIN  = 0.90;   // 光子环亮度
const float GLOW_GAIN    = 0.30;   // 外晕亮度

const vec3 GLOW_DEEP = vec3(0.231, 0.059, 0.510);  // #3B0F82 深紫（靠内）
const vec3 GLOW_MID  = vec3(0.541, 0.169, 0.886);  // #8A2BE2 亮紫（贴近视界线）
const vec3 RING_HOT  = vec3(0.851, 0.651, 1.000);  // #D9A6FF 淡紫白（光子环）

void main() {
    float dist = length(rayPos);

    vec3 d = normalize(rayPos);
    float cc = dot(HollowCenter, HollowCenter);
    float t = dot(HollowCenter, d);

    // 只画朝向相机的一侧；用 !(...) 形式，出 NaN 也会被丢掉
    if (!(dist < t)) {
        discard;
    }

    // 归一化碰撞参数：1.0 = 黑球轮廓
    float radius = max(HollowRadius, 1.0e-3);
    float b = sqrt(max(cc - t * t, 0.0)) / radius;

    float u = (b - 1.0) / PHOTON_SIGMA;
    float photon = exp(-u * u);

    float w = (b - 1.0) / GLOW_SIGMA;
    float glow = exp(-w * w);

    vec3 col = mix(GLOW_DEEP, GLOW_MID, smoothstep(0.0, 1.0, glow));
    col = mix(col, RING_HOT, photon);

    // 距离淡出（和黑盘同一组参数）
    float fade = 1.0;
    if (FadeFar > FadeNear) {
        fade = clamp((FadeFar - dist) / (FadeFar - FadeNear), 0.0, 1.0);
    }

    // 加色混合（SRC_ALPHA, ONE），alpha 即发光强度
    float intensity = clamp(PHOTON_GAIN * photon + GLOW_GAIN * glow, 0.0, 1.0) * fade;
    if (intensity < 0.004) {
        discard;
    }
    fragColor = vec4(col, intensity);
}
