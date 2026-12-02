#version 150

// 空洞裂隙 —— 黑核。
//
// 三层球簇融合成一团沸腾的暗物质：
//   - Blob0：中心大核
//   - Blob1~5：大尺寸主体球（大小错落，打破正圆感）
//   - Blob6~11：中等尺寸边缘沸腾球（周期性鼓出/收回）
//   - Blob12~17：飘离的小黑球（刚脱离时带轻微液滴粘连）
//
// 内部不再是纯死黑，而是深紫黑基底 + FBM 分形暗纹 + 边缘内紫渐变（中心更深沉）。

in vec2 quadUV;

uniform float RiftTime;

uniform vec4 Blob0;
uniform vec4 Blob1;
uniform vec4 Blob2;
uniform vec4 Blob3;
uniform vec4 Blob4;
uniform vec4 Blob5;
uniform vec4 Blob6;
uniform vec4 Blob7;
uniform vec4 Blob8;
uniform vec4 Blob9;
uniform vec4 Blob10;
uniform vec4 Blob11;
uniform vec4 Blob12;
uniform vec4 Blob13;
uniform vec4 Blob14;
uniform vec4 Blob15;
uniform vec4 Blob16;
uniform vec4 Blob17;

out vec4 fragColor;

// 与 rift_glow.fsh 严格一致，消除轮廓重影
const float SMIN_MAIN = 0.055;
const float SMIN_DRIFT = 0.024;

float smin(float a, float b, float k) {
    float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);
    return mix(b, a, h) - k * h * (1.0 - h);
}

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float vnoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash21(i);
    float b = hash21(i + vec2(1.0, 0.0));
    float c = hash21(i + vec2(0.0, 1.0));
    float d = hash21(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 3; i++) {
        v += amp * vnoise(p);
        p = vec2(p.x * 1.92 - p.y * 0.65 + 13.7,
                 p.x * 0.65 + p.y * 1.92 + 29.1);
        amp *= 0.5;
    }
    return v;
}

void evalField(vec2 p, out float dOut, out float secondMinOut) {
    float d = length(p - Blob0.xy) - Blob0.z;
    float sec = 10.0;

    float di;
    di = length(p - Blob1.xy) - Blob1.z;  if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);
    di = length(p - Blob2.xy) - Blob2.z;  if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);
    di = length(p - Blob3.xy) - Blob3.z;  if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);
    di = length(p - Blob4.xy) - Blob4.z;  if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);
    di = length(p - Blob5.xy) - Blob5.z;  if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);
    di = length(p - Blob6.xy) - Blob6.z;  if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);
    di = length(p - Blob7.xy) - Blob7.z;  if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);
    di = length(p - Blob8.xy) - Blob8.z;  if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);
    di = length(p - Blob9.xy) - Blob9.z;  if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);
    di = length(p - Blob10.xy) - Blob10.z; if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);
    di = length(p - Blob11.xy) - Blob11.z; if (di < sec && di > d) sec = di; d = smin(d, di, SMIN_MAIN);

    float balls = min(length(p - Blob12.xy) - Blob12.z, length(p - Blob13.xy) - Blob13.z);
    balls = min(balls, length(p - Blob14.xy) - Blob14.z);
    balls = min(balls, length(p - Blob15.xy) - Blob15.z);
    balls = min(balls, length(p - Blob16.xy) - Blob16.z);
    balls = min(balls, length(p - Blob17.xy) - Blob17.z);

    dOut = smin(d, balls, SMIN_DRIFT);
    secondMinOut = sec;
}

void main() {
    vec2 p = quadUV;

    // 极轻的流体漂移，保留每个球体圆润饱满的液泡质感
    p += 0.016 * (vec2(
            vnoise(p * 2.4 + RiftTime * 0.45),
            vnoise(p * 2.4 + 17.3 + RiftTime * 0.45)) - 0.5);

    float d;
    float secondMin;
    evalField(p, d, secondMin);

    float aa = max(fwidth(d), 1.0e-4);
    float alpha = 1.0 - smoothstep(-aa * 0.75, aa * 0.75, d);
    if (alpha < 0.004) {
        discard;
    }

    // 内部 FBM 分形暗纹（Soft Light 质感）
    float f1 = fbm(p * 3.8 + vec2(RiftTime * 0.22, -RiftTime * 0.18));
    float f2 = fbm(p * 6.5 + vec2(-RiftTime * 0.30 + 5.2, RiftTime * 0.25));
    float nebula = smoothstep(0.30, 0.86, f1 * 0.65 + f2 * 0.35);

    // 靠边缘的微弱暗紫体积过渡 & 球体交叠层次；中心压得更深沉
    float innerEdge = exp(-max(-d, 0.0) / 0.085);
    float centerDepth = smoothstep(0.02, 0.32, length(p));
    float overlapGlow = smoothstep(0.075, 0.0, abs(secondMin - d)) * 0.26 * (0.35 + 0.65 * centerDepth);

    vec3 coreCol = vec3(0.018, 0.010, 0.038);
    coreCol += vec3(0.052, 0.024, 0.125) * (nebula * (0.28 + 0.42 * centerDepth));
    coreCol += vec3(0.095, 0.052, 0.215) * (innerEdge * 0.48 + overlapGlow * 0.24);

    fragColor = vec4(coreCol, alpha);
}
