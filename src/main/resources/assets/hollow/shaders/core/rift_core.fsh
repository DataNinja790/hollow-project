#version 150

// 空洞裂隙 —— 黑核。
//
// 主体是一团"融球"：10 个圆用 smooth-min 融合（轮廓上会鼓出一个个圆弧、
// 球与球之间长出浅浅的连接颈），再加上 8 个脱离主体、向外飘的独立小黑球。
//
// 形状完全在片元里算：quad 只有 4 个顶点，CPU 每帧只更新 16 个 vec4 的圆参数。

in vec2 quadUV;

uniform float RiftTime;

// 0：中心球
// 1~9：环绕的 9 个球（与中心一起构成 12 个主体融球）
// 10~17：飘离的黑色小球（半径各不相同）（独立，不参与融合）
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

// 融合软硬：相对球半径（0.14~0.24）来说，0.07 只会轻微粘连 ——
// 太大（比如 0.22）会把所有球糊成一个圆，看不出"融球"的花瓣轮廓。
const float SMIN_K = 0.06;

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

/** 整团的距离场（负值在内部） */
float field(vec2 p) {
    float d = length(p - Blob0.xy) - Blob0.z;
    d = smin(d, length(p - Blob1.xy) - Blob1.z, SMIN_K);
    d = smin(d, length(p - Blob2.xy) - Blob2.z, SMIN_K);
    d = smin(d, length(p - Blob3.xy) - Blob3.z, SMIN_K);
    d = smin(d, length(p - Blob4.xy) - Blob4.z, SMIN_K);
    d = smin(d, length(p - Blob5.xy) - Blob5.z, SMIN_K);
    d = smin(d, length(p - Blob6.xy) - Blob6.z, SMIN_K);
    d = smin(d, length(p - Blob7.xy) - Blob7.z, SMIN_K);
    d = smin(d, length(p - Blob8.xy) - Blob8.z, SMIN_K);
    d = smin(d, length(p - Blob9.xy) - Blob9.z, SMIN_K);
    d = smin(d, length(p - Blob9.xy) - Blob9.z, SMIN_K);

    // 飘离的小黑球是独立圆，只取并集、不融合
    float balls = min(length(p - Blob10.xy) - Blob10.z, length(p - Blob11.xy) - Blob11.z);
    balls = min(balls, length(p - Blob12.xy) - Blob12.z);
    balls = min(balls, length(p - Blob13.xy) - Blob13.z);
    balls = min(balls, length(p - Blob14.xy) - Blob14.z);
    balls = min(balls, length(p - Blob15.xy) - Blob15.z);
    balls = min(balls, length(p - Blob16.xy) - Blob16.z);
    balls = min(balls, length(p - Blob17.xy) - Blob17.z);
    return min(d, balls);
}

void main() {
    vec2 p = quadUV;

    // 蠕动：先扭曲采样点，再求距离场 —— 表面就会像流体一样起伏
    p += 0.055 * vec2(
            vnoise(p * 2.6 + RiftTime * 0.55),
            vnoise(p * 2.6 + 17.3 + RiftTime * 0.55)) - 0.0275;

    float d = field(p);

    // 用屏幕空间导数做抗锯齿：不管离多远边缘都是干净的
    float aa = max(fwidth(d), 1.0e-4);
    float alpha = 1.0 - smoothstep(-aa * 0.6, aa * 0.6, d);
    if (alpha < 0.004) {
        discard;
    }
    fragColor = vec4(0.0, 0.0, 0.0, alpha);
}
