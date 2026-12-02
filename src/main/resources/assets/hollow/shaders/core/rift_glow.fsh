#version 150

// 空洞裂隙 —— 辉光层（加色混合，不写深度）。
//
// 四层叠加：
//   1) 局部月牙高光边（模拟 CC Light Sweep）：随轮廓法线产生强弱起伏的四色光边
//   2) 双层外扩蓝紫辉光（Bloom）：紧致亮紫蓝 + 柔和宽紫晕
//   3) 极淡的内部以太暗雾（中心压暗、边缘微现）
//   4) 内外彩色以太气泡（Spark0..7）+ 内部微星尘粒子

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

uniform vec3 ColViolet;
uniform vec3 ColMagenta;
uniform vec3 ColCyan;
uniform vec3 ColWarm;

// 彩色霓虹气泡：xy = 圆心，z = 半径（0 表示不显示），w = 亮度
uniform vec4 Spark0;
uniform vec4 Spark1;
uniform vec4 Spark2;
uniform vec4 Spark3;
uniform vec4 Spark4;
uniform vec4 Spark5;
uniform vec4 Spark6;
uniform vec4 Spark7;

out vec4 fragColor;

// 与 rift_core.fsh 严格一致，消除轮廓重影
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

float field(vec2 p) {
    float d = length(p - Blob0.xy) - Blob0.z;
    d = smin(d, length(p - Blob1.xy) - Blob1.z, SMIN_MAIN);
    d = smin(d, length(p - Blob2.xy) - Blob2.z, SMIN_MAIN);
    d = smin(d, length(p - Blob3.xy) - Blob3.z, SMIN_MAIN);
    d = smin(d, length(p - Blob4.xy) - Blob4.z, SMIN_MAIN);
    d = smin(d, length(p - Blob5.xy) - Blob5.z, SMIN_MAIN);
    d = smin(d, length(p - Blob6.xy) - Blob6.z, SMIN_MAIN);
    d = smin(d, length(p - Blob7.xy) - Blob7.z, SMIN_MAIN);
    d = smin(d, length(p - Blob8.xy) - Blob8.z, SMIN_MAIN);
    d = smin(d, length(p - Blob9.xy) - Blob9.z, SMIN_MAIN);
    d = smin(d, length(p - Blob10.xy) - Blob10.z, SMIN_MAIN);
    d = smin(d, length(p - Blob11.xy) - Blob11.z, SMIN_MAIN);

    float balls = min(length(p - Blob12.xy) - Blob12.z, length(p - Blob13.xy) - Blob13.z);
    balls = min(balls, length(p - Blob14.xy) - Blob14.z);
    balls = min(balls, length(p - Blob15.xy) - Blob15.z);
    balls = min(balls, length(p - Blob16.xy) - Blob16.z);
    balls = min(balls, length(p - Blob17.xy) - Blob17.z);
    return smin(d, balls, SMIN_DRIFT);
}

/** 四色沿相位循环，青/品红/紫为主，暖金作点缀 */
vec3 spectrum(float t) {
    t = fract(t);
    vec3 c = mix(ColViolet, ColMagenta, smoothstep(0.00, 0.32, t));
    c = mix(c, ColCyan, smoothstep(0.28, 0.62, t));
    c = mix(c, ColWarm, smoothstep(0.60, 0.78, t));
    c = mix(c, ColViolet, smoothstep(0.75, 1.00, t));
    return c;
}

/** 单个彩色霓虹气泡：实心透亮核心 + 柔和彩色外晕 */
vec3 neonBubble(vec4 s, vec2 p, int index) {
    if (s.z <= 0.001) {
        return vec3(0.0);
    }
    float dist = length(p - s.xy);
    float core = smoothstep(s.z, s.z * 0.55, dist);
    float innerHot = smoothstep(s.z * 0.65, 0.0, dist) * 0.32;
    float halo = exp(-max(dist - s.z * 0.70, 0.0) / (s.z * 2.2)) * 0.30;

    int m = index % 4;
    vec3 c = (m == 0) ? ColCyan : ((m == 1) ? ColMagenta : ((m == 2) ? ColViolet : ColWarm));
    vec3 centerCol = mix(c, vec3(0.95, 0.96, 1.0), 0.32);
    return (c * (core * 0.85 + halo) + centerCol * innerHot) * s.w;
}

/** 程序化内层/表层细微以太星尘（模拟 AE 的 Inside + More Particles） */
vec3 interiorParticles(vec2 p, float time, float d) {
    if (d > 0.25) {
        return vec3(0.0);
    }
    vec3 sum = vec3(0.0);
    for (int i = 0; i < 12; i++) {
        float seed = float(i) * 17.31 + 3.1;
        float rate = 0.28 + fract(sin(seed) * 437.5) * 0.35;
        float phase = fract(sin(seed + 1.7) * 291.3);
        float age = fract(time * rate + phase);
        float life = pow(sin(3.14159265 * age), 0.8);

        float dir = (i % 2 == 0) ? 0.14 : -0.11;
        float ang = fract(sin(seed + 4.2) * 513.1) * 6.2831855 + time * dir;
        float radDist = 0.12 + fract(sin(seed + 8.9) * 719.7) * 0.36;
        vec2 center = vec2(cos(ang), sin(ang)) * radDist;

        float pr = (0.011 + 0.015 * fract(sin(seed + 2.3) * 197.3)) * life;
        if (pr <= 0.001) {
            continue;
        }
        float dist = length(p - center);
        if (dist > pr * 5.0) {
            continue;
        }
        float core = smoothstep(pr, pr * 0.40, dist);
        float halo = exp(-max(dist - pr * 0.60, 0.0) / (pr * 2.0)) * 0.28;

        int cm = i % 3;
        vec3 col = (cm == 0) ? ColCyan : ((cm == 1) ? ColMagenta : ColViolet);
        sum += col * ((core * 0.85 + halo) * life * 0.78);
    }
    return sum;
}

void main() {
    vec2 p = quadUV;

    // 和黑核严格一致的轻漂移
    p += 0.016 * (vec2(
            vnoise(p * 2.4 + RiftTime * 0.45),
            vnoise(p * 2.4 + 17.3 + RiftTime * 0.45)) - 0.5);

    float d = field(p);
    float aa = max(fwidth(d), 1.0e-4);

    // 用平滑前向差分求 2D 轮廓法线（避免 dFdx/dFdy 的 2x2 块效应）
    const float EPS = 0.004;
    vec2 grad = vec2(field(p + vec2(EPS, 0.0)) - d, field(p + vec2(0.0, EPS)) - d);
    vec2 n = grad / max(length(grad), 1.0e-5);

    // ---- 1) 局部月牙高光边（CC Light Sweep 效果）----
    float sweepAng1 = RiftTime * 0.35 + 0.6;
    float sweepAng2 = -RiftTime * 0.25 + 3.4;
    float light1 = max(0.0, dot(n, vec2(cos(sweepAng1), sin(sweepAng1))));
    float light2 = max(0.0, dot(n, vec2(cos(sweepAng2), sin(sweepAng2))));
    float sweep = 0.40 + 0.72 * pow(light1, 2.2) + 0.50 * pow(light2, 2.5);

    float rimW = (d < 0.0) ? (0.010 + aa * 1.4) : (0.017 + aa * 2.2);
    float rim = exp(-abs(d) / rimW);
    if (d < 0.0) {
        rim *= 0.45;
    }
    float photon = pow(rim, 1.15) * 0.98 * sweep;

    float phase = atan(p.y, p.x) * 0.15915494
            + 0.11 * vnoise(p * 2.0 + RiftTime * 0.14)
            + RiftTime * 0.05;
    vec3 rimCol = vec3(
            spectrum(phase + 0.030).r,
            spectrum(phase).g,
            spectrum(phase - 0.042).b);

    vec3 rgb = rimCol * photon;

    // 扫光峰值处的细月牙高光
    float specRim = exp(-abs(d) / (aa * 1.8 + 0.0045)) * pow(max(light1, light2), 4.0) * 0.48;
    rgb += mix(rimCol, vec3(0.92, 0.94, 1.0), 0.48) * specRim;

    // ---- 2) 双层外扩蓝紫辉光（Bloom）----
    float outMask = smoothstep(-aa * 1.5, aa * 2.5, d);
    float tightBloom = exp(-max(d, 0.0) / 0.065) * 0.34 * outMask;
    float wideBloom = exp(-max(d, 0.0) / 0.22) * 0.16 * outMask;
    rgb += vec3(0.44, 0.24, 0.96) * tightBloom;
    rgb += vec3(0.32, 0.18, 0.82) * wideBloom;

    // ---- 3) 内部极淡以太暗雾（中心压暗、仅在中外圈若隐若现）----
    if (d < 0.0) {
        float wisp = smoothstep(0.58, 0.90, fbm(p * 4.2 + vec2(-RiftTime * 0.20, RiftTime * 0.16)));
        float coreMask = smoothstep(0.0, -0.06, d) * smoothstep(0.08, 0.36, length(p));
        rgb += vec3(0.22, 0.12, 0.48) * (wisp * 0.10 * coreMask);
    }

    // ---- 4) 内外彩色霓虹气泡 + 内部微星尘 ----
    rgb += neonBubble(Spark0, p, 0);
    rgb += neonBubble(Spark1, p, 1);
    rgb += neonBubble(Spark2, p, 2);
    rgb += neonBubble(Spark3, p, 3);
    rgb += neonBubble(Spark4, p, 4);
    rgb += neonBubble(Spark5, p, 5);
    rgb += neonBubble(Spark6, p, 6);
    rgb += neonBubble(Spark7, p, 7);
    rgb += interiorParticles(p, RiftTime, d);

    fragColor = vec4(rgb, 1.0);
}
