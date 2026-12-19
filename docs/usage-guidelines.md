# 使用规范（Usage Guidelines）

本页把两条已被广泛采用的规范映射到 Compose Glass 的 API 上。它们不是我们自创的规则，来源见每节末尾。

## 1. 放置规则（来自 Apple HIG · Liquid Glass）

- **玻璃是功能层，不是内容层**：用于悬浮控件、导航（tab bar、工具栏、弹层），不要用来承载大段正文或列表内容本身。
- **少用**：只给最重要的交互/导航元素加玻璃，避免满屏玻璃抢走内容焦点。
- **两种变体**：
  - `Regular`（默认）：模糊 + 光度自适应，保证文字可读；大多数场景用它。对应本库 `GlassStyle.Regular` / `Thick` / `Thin`（带背景模糊与染色）。
  - `Clear`：高透明、优先展示背景；**只用于媒体/图片等丰富背景之上**，且亮背景上应加约 35% 的暗化层；文字要多、要粗。对应本库 `GlassStyle.Clear`（建议自行在玻璃下方加暗化层）。
- **不要玻璃叠玻璃**：上层元素用普通填充/文字色，不要再挂玻璃（本库在两层时上层应使用 `Thick` 并加不透明度）。
- **尊重系统无障碍**：用户开启「降低透明度 / 增强对比度」时，应退化到不透明或高对比表面——本库用 `forceFallback = true` 或直接换成实色表面。
- 参考：<https://developer.apple.com/design/human-interface-guidelines/materials>、WWDC25 *Meet Liquid Glass*。

## 2. 海盐玻璃材质规则（来自 Tideglass Standard）

- **叠放预算**：最多两层玻璃叠加，**上层必须是 Thick**；每屏实时模糊不超过约 6 个；**列表项、气泡、滚动容器内的元素不要加背景模糊**；颗粒只用在较大的表面（≥ 96dp）。
- **静止**：海盐玻璃不随手指挤压/晃动、不做循环动画；`rim` 是 1px 静止亮边（本库在覆盖层绘制中固定为静止描边）。
- **按用途选样式**：
  - 文字/阅读表面 → `GlassStyle.Reference` / `Regular` / `Thick`（保证对比度：正文 4.5:1，大字/UI 3:1）
  - 小悬浮图标控件 → `GlassStyle.Thin`（只放图标，不放长文字）
  - 媒体背景上的通透层 → `GlassStyle.Clear`（按上节加暗化）
  - 磨圆海玻璃感 → `GlassStyle.Reference` / `Tumbled` / `Quiet`（`tumble > 0`，带 seeded 不规则轮廓；此时自动跳过折射）
- 执行对照：

| Tideglass 规则 | 本库对应 |
|---|---|
| 最多两层叠加、上层 Thick | 两层场景上层用 `GlassStyle.Thick` |
| 每屏 ≤ 6 个 live blur | 控制 `Modifier.seaGlass` 数量与 `frostRadius` |
| 列表项/滚动内容内不模糊 | 小控件 `compactSurface()` 默认不采样 backdrop、不模糊；大面板才用 `cardSurface()` 模糊 |
| 颗粒只在大表面 | `coarseness` 只用于 ≥ 96dp 的表面 |
| 亮边静止 1px | 覆盖层 `rimGlow` 固定描边，无动画 |
| 降低透明度 | `forceFallback = true` 或实色表面 |

- 参考：<https://github.com/cocaina999/Tideglass-standard>（`spec/03-materials.md`）。

## 3. 参照的已验证配方（来自 mttmcknn/sea-glass）

`GlassStyle` 的 `tumble`(0..0.065)、`thickness`(0..14.dp)、`bulge`(0..1)、`transmission`(0..1)、`lightDegrees`、`seed` 的名称、范围与默认值参照 mttmcknn/sea-glass（Apache-2.0）的配方模型；预设 `Reference` / `Tumbled` / `Quiet` 映射自其同名预设（0.025 / 0.055 / 0.012 的 tumbled 轮廓）。磨圆轮廓算法（seeded 轮廓 + 周期 B 样条）移植并适配为任意圆角半径，见 `internal/Tumble.kt` 顶部署名。

- 参考：<https://github.com/mttmcknn/sea-glass/blob/main/docs/usage.md>
- 注意：`tumble > 0` 时轮廓不再是规整圆角矩形，Backdrop `lens` 无法工作，自动只保留模糊、色控、染色、颗粒、底部透射与亮边。
