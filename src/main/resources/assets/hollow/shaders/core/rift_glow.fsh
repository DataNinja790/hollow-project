#version 150

// 空洞裂隙 —— 辉光层（加色混合，不写深度）。
//
// 三层叠在一起：
//   1) 视界锐线：贴着轮廓的 1~2px 亮线，四色沿边缘缓慢流转（色散 = RGB 三通道相位错位）
//   2) 外扩暗紫雾：只在轮廓外侧
//   3) 彩色实心小圆：紫罗兰 / 暖黄交替，从 0 胀开再缩回 0（不着火、不留残影）
//
// 色散去白：三通道错位采样后减掉白色分量，保证至少一个通道为 0 —— 边缘永远不会出白点。

in vec2 quadUV;

uniform float RiftTime;

// 0：中心球，1~11：环绕球，12~15：飘离黑球（和 rift_core 完全一致，保证形状重合）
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

// 四色
uniform vec3 ColViolet;
uniform vec3 ColMagenta;
uniform vec3 ColCyan;
uniform vec3 ColWarm;

// 彩色实心小圆：xy = 圆心，z = 半径（0 表示不显示），w = 亮度（只出现在外圈）
uniform vec4 Spark0;
uniform vec4 Spark1;
uniform vec4 Spark2;
uniform vec4 Spark3;
uniform vec4 Spark4;
uniform vec4 Spark5;
uniform vec4 Spark6;
uniform vec4 Spark7;

out vec4 fragColor;

const float SMIN_K = 0.05;

const float RIM_GAIN = 1.30;     // 视界线亮度
const float HAZE_GAIN = 0.060;   // 外扩紫雾强度
const float HAZE_WIDTH = 0.22;   // 外扩紫雾宽度（uv）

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

    float balls = min(length(p - Blob10.xy) - Blob10.z, length(p - Blob11.xy) - Blob11.z);
    balls = min(balls, length(p - Blob12.xy) - Blob12.z);
    balls = min(balls, length(p - Blob13.xy) - Blob13.z);
    balls = min(balls, length(p - Blob14.xy) - Blob14.z);
    balls = min(balls, length(p - Blob15.xy) - Blob15.z);
    balls = min(balls, length(p - Blob16.xy) - Blob16.z);
    balls = min(balls, length(p - Blob17.xy) - Blob17.z);
    return min(d, balls);
}

/** 四色沿相位循环，段与段之间留 20% 重叠，避免出现硬色带 */
vec3 spectrum(float t) {
    t = fract(t);
    vec3 c = mix(ColViolet, ColMagenta, smoothstep(0.00, 0.30, t));
    c = mix(c, ColCyan, smoothstep(0.26, 0.56, t));
    c = mix(c, ColWarm, smoothstep(0.52, 0.82, t));
    c = mix(c, ColViolet, smoothstep(0.78, 1.00, t));
    return c;
}

/** 一个彩色实心小圆：实心盘 + 柔外晕 */
vec3 spark(vec4 s, vec2 p, vec3 colA, vec3 colB, int index) {
    if (s.z <= 0.0) {
        return vec3(0.0);
    }
    float dist = length(p - s.xy);
    float core = smoothstep(s.z, s.z * 0.55, dist);
    float halo = exp(-max(dist - s.z, 0.0) / (s.z * 1.8)) * 0.30;
    vec3 c = (index % 2 == 0) ? colA : colB;
    return c * (core + halo) * s.w;
}

void main() {
    vec2 p = quadUV;

    // 和黑核同一份扭曲，保证辉光形状与黑核严格重合
    p += 0.055 * vec2(
            vnoise(p * 2.6 + RiftTime * 0.55),
            vnoise(p * 2.6 + 17.3 + RiftTime * 0.55)) - 0.0275;

    float d = field(p);
    float aa = max(fwidth(d), 1.0e-4);

    // ---- 1) 视界锐线 ----
    // 必须用 abs(d)：早先用 max(d,0) / max(-d,0) 会导致"另一侧恒为 0 → exp(0)=1"，
    // 于是整个内部和外部都被点亮，变成整片四色。
    float rimWidth = (d < 0.0) ? (aa * 1.3) : (aa * 2.0);
    float rim = exp(-abs(d) / rimWidth);
    if (d < 0.0) {
        rim *= 0.35;   // 内侧只留一点，让线"贴"在轮廓上而不是浮在外面
    }
    float photon = pow(rim, 1.35) * RIM_GAIN;

    // ---- 2) 色散：相位由物体局部角度 + 缓慢流转决定 ----
    float phase = atan(p.y, p.x) * 0.15915494;
    phase += 0.075 * vnoise(p * 2.2 + RiftTime * 0.12);
    phase += RiftTime * 0.045;   // 四色沿边缘缓慢流转

    vec3 col;
    col.r = spectrum(phase + 0.035).r;
    col.g = spectrum(phase).g;
    col.b = spectrum(phase - 0.050).b;

    // 色散去白：减掉三通道共有的白色分量 → 至少一个通道恒为 0，绝不会出白点
    float whiteness = min(min(col.r, col.g), col.b);
    col = max(col - whiteness, 0.0);

    vec3 rgb = col * photon;

    // ---- 3) 外扩暗紫雾：只在轮廓外侧 ----
    float hazeMask = smoothstep(-aa * 2.0, aa * 2.0, d);   // 内部为 0，外部为 1
    float haze = exp(-max(d, 0.0) / HAZE_WIDTH) * HAZE_GAIN * hazeMask;
    rgb += vec3(0.42, 0.16, 0.85) * haze;

    // ---- 4) 彩色实心小圆（只有紫罗兰和暖黄两色，不跟边缘联动）----
    rgb += spark(Spark0, p, ColViolet, ColWarm, 0);
    rgb += spark(Spark1, p, ColViolet, ColWarm, 1);
    rgb += spark(Spark2, p, ColViolet, ColWarm, 2);
    rgb += spark(Spark3, p, ColViolet, ColWarm, 3);
    rgb += spark(Spark4, p, ColViolet, ColWarm, 4);
    rgb += spark(Spark5, p, ColViolet, ColWarm, 5);
    rgb += spark(Spark6, p, ColViolet, ColWarm, 6);
    rgb += spark(Spark7, p, ColViolet, ColWarm, 7);

    fragColor = vec4(rgb, 1.0);
}
