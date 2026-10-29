#version 150

// 空洞的菲涅尔光环（紫色主色调 + 红蓝点缀流光）。
//
// 1. 空间锚定：
//    用 IViewRotMat 把相机空间的球面方向还原回世界空间单位向量 worldDir，
//    保证玩家转动视角时光环花纹锚定在空洞球体上，且全球面无极点/经度接缝。
//
// 2. 色彩层次设计（紫为主、红蓝为点缀流光）：
//    - 基底全程保持空洞紫（占比约 65%~75%）；
//    - 利用双层 3D 旋流场的波峰与波谷分别提取独立的"电光蓝流光丝带"与"猩红以太流光丝带"，
//      只在高于各自阈值（ACCENT_THRESHOLD）的波峰处浮现红/蓝点缀，彼此错相追逐、互不发灰。

in vec3 rayPos;

uniform mat3 IViewRotMat;    // 相机→世界旋转矩阵（drawWithShader 自动填充）
uniform float GameTime;      // 原版游戏时间 0.0~1.0（drawWithShader 自动填充）
uniform vec3 HollowCenter;
uniform float HollowRadius;
uniform float FadeNear;      // 到这个距离之前满亮度
uniform float FadeFar;       // 到这个距离完全消失

out vec4 fragColor;

const float PHOTON_SIGMA = 0.012;  // 光子环宽度（占半径的比例）
const float GLOW_SIGMA   = 0.090;  // 外晕向内扩散的宽度
const float PHOTON_GAIN  = 0.95;   // 光子环基础亮度
const float GLOW_GAIN    = 0.34;   // 外晕基础亮度

// 流动速度、空间频率与点缀占比参数（可按喜好微调）
const float FLOW_SPEED       = 0.50;  // 整体流动速度倍率
const float FLOW_SCALE       = 3.00;  // 球面流光丝带的空间尺度（越大丝带越细密）
const float RIPPLE_FREQ      = 28.0;  // 沿径向（视界线向内）的波纹密度
const float ACCENT_THRESHOLD = 0.46;  // 点缀流光触发阈值（0.0~1.0，越大则紫色主调占比越高、红蓝越细）
const float BLUE_STRENGTH    = 0.85;  // 蓝色点缀流光的最大显色强度
const float RED_STRENGTH     = 0.82;  // 红色点缀流光的最大显色强度

// 主色调：空洞紫调色板（深紫 -> 亮紫 -> 淡紫白光子环）
const vec3 PURPLE_DEEP = vec3(0.231, 0.059, 0.510);  // #3B0F82 深紫（靠内基底）
const vec3 PURPLE_MID  = vec3(0.541, 0.169, 0.886);  // #8A2BE2 亮紫（贴近视界线）
const vec3 PURPLE_HOT  = vec3(0.863, 0.667, 1.000);  // #DCAAFF 淡紫白（光子环基底）

// 点缀流光 A：以太电光蓝调色板（深海蓝 -> 电光蓝 -> 青蓝白光子环）
const vec3 BLUE_DEEP   = vec3(0.043, 0.118, 0.451);  // #0B1E73 深海蓝
const vec3 BLUE_MID    = vec3(0.118, 0.510, 1.000);  // #1E82FF 电光蓝
const vec3 BLUE_HOT    = vec3(0.549, 0.918, 1.000);  // #8CEAFF 青蓝白

// 点缀流光 B：高活性猩红调色板（深暗红 -> 猩红霓虹 -> 绯红亮白光子环）
const vec3 RED_DEEP    = vec3(0.380, 0.031, 0.165);  // #61082A 深暗红
const vec3 RED_MID     = vec3(0.922, 0.110, 0.322);  // #EB1C52 猩红霓虹
const vec3 RED_HOT     = vec3(1.000, 0.520, 0.680);  // #FF85AD 绯红亮白

// 3D 连续旋流噪声（基于三维正交正弦干涉 / Gyroid 场，全球面无缝）
float gyroidFlow(vec3 p) {
    return dot(sin(p), cos(p.yzx));
}

void main() {
    float dist = length(rayPos);

    vec3 d = normalize(rayPos);
    float cc = dot(HollowCenter, HollowCenter);
    float t = dot(HollowCenter, d);

    // 只画朝向相机的一侧；用 !(...) 形式，出 NaN 也会被丢掉
    if (!(dist < t)) {
        discard;
    }

    // 归一化碰撞参数：1.0 = 黑球轮廓（视界线）
    float radius = max(HollowRadius, 1.0e-3);
    float b = sqrt(max(cc - t * t, 0.0)) / radius;

    float u = (b - 1.0) / PHOTON_SIGMA;
    float photon = exp(-u * u);

    float w = (b - 1.0) / GLOW_SIGMA;
    float glow = exp(-w * w);

    // 将片元相对于球心的方向还原到世界空间，保证转动视角时流动花纹锚定在球体上
    vec3 worldDir = normalize(IViewRotMat * (rayPos - HollowCenter));

    // GameTime 范围 0~1（对应 1200 秒），乘以 1200 得到连续秒数
    float time = GameTime * 1200.0 * FLOW_SPEED;

    // 第一层：大尺度球面域扭曲（Domain Warping）
    vec3 p1 = worldDir * FLOW_SCALE + vec3(time * 0.45, -time * 0.60, time * 0.35);
    float n1 = gyroidFlow(p1);

    // 第二层：高频逆向旋流与径向内涌波纹
    vec3 warp = vec3(
        sin(p1.y * 1.4 - time * 0.8),
        cos(p1.z * 1.4 + time * 0.7),
        sin(p1.x * 1.4 - time * 0.6)
    ) * 0.65;
    vec3 p2 = worldDir * (FLOW_SCALE * 1.90) + warp - vec3(-time * 0.75, time * 0.95, -time * 0.50);
    float n2 = gyroidFlow(p2 + (1.0 - b) * RIPPLE_FREQ * 0.15);

    // 第三层：错相细丝波场，用于分离红、蓝两条点缀流光通道，避免红蓝同处混成灰紫色
    float radialPhase = (1.0 - b) * RIPPLE_FREQ;
    float waveBlue = sin(n1 * 1.45 + n2 * 0.90 + radialPhase - time * 1.25);
    float waveRed  = sin(n2 * 1.55 - n1 * 1.05 + radialPhase * 0.85 + time * 1.10 + 2.1);

    // 只截取高于 ACCENT_THRESHOLD 的波峰作为点缀流光，其余大部分区域保持 0（即纯正紫色主调）
    float blueAccent = smoothstep(ACCENT_THRESHOLD, 0.96, waveBlue) * BLUE_STRENGTH;
    float redAccent  = smoothstep(ACCENT_THRESHOLD + 0.04, 0.97, waveRed) * RED_STRENGTH;
    // 互斥抑制：蓝色波峰强的地方压低红色，保证红、蓝流光丝带干净分明
    redAccent *= (1.0 - 0.75 * blueAccent);

    // 光子环上的红蓝点缀稍微错开相位，让边缘亮环也有灵动的红蓝流光掠过
    float ringBlue = smoothstep(ACCENT_THRESHOLD, 0.95, cos(n1 * 1.6 - n2 * 1.1 + time * 1.45)) * BLUE_STRENGTH;
    float ringRed  = smoothstep(ACCENT_THRESHOLD + 0.04, 0.96, sin(n2 * 1.7 + n1 * 0.9 - time * 1.30)) * RED_STRENGTH;
    ringRed *= (1.0 - 0.75 * ringBlue);

    // 以紫色为主色调基底，叠加蓝色与红色点缀流光
    vec3 deepCol = PURPLE_DEEP;
    deepCol = mix(deepCol, BLUE_DEEP, blueAccent);
    deepCol = mix(deepCol, RED_DEEP,  redAccent);

    vec3 midCol = PURPLE_MID;
    midCol = mix(midCol, BLUE_MID, mix(blueAccent, ringBlue, 0.35));
    midCol = mix(midCol, RED_MID,  mix(redAccent,  ringRed,  0.35));

    vec3 hotCol = PURPLE_HOT;
    hotCol = mix(hotCol, BLUE_HOT, ringBlue * 0.85);
    hotCol = mix(hotCol, RED_HOT,  ringRed  * 0.85);

    vec3 col = mix(deepCol, midCol, smoothstep(0.0, 1.0, glow));
    // 点缀流光扫过时，在内晕中带出一丝高光流线
    float accentPeak = clamp(blueAccent + redAccent, 0.0, 1.0);
    col = mix(col, hotCol, accentPeak * 0.26 * glow);
    col = mix(col, hotCol, photon);

    // 距离淡出（和黑盘同一组参数）
    float fade = 1.0;
    if (FadeFar > FadeNear) {
        fade = clamp((FadeFar - dist) / (FadeFar - FadeNear), 0.0, 1.0);
    }

    // 紫色基底保持平稳呼吸，红蓝点缀流光掠过时局部亮度轻微跃升，突出"流光点缀"质感
    float baseBreathing = 0.88 + 0.10 * sin(n1 * 1.2 + time * 0.9);
    float flowPulse = baseBreathing + 0.28 * accentPeak;
    float intensity = clamp((PHOTON_GAIN * photon + GLOW_GAIN * glow * flowPulse), 0.0, 1.0) * fade;
    if (intensity < 0.004) {
        discard;
    }
    fragColor = vec4(col, intensity);
}
