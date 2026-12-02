# Gitee 提交内容

## 方案一：合并单次提交（推荐直接复制）

### Commit 标题
```text
fix(bolt/rift): 修复改装重矢插墙朝向与模型格式，重做空洞裂隙着色器与门态尺寸
```

### Commit 正文（详细说明）
```text
- 改装重矢（ModifiedHeavyBolt）：
  - 更新 modified_heavy_bolt.geo.json 为 Z 轴朝向模型，修正 format_version 为 1.12.0 并归零骨骼 pivot
  - 更新 modified_heavy_bolt.json 物品展示位姿
  - 修正 ModifiedHeavyBoltRenderer 旋转逻辑与注释，统一使用 entity 参数，修复箭矢射出后横贴墙面的问题
  - 移除 ModifiedHeavyBoltModel 未使用的导入

- 空洞裂隙与引导裂隙（HollowRift / HollowFissureLeading）：
  - 将门态半径 PORTAL_RADIUS 从 0.9F 调整为 1.8F，并重写 HollowFissureLeadingEntity#getBoundingBoxForCulling 避免视锥剔除
  - 优化 HollowRiftRenderer 与 HollowFissureLeadingRenderer 的融球分层结构、抬升高度及辉光配色
  - 升级 rift_core.fsh 与 rift_glow.fsh 着色器效果（月牙扫光高光边、双层外扩辉光、内部暗雾与霓虹气泡微星尘）
```

---

## 方案二：按模块拆分为两次提交

### 1. 改装重矢修复
```text
fix(crossbow): 修复改装重矢模型朝向与渲染旋转，更新物品展示位姿

- 将 modified_heavy_bolt.geo.json 调整为 Z 轴模型，修正 format_version 为 1.12.0 且 pivot 归零
- 同步更新 modified_heavy_bolt.json 物品各视角显示参数
- 修正 ModifiedHeavyBoltRenderer#applyRotations 注释与形参引用，清理 ModifiedHeavyBoltModel 无用导入
```

### 2. 空洞裂隙渲染与尺寸优化
```text
feat(rift): 扩大裂隙门态尺寸并重做裂隙核心与辉光着色器

- 将 HollowRiftConfig / HollowFissureLeadingConfig 的 PORTAL_RADIUS 提升至 1.8F
- 为 HollowFissureLeadingEntity 扩展视锥剔除包围盒，防止扩大后闪烁消失
- 重构裂隙渲染器融球分层与抬升逻辑，升级 rift_core.fsh / rift_glow.fsh 扫光、双层辉光与星尘效果
```

---

## 涉及变更文件清单

- `src/main/java/com/zhousproudphoenix/hollow/client/model/ModifiedHeavyBoltModel.java`
- `src/main/java/com/zhousproudphoenix/hollow/client/renderer/ModifiedHeavyBoltRenderer.java`
- `src/main/resources/assets/hollow/geo/modified_heavy_bolt.geo.json`
- `src/main/resources/assets/hollow/models/item/modified_heavy_bolt.json`
- `src/main/java/com/zhousproudphoenix/hollow/client/renderer/HollowFissureLeadingRenderer.java`
- `src/main/java/com/zhousproudphoenix/hollow/client/renderer/HollowRiftRenderer.java`
- `src/main/java/com/zhousproudphoenix/hollow/common/entity/misc/hollowfissureleading/HollowFissureLeadingConfig.java`
- `src/main/java/com/zhousproudphoenix/hollow/common/entity/misc/hollowfissureleading/HollowFissureLeadingEntity.java`
- `src/main/java/com/zhousproudphoenix/hollow/common/entity/misc/hollowrift/HollowRiftConfig.java`
- `src/main/resources/assets/hollow/shaders/core/rift_core.fsh`
- `src/main/resources/assets/hollow/shaders/core/rift_glow.fsh`
