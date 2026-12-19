# Compose Glass — 海盐玻璃 Compose Multiplatform 库设计

- 日期：2026-12-19
- 状态：已通过对话确认，待用户审阅本文件
- 仓库：`<repo>`
- 坐标：`cn.songxukeji.glass:compose-glass:0.1.0`
- 许可证：Apache-2.0

## 1. 目标与背景

做一个名为 **Compose Glass** 的 Compose Multiplatform 库，视觉主题是「海盐玻璃（Sea Glass）」：粉彩磨砂、圆润的透光边缘、细沙蚀刻的哑光质感和粉笔感亮边，并且**真的采样并折射玻璃背后的内容**。

- 背景采样、模糊、边缘折射/色散、色控基于 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)（Maven: `io.github.kyant0:backdrop:2.0.2`，Apache-2.0）。
- 海盐玻璃的视觉与参数思路参考：
  - [mttmcknn/sea-glass](https://github.com/mttmcknn/sea-glass)（Apache-2.0）：磨砂色、圆润边、光晕、调色板、主题。
  - [mweinbach/SeaGlass](https://github.com/mweinbach/SeaGlass)（无 LICENSE，仅作思路/参数参考，不复制代码）：沙蚀颗粒（coarseness）、Oklab Beer-Lambert 体积染色、粉笔感边缘（chalky rim）。

### v0.1 范围

做：材质核心 `Modifier.seaGlass`、`GlassStyle`、`GlassPalette`、`GlassTheme`、`GlassBackdrop` 包装、桌面示例应用、单测与文档。

不做：组件库（Button/TopAppBar 等）、流体 SDF 合并、iOS/Web 目标声明、Maven Central 发布配置、Android 真机示例 App。

### 关键决策记录

| 决策 | 结论 |
|---|---|
| 与 Backdrop 的关系 | 依赖 Maven 上的 `io.github.kyant0:backdrop:2.0.2`，不 fork 源码 |
| 对标参考 | 自研；不基于 mweinbach/SeaGlass 二开（无许可证、仅 Android、未验证可构建） |
| 平台 | Compose Multiplatform：Android + desktop(JVM) 目标；源集分层预留 iOS |
| 命名 | 目录 `ComposeGlass`，包名/group `cn.songxukeji.glass`，库模块 `compose-glass`，sample id `cn.songxukeji.glass.sample` |
| 发布 | v0.1.0 只发 `mavenLocal` |
| 工具链 | Kotlin 2.5.0、Compose Multiplatform 1.13.0、AGP 9.5.3、Gradle 9.9.2、JDK 17；Android minSdk 24、compileSdk 37 |

## 2. 工程结构

```
ComposeGlass/
├── settings.gradle.kts            # include(":compose-glass", ":sample")
├── build.gradle.kts
├── gradle/libs.versions.toml
├── gradle.properties
├── LICENSE                        # Apache-2.0
├── README.md
├── compose-glass/
│   ├── build.gradle.kts           # KMP 库：android（com.android.kotlin.multiplatform.library）、jvm("desktop")
│   └── src/
│       ├── commonMain/kotlin/cn/songxukeji/glass/
│       │   ├── SeaGlass.kt        # Modifier.seaGlass(...)
│       │   ├── GlassBackdrop.kt   # GlassBackdrop 类型别名、rememberGlassBackdrop()、Modifier.glassBackdrop()
│       │   ├── GlassStyle.kt      # 材质参数 + 预设
│       │   ├── GlassPalette.kt    # 调色板 + 8 套预设
│       │   ├── GlassTheme.kt      # GlassTheme { }、LocalGlassStyle、LocalGlassPalette
│       │   └── internal/
│       │       ├── Oklab.kt                 # sRGB <-> Oklab、Beer-Lambert 透射
│       │       ├── SeaGlassSurfaceShader.kt # 体积染色 + 颗粒 + 粉笔边覆盖层（AGSL/SkSL）
│       │       └── FallbackSurface.kt       # 无 shader 时的 Compose 渐变 + 描边退化绘制
│       └── commonTest/kotlin/cn/songxukeji/glass/
│           └── ...                          # Oklab / 透射率 / 调色板 / 预设单测
└── sample/
    ├── build.gradle.kts           # Compose Desktop 应用
    └── src/main/kotlin/cn/songxukeji/glass/sample/Main.kt
```

说明：

- 库的 Android 目标用 AGP 9 的 KMP 库插件 `com.android.kotlin.multiplatform.library`（与 Backdrop 自身一致）。
- 源集按 KMP 默认层级划分；只有 desktop(JVM) 和 android 两个编译目标在 v0.1 启用，iOS 以后按 `skikoMain` 思路追加。
- `sample` 是纯桌面 JVM 应用，便于在 Windows 上直接 `./gradlew :sample:run` 验证。

## 3. 公开 API

所有公开 API 在 `cn.songxukeji.glass` 包下。`@Immutable` 数据类可安全记忆化。

### 3.1 背景捕获

```kotlin
typealias GlassBackdrop = com.kyant.backdrop.backdrops.LayerBackdrop

@Composable
fun rememberGlassBackdrop(
    onDraw: ContentDrawScope.() -> Unit = { drawContent() },
): GlassBackdrop

fun Modifier.glassBackdrop(backdrop: GlassBackdrop): Modifier
```

- `rememberGlassBackdrop()` 委托 Backdrop 的 `rememberLayerBackdrop()`。
- `Modifier.glassBackdrop(backdrop)` 委托 Backdrop 的 `Modifier.layerBackdrop(backdrop)`，挂在背景内容上用于采样。
- `GlassBackdrop` 用类型别名暴露 `LayerBackdrop`，用户可沿用 Backdrop 文档的心智模型。

### 3.2 主材质修饰符

```kotlin
@Composable
fun Modifier.seaGlass(
    backdrop: GlassBackdrop,
    style: GlassStyle = GlassTheme.style,
    palette: GlassPalette = GlassTheme.palette,
    shape: Shape = RoundedCornerShape(style.cornerRadius),
): Modifier
```

- 只暴露一个 `@Composable` 重载，避免与非 composable 重载在 Composable 上下文里产生重载歧义；内部如需拆出非 composable 实现，用 `internal` 函数。
- 只负责绘制玻璃材质与阴影；**不裁剪内容**。需要内容圆角裁剪时由调用方追加 `.clip(shape)`（示例会演示）。

### 3.3 GlassStyle

```kotlin
@Immutable
data class GlassStyle(
    val cornerRadius: Dp = 24.dp,
    val frostRadius: Dp = 18.dp,          // 背景模糊半径
    val refractionHeight: Dp = 12.dp,     // 边缘折射带宽度（Backdrop lens）
    val refractionAmount: Dp = 20.dp,     // 边缘折射强度（Backdrop lens）
    val chromaticAberration: Boolean = false,
    val tintDensity: Float = 0.45f,       // 0..1 体积染色强度
    val coarseness: Float = 0.35f,        // 0..1 沙蚀颗粒/哑光程度
    val rimGlow: Float = 0.5f,            // 0..1 粉笔感边缘亮光
    val saturation: Float = 1.05f,        // 背景色控（colorControls）
    val brightness: Float = 0f,
    val shadowRadius: Dp = 16.dp,
    val shadowAlpha: Float = 0.12f,
) {
    companion object {
        val Thin: GlassStyle       // 大模糊、低染色、小折射
        val Regular: GlassStyle    // 默认
        val Thick: GlassStyle      // 小模糊、高染色、强颗粒与亮边
        val Clear: GlassStyle      // 极低染色、高折射、开色散
    }
}
```

- 以上默认值为起始值，在第 5 步做示例时结合实际观感微调；预设与默认值以最终代码为准并同步写入 README。
- `Float` 取值范围在 `init` 或文档中约束为 `0..1`；`glass` 绘制时对越界值做 `coerceIn` 兜底。

### 3.4 GlassPalette

```kotlin
@Immutable
data class GlassPalette(
    val tint: Color,      // 主体粉彩
    val tintDeep: Color,  // 厚部/边缘深色
    val rim: Color,       // 近白粉笔亮边
    val ink: Color,       // 推荐内容文字色
) {
    companion object {
        val SeafoamMint: GlassPalette
        val CobaltTide: GlassPalette
        val BeachAmber: GlassPalette
        val SeaLavender: GlassPalette
        val RoseQuartz: GlassPalette
        val KelpForest: GlassPalette
        val MilkGlass: GlassPalette
        val ObsidianTide: GlassPalette
    }
}
```

- 8 套调色板由我们在 Oklab 中自行推导定稿（`tint` 取粉彩主色，`tintDeep` 沿 Oklab 增大彩度、降低明度，`rim` 为高明度近白同色相，`ink` 按亮度选深/浅文字色保证对比）。
- `ObsidianTide` 面向深色界面，`ink` 为浅色；`MilkGlass` 为高遮罩奶白玻璃。

### 3.5 GlassTheme

```kotlin
val LocalGlassPalette: ProvidableCompositionLocal<GlassPalette>
val LocalGlassStyle: ProvidableCompositionLocal<GlassStyle>

object GlassTheme {
    val palette: GlassPalette @Composable get() = LocalGlassPalette.current
    val style: GlassStyle @Composable get() = LocalGlassStyle.current
}

@Composable
fun GlassTheme(
    palette: GlassPalette = GlassPalette.SeafoamMint,
    style: GlassStyle = GlassStyle.Regular,
    content: @Composable () -> Unit,
)
```

- 默认值：`LocalGlassPalette` = `SeafoamMint`，`LocalGlassStyle` = `GlassStyle.Regular`。

## 4. 渲染管线与退化策略

### 4.1 `Modifier.seaGlass` 的绘制分层（从下到上）

1. **阴影**：Backdrop `Shadow(radius = style.shadowRadius, color = Color.Black.copy(alpha = style.shadowAlpha))`；不启用 `InnerShadow`（v0.1 不做）。
2. **背景采样层**：Backdrop `drawBackdrop(backdrop, shape, effects = { ... })`，效果链按顺序：
   - `blur(style.frostRadius.toPx(), TileMode.Clamp)`
   - `colorControls(brightness = style.brightness, contrast = 1f, saturation = style.saturation)`
   - `lens(refractionHeight = style.refractionHeight.toPx(), refractionAmount = style.refractionAmount.toPx(), depthEffect = false, chromaticAberration = style.chromaticAberration)`
3. **海盐材质覆盖层**（Backdrop 的 `onDrawSurface` 槽位，在采样层之上、内容之下）：
   - 通过 `isRuntimeShaderSupported()` 判断：支持时用 `internal/SeaGlassSurfaceShader.kt` 的 AGSL/SkSL `RuntimeShader`（`RuntimeShader(...).asComposeShader()` 作为 Brush），按 `shape` 裁剪绘制。一个 shader 内同时完成：
     - **体积染色**：对圆角矩形计算 SDF 得到「厚度场」（靠边厚、中间薄），按 Oklab 近似公式把 `palette.tint → palette.tintDeep` 以 `tintDensity` 混合后覆在背景上；
     - **沙蚀颗粒**：多频 hash 噪声生成静态磨砂颗粒，强度 = `coarseness`；
     - **粉笔感边缘**：贴近边缘内侧的柔和亮带（`palette.rim`，强度 = `rimGlow`，随 `coarseness` 变宽变哑），不做镜面高光尖点。
   - 不支持时走 `internal/FallbackSurface.kt`：圆角裁剪 + 线性渐变（`tint` → `tintDeep`，alpha 由 `tintDensity` 决定）+ 内描边亮边（`rim`，alpha 由 `rimGlow` 决定）。
4. **内容**：Compose 正常绘制；`onDrawFront` 不使用。

`shape` 非圆角矩形时：Backdrop `lens` 只接受 `RoundedRectangularShape` / `AbsoluteRoundedCornerShape` / `CornerBasedShape`，其他 shape 会抛 `UnsupportedOperationException`，因此只在 shape 属于这三类时才加入 `lens(...)`；否则跳过折射，仅保留模糊、色控、覆盖层与阴影。

### 4.2 各平台表现

| 平台/版本 | 能力 | 表现 |
|---|---|---|
| Android 13+（API 33+） | RenderEffect + RuntimeShader(AGSL) | 完整效果：模糊 + 色控 + 折射/色散 + 覆盖层 shader |
| Android 12（31–32） | RenderEffect，无 AGSL | 模糊 + 色控 + 渐变染色 + 描边亮边（无折射、无颗粒） |
| Android 7–11（24–30） | Backdrop 效果 no-op | 渐变染色 + 亮边 + 阴影，文字仍可读 |
| Desktop JVM（Skiko） | RenderEffect + RuntimeShader(SkSL) | 完整效果（与 Android 13+ 同一份 shader 源码） |
| 非圆角矩形 Shape | 无 lens | 模糊 + 色控 + 覆盖层（shader 或渐变）+ 阴影 |

### 4.3 性能与绘制约束

- `RuntimeShader` 实例按 key 记忆化 / 经 Backdrop 缓存复用，不在 draw 回调里创建；每帧只更新 uniform，不分配新数组（uniform 缓冲复用）。
- 颗粒种子固定，不随时间变化（不做逐帧噪声动画）。
- 绘制走 Backdrop 的 Modifier.Node 路径（`drawBackdrop`），参数变化通过 `update` 触发重绘而不重组上层 Composable。
- `GlassStyle` / `GlassPalette` 为 `@Immutable` data class，可被 `remember` 稳定缓存。

## 5. 示例应用（`sample`）

- `./gradlew :sample:run` 打开单个可交互窗口：
  - 背景：高对比彩色渐变 + 可滚动的内容列表/彩色图形，让模糊、折射、色散可见；
  - 背景容器挂 `rememberGlassBackdrop()` + `Modifier.glassBackdrop(backdrop)`；
  - 前景：几张悬浮玻璃卡片/胶囊（`Modifier.seaGlass` 配对 `.clip(shape)`），并排展示 8 套调色板；
  - 控制面板：切调色板、切预设（Thin / Regular / Thick / Clear）、滑杆实时调 `frostRadius`、`refractionHeight`、`refractionAmount`、`tintDensity`、`coarseness`、`rimGlow`，以及「模拟退化外观」开关（强制走渐变+亮边路径）。
- 另加一个无头冒烟测试（JVM 测试）：用 Compose Desktop 离屏场景把带 `seaGlass` 的卡片渲染成 PNG，断言渲染过程不抛异常、输出非空白；用于防 shader 语法回归。

## 6. 验证与完成标准

1. `./gradlew :compose-glass:desktopTest` 通过，覆盖：
   - Oklab sRGB 往返误差在容差内；
   - Beer-Lambert 透射率随厚度/浓度单调递减，边界值正确（0 浓度 = 原色）；
   - 8 套调色板与 4 个预设的构造、取值范围合法；
   - 非圆角矩形 Shape 时 lens 被跳过（参数选择函数返回预期结果）；
   - 退化路径的配色选择（alpha / 混合色）符合预期。
2. `./gradlew :compose-glass:compileKotlinDesktop`（或对应任务）与 `./gradlew :compose-glass:compileAndroidMain` 编译通过（Android 与 JVM 双目标）。
3. `./gradlew :sample:run` 人工查看 + 无头渲染冒烟测试通过。
4. `./gradlew :compose-glass:publishToMavenLocal` 产出 `cn.songxukeji.glass:compose-glass:0.1.0`。
5. README 包含安装、Quickstart、调色板表、平台能力矩阵、致谢与许可说明；仓库有 Apache-2.0 `LICENSE`，README/NOTICE 注明依赖 Apache-2.0 的 Backdrop，以及思路参考 mttmcknn/sea-glass（Apache-2.0）与 mweinbach/SeaGlass（无 LICENSE，仅思路参考）。

## 7. 实现顺序

1. 工程骨架：Gradle KMP 配置、wrapper、`.gitignore`、Apache-2.0 LICENSE、空模块可配置/编译。
2. `internal/Oklab.kt` + `GlassPalette` + `GlassStyle` + `GlassTheme` + 单测。
3. `GlassBackdrop` 包装 + `Modifier.seaGlass` 接 Backdrop（阴影 / 模糊 / 色控 / 折射，含形状守卫与退化检测）。
4. `SeaGlassSurfaceShader` 覆盖层 + `FallbackSurface` 退化路径 + 与 style/palette 接线。
5. `sample` 桌面示例 + 离屏渲染冒烟测试。
6. README、`publishToMavenLocal` 验证、按约定提交。

## 8. 风险与备注

- **工具链较新**：Backdrop 2.0.2 要求 Kotlin 2.4.21+ / Compose 1.13.0；本设计采用 Kotlin 2.5.0 / CMP 1.13.0 / AGP 9.5.3 / Gradle 9.9.2（本机已缓存 Gradle 9.9.2 与 android-37.x SDK），首次拉依赖需要网络代理可用。
- **shader 方言**：覆盖层 shader 需写成 Backdrop 支持的 AGSL/SkSL 公共子集；以桌面离屏冒烟测试和示例实跑为准，必要时以两层 Compose 渐变替代颗粒以外的高级效果。
- **Android 端运行验证**：v0.1 只保证编译与单测；Android 13+ 真机渲染效果在下一版加 `androidSample` 时验证。
- **视觉调参**：预设数值（模糊、折射、染色、颗粒、亮边）在示例阶段定稿并回写 README；单测只锁定不变量（范围、单调性、退化选择），不锁具体像素。
