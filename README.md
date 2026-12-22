# Compose Glass · 海盐玻璃 for Compose Multiplatform

[GitHub](https://github.com/wenjinglabs/ComposeGlass) · [Maven Central](https://central.sonatype.com/artifact/cn.songxukeji.glass/compose-glass/1.0.0) · [Apache-2.0](LICENSE)

基于 [Kyant Backdrop](https://github.com/Kyant0/AndroidLiquidGlass) 的 Compose Multiplatform 海盐玻璃库：真实采样背景并施加模糊、折射与色散，再叠加 Oklab 体积染色、沙蚀颗粒、磨圆轮廓和粉笔感亮边。

材质配方参照 [mttmcknn/sea-glass](https://github.com/mttmcknn/sea-glass)（Apache-2.0）；使用规则参照 Apple HIG Liquid Glass 与 [Tideglass Standard](https://github.com/cocaina999/Tideglass-standard)。

| Home | Palettes | Playground | Usage |
|---|---|---|---|
| ![Home](docs/verification/01-home.png) | ![Palettes](docs/verification/02-palettes.png) | ![Playground](docs/verification/03-playground.png) | ![Usage](docs/verification/04-usage.png) |

## 目录

- [特性](#特性) · [安装](#安装) · [快速开始](#快速开始) · [玻璃组件](#玻璃组件41-类--46-个)
- [动效与交互](#动效与交互) · [主题与调色板](#主题与调色板) · [API](#api)
- [平台支持](#平台支持) · [示例 App](#示例-appsample) · [性能](#性能)
- [开发与测试](#开发与测试) · [与其它库对比](#与其它库对比) · [文档](#文档) · [许可与致谢](#许可与致谢)

## 特性

- **真实背景采样**：通过 Backdrop `LayerBackdrop` 采样背景，玻璃覆盖在滚动、动画或彩色内容上会实时模糊与折射。
- **海盐材质层**：一份 AGSL/SkSL `RuntimeShader` 同时用于 Android 13+ 与桌面 Skia，完成 Oklab 染色、颗粒、亮边和底部透射。
- **磨圆轮廓**：`tumble` + `seed` 生成可复现的不规则轮廓；非圆角矩形或 `tumble > 0` 时自动跳过折射。
- **41 类玻璃组件**：`cn.songxukeji.glass.components` 提供 46 个公开 `Glass*` composable，覆盖官方 Compose Material 3 Catalog 全部分类及 M3E 新组件。
- **M3E 动效**：`GlassMotion` 弹簧 token 对齐 `material3 1.5.0` `MotionScheme`，支持 M3E 按压缩放与 Tideglass 果冻按压。
- **Material You**：从 M3 `ColorScheme` 派生 8 套海盐调色板之外的自定义调色板。
- **跨平台**：Android / Desktop(JVM) / WasmJs / iOS（arm64 + simulatorArm64），1.0.0 已发布到 Maven Central。

## 安装

```kotlin
repositories {
    google()
    mavenCentral()
}

dependencies {
    implementation("cn.songxukeji.glass:compose-glass:1.0.0")
}
```

1.0.0 在 Maven Central 发布的模块：`compose-glass`（KMP metadata）、`compose-glass-android`、`compose-glass-desktop`、`compose-glass-wasm-js`、`compose-glass-iosarm64`、`compose-glass-iossimulatorarm64`。

## 快速开始

```kotlin
@Composable
fun SeaGlassDemo() {
    val backdrop = rememberGlassBackdrop()

    Box(Modifier.fillMaxSize()) {
        // 背景挂到 backdrop 上，且与前景玻璃保持为兄弟节点
        VividBackground(Modifier.fillMaxSize().glassBackdrop(backdrop))

        Column(
            modifier = Modifier
                .padding(24.dp)
                .seaGlass(
                    backdrop = backdrop,
                    style = GlassStyle.Tumbled,
                    palette = GlassPalette.SeafoamMint,
                    shape = RoundedCornerShape(28.dp),
                )
                .padding(20.dp),
        ) {
            Text("Sea Glass", color = GlassPalette.SeafoamMint.ink)
        }
    }
}
```

`Modifier.seaGlass` 参数：`backdrop`（必填）、`style = GlassTheme.style`、`palette = GlassTheme.palette`、`shape = RoundedCornerShape(style.cornerRadius)`、`forceFallback = false`。

> 注意：挂 `.glassBackdrop(backdrop)` 的背景节点要和玻璃前景是兄弟节点，不要把两者放在同一个父节点上。

### 配主题

```kotlin
GlassTheme(palette = GlassPalette.CobaltTide, style = GlassStyle.Regular) {
    // Modifier.seaGlass 自动读取 GlassTheme.palette / GlassTheme.style
}
```

## 玻璃组件（41 类 / 46 个）

`cn.songxukeji.glass.components` 对照官方 Compose Material 3 Catalog 的 41 个分类，包含按钮、按钮组、分裂按钮、切换按钮、FAB 菜单、悬浮工具栏、卡片、列表、菜单、弹层、输入框、搜索栏、日期/时间选择、复选框、单选框、开关、滑杆、芯片、分段按钮、标签页、导航、进度与 LoadingIndicator、下拉刷新和转场等。

```kotlin
GlassTheme(palette = GlassPalette.SeafoamMint) {
    GlassCard(backdrop = backdrop, modifier = Modifier.fillMaxWidth()) {
        GlassTextField(value = query, onValueChange = { query = it }, label = "标题", backdrop = backdrop)
        GlassButton(text = "应用", onClick = { apply() }, backdrop = backdrop)
        GlassButtonGroup(
            options = listOf("复制", "收藏", "分享"),
            selectedIndices = selected,
            onSelectedChange = { selected = it },
            multiSelect = true,
            backdrop = backdrop,
        )
    }
}
```

完整 API 清单与交互说明见 [docs/components.md](docs/components.md)。

材质分层：

- **小控件**（按钮 / 芯片 / 输入框 / 列表项 / 工具栏项）：`compactSurface()` 不采样 backdrop、不创建 `RuntimeShader` 与离屏层，直接绘制 Oklab 渐变 + 亮边。
- **大表面**（卡片 / 顶栏底栏 / 导航栏 / 弹窗 / 菜单 / 日期卡）：`cardSurface()` 保留 backdrop 模糊 + RuntimeShader + 阴影，默认关闭折射/色散。
- **FAB / Extended FAB**：带显式阴影时仍走 backdrop 采样 + 投影。

## 动效与交互

### M3E 弹簧与按压缩放

```kotlin
val interaction = remember { MutableInteractionSource() }
Box(
    Modifier
        .glassPress(interaction, pressedScale = 0.95f)
        .clip(shape)
        .clickable(interactionSource = interaction, indication = null, onClick = { /* ... */ })
        .seaGlass(backdrop = backdrop, shape = shape)
)
```

- `GlassMotion.expressiveFastSpatial<T>()` / `expressiveDefaultSpatial<T>()` / `expressiveSlowSpatial<T>()`
- `GlassMotion.standardFastSpatial<T>()` / `standardDefaultSpatial<T>()` / `standardSlowSpatial<T>()`
- `GlassMotion.expressiveFastEffects<T>()` / `expressiveDefaultEffects<T>()` / `expressiveSlowEffects<T>()`
- 数值与 `MotionScheme.expressive()` / `standard()` 一致：空间 0.6/800、0.8/380、0.8/200（expressive）与 0.9/1400、0.9/700、0.9/300（standard）；效果 1.0/3800、1.0/1600、1.0/800。

### Tideglass 果冻按压

```kotlin
val interaction = remember { MutableInteractionSource() }
Box(
    Modifier
        .glassJellyPress(
            interactionSource = interaction,
            // 不传 tier 时按宽度自动选档：≤56dp → S，≤160dp → M，更宽 → L
            pressedTint = palette.tint,
            shape = shape,
        )
        .clip(shape)
        .clickable(interactionSource = interaction, indication = null, onClick = { /* ... */ })
        .seaGlass(backdrop = backdrop, shape = shape)
)
```

- 分档：`S` / `M` / `L` / `Firm` / `Lift`，按宽度自动选 S/M/L，也可显式传 `tier`。
- `Dent`（120ms）从触点开始变形，tint 加深约 6%，提前松手仍补足至少 90ms；`Peel`（440ms）使用三关键帧 167 / 308 / 440ms，不是单弹簧近似。
- 弹簧：`GlassJelly.Glide`（0.75 / 247）、`GlassJelly.Firm`（1.0 / 439）、`GlassJelly.Peel`（0.45 / 342）。

### 减少动效

`LocalGlassMotionEnabled = false` 时不缩放/不挤压，按下淡到 85% 并加深 tint，松手 150ms 淡回。示例 Playground 的「减少动效」开关会同时把 `MaterialTheme` motionScheme 切到 `standard()`，页面切换改为 150ms 交叉淡化，颜色过渡改为 150ms tween，形状 morph 无回弹。

### 其它动效

- 调色板切换（含 Material You 动态色）：`animatedGlassPalette` 使用 M3E 效果弹簧逐色过渡。
- 页面切换：进入 `fadeIn(效果 1.0/1600) + slide(空间 0.6/800)`，退出 `fadeOut(1.0/3800) + slide(0.6/800)`。
- 示例 App 的分段控件与底部 dock 选中 blob 使用 Tideglass Glide 弹簧滑动（`TideSegmented` / `TideDock`）。

### MaterialShapes 变形

`GlassMorphShape` 把 `androidx.graphics.shapes.Morph` 在 progress 处转成 Compose `Shape`；`GlassLoadingIndicator` 在 `MaterialShapes.Circle → Cookie4Sided → Cookie7Sided → Pill → Sunny` 之间连续变形。示例 Usage 页另演示了圆 ↔ 九瓣曲奇的空间弹簧 morph。

## 主题与调色板

### GlassTheme

```kotlin
GlassTheme(palette = GlassPalette.SeafoamMint, style = GlassStyle.Regular) { /* ... */ }
```

- `LocalGlassPalette` / `LocalGlassStyle` / `GlassTheme.palette` / `GlassTheme.style`

### Material You

```kotlin
MaterialExpressiveTheme(colorScheme = dynamicLightColorScheme(context)) {
    val palette = GlassPalette.fromColorScheme(MaterialTheme.colorScheme, GlassColorRole.Primary)
    GlassTheme(palette = palette) { /* ... */ }
}

// 或在 composable 里：
val palette = rememberGlassPalette(GlassColorRole.Tertiary)
```

- `GlassColorRole`：`Primary` / `Secondary` / `Tertiary` / `SurfaceContainer`
- 映射：`tint = container 色`、`tintDeep = accent 色`、`rim = lerp(container, White, 0.72)`、`ink = onContainer`。
- Android 12+ 读取系统 `dynamicLightColorScheme`，低版本回退到示例品牌色。

### 调色板 GlassPalette

每套含 `tint`（主体粉彩）、`tintDeep`（厚部深色）、`rim`（粉笔亮边）、`ink`（推荐文字色）。

| 名称 | tint | tintDeep | rim | ink |
|---|---|---|---|---|
| Seafoam Mint | `#6EE7C8` | `#1FA98A` | `#EFFFF9` | `#06382D` |
| Cobalt Tide | `#6898FF` | `#2B4FC7` | `#EBF1FF` | `#0B1E55` |
| Beach Amber | `#FFB86B` | `#C97A22` | `#FFF3E2` | `#4A2800` |
| Sea Lavender | `#C59BFF` | `#7E4CC9` | `#F6EEFF` | `#2E1259` |
| Rose Quartz | `#FF96B8` | `#C94B78` | `#FFF0F5` | `#55132E` |
| Kelp Forest | `#58C991` | `#1F8A58` | `#ECFFF5` | `#0A3A22` |
| Milk Glass | `#ECF4F8` | `#B8CBD8` | `#FFFFFF` | `#24323C` |
| Obsidian Tide | `#22344A` | `#0E1826` | `#A9C8EE` | `#EAF3FF` |

## API

### GlassStyle

| 参数 | 默认 | 说明 |
|---|---|---|
| `cornerRadius` | `24.dp` | 默认形状圆角 |
| `frostRadius` | `18.dp` | 背景模糊半径（Backdrop `blur`） |
| `refractionHeight` | `12.dp` | 边缘折射带宽度（Backdrop `lens`） |
| `refractionAmount` | `20.dp` | 边缘折射强度 |
| `chromaticAberration` | `false` | 色散开关 |
| `tintDensity` | `0.45f` | 0..1 体积染色强度 |
| `coarseness` | `0.35f` | 0..1 沙蚀颗粒 / 哑光程度 |
| `rimGlow` | `0.5f` | 0..1 粉笔感边缘亮光 |
| `saturation` | `1.05f` | 背景色控饱和度 |
| `brightness` | `0f` | 背景色控亮度 |
| `shadowRadius` | `16.dp` | 投影半径 |
| `shadowAlpha` | `0.12f` | 投影透明度 |
| `tumble` | `0f` | 0..0.065，seeded 磨圆轮廓比例；`>0` 时跳过折射 |
| `thickness` | `6.dp` | 0..14.dp，光学厚度 |
| `bulge` | `0.65f` | 0..1，体部鼓胀 / 弧度 |
| `transmission` | `0.58f` | 0..1，底部透射光亮带 |
| `lightDegrees` | `315f` | 受光方位角（0 上，90 右） |
| `seed` | `42` | 每块玻璃的稳定身份（轮廓确定性变化） |

| 预设 | 定位 |
|---|---|
| `Thin` / `Regular` / `Thick` / `Clear` | 通用四档；`Regular` 走完整折射管线；`Clear` 开色散 |
| `Reference` / `Tumbled` / `Quiet` | 映射自 mttmcknn/sea-glass 的同名配方（`tumble` 0.025 / 0.055 / 0.012，带磨圆轮廓，跳过折射） |

使用规则（放置、叠放与模糊预算、可读性）见 [docs/usage-guidelines.md](docs/usage-guidelines.md)。

## 平台支持

| 平台 / 条件 | 表现 |
|---|---|
| Android 13+（API 33+） | 完整：RenderEffect + AGSL RuntimeShader（模糊 + 色控 + 折射/色散 + 染色/颗粒/亮边/透射） |
| Android 12（API 31–32） | 模糊 + 色控 + 渐变染色 + 描边亮边（无 AGSL 折射/颗粒） |
| Android 7–11（API 24–30） | Backdrop 效果 no-op：渐变染色 + 描边亮边 + 阴影 |
| Desktop JVM（Skiko） | 完整效果（与 Android 13+ 同一份 shader 源码） |
| WasmJs（Skiko） | 已通过编译检查；运行时渲染未在浏览器实测 |
| iOS（arm64 / simulatorArm64） | 1.0.0 已发布对应产物，CI 已通过编译检查；未在真机运行验证 |
| 非圆角矩形 Shape（如 `CutCornerShape`） | 跳过 lens：模糊 + 色控 + 染色覆盖层 + 阴影 |
| `tumble > 0`（Reference/Tumbled/Quiet） | 跳过 lens：模糊 + 色控 + 磨圆轮廓染色/颗粒/亮边/透射 + 阴影 |
| `forceFallback = true` | 跳过折射与 shader 覆盖层：模糊 + 色控 + 渐变染色 + 描边亮边 |

## 示例 App（`sample`）

```bash
./gradlew :sample:assembleDebug
adb install -r sample/build/outputs/apk/debug/sample-debug.apk
adb shell am start -n cn.songxukeji.glass.sample/.MainActivity
```

- **Home**：顶栏、hero 玻璃卡、入口卡（M3E 组件目录 41 / Tideglass 场景复刻 / 8 套调色板 / 参数预览）、接入代码与深色预演。
- **Palettes**：8 张调色板玻璃卡，点击切换全局主题。
- **Playground**：7 个预设、调色板切换、光学参数滑杆、色散与「模拟退化」开关、Material You 动态取色与角色切换、减少动效开关。
- **Usage**：卡片、胶囊/标签、按钮、搜索栏、列表项、悬浮 Tab 栏、FAB、弹层卡片、圆形与 `CutCornerShape` 退化示例、MaterialShapes 变形。
- **M3E 玻璃组件目录（41 类）**：从 Home 的「打开组件目录（41）」进入，全屏滚动展示 1–41 全部组件；模态抽屉 / 对话框挂在根 Box 全屏显示；第 26 项打开全屏下拉刷新列表。

已在雷电模拟器 14 实例 `ComposeGlass` / `ComposeGlass2`（Android 14 / API 34）上验证，完整记录见 [验证文档](docs/verification/2026-12-19-ldplayer.md)。

### 组件目录截图

| 目录顶部（1–4） | 中部（17–20） | Dialog |
|---|---|---|
| ![Catalog Top](docs/verification/38-catalog-top.png) | ![Catalog Mid](docs/verification/39-catalog-mid.png) | ![Dialog](docs/verification/40-catalog-dialog.png) |

| Tooltip | 下拉刷新（初始） | 下拉刷新（刷新中） |
|---|---|---|
| ![Tooltip](docs/verification/41-catalog-tooltip.png) | ![PullToRefresh](docs/verification/43-catalog-pullrefresh-open.png) | ![Refreshing](docs/verification/44-catalog-pullrefresh-refreshing.png) |

| Tumbled 预设（`tumble = 0.055`） |
|---|
| ![Tumbled](docs/verification/11-playground-tumbled.png) |

### Tideglass 场景复刻

Home 的「Tideglass 场景复刻」可全屏打开三个按 [Tideglass Standard](https://github.com/cocaina999/Tideglass-standard) 素材图复刻的界面，玻璃全部由 `Modifier.seaGlass` 绘制，配色取自其 `kit/tideglass-presets.css` 的 kelly / lavender / amber 品牌预设。代码位于 `sample/.../ui/tideglass/`。

| Fitness · Tern | Messages · Shoal | Smart home · Hearth |
|---|---|---|
| ![Fitness](docs/verification/16-tideglass-fitness.png) | ![Messages](docs/verification/18-tideglass-messages.png) | ![Smart](docs/verification/20-tideglass-smarthome.png) |

## 性能

- 覆盖层 shader 的 Oklab 调色板转换在 CPU 端预计算并缓存；`SeaGlassDrawCache` 复用 Path / 角半径 / Oklab 数组。
- 示例背景保持静止，避免 backdrop 图层每帧重录；小控件走轻量材质路径，控制 live blur 数量。
- 组件目录使用 `LazyColumn` 只组合可见项，示例分区使用普通半透明面板而非玻璃套玻璃。
- 进度指示器仅不确定态运行动画；下拉刷新只在内部列表到顶且向下过卷时消耗事件。
- 组件目录实测（`emulator-5580`，连续 12 次快速滑动）：Janky 1.21–1.50%，50th 18ms / 90th 19–21ms / 99th 27ms；Loading 区静止 0 Janky（5ms）。完整数据见 [验证文档](docs/verification/2026-12-19-ldplayer.md)。

## 开发与测试

要求 JDK 21（Backdrop 2.0.2 为 Java 21 字节码）与 Android SDK 37.2。

```bash
./gradlew :compose-glass:desktopTest        # 38 条单测 + 桌面离屏渲染测试
./gradlew :compose-glass:compileKotlinWasmJs # Wasm 编译检查
./gradlew :sample:assembleDebug             # 构建 gallery APK
./gradlew :compose-glass:publishToMavenLocal
```

CI（`.github/workflows/ci.yml`）在 push/PR 时运行桌面测试、Wasm 编译、Gallery APK 构建和 macOS iOS 编译；`publish.yml` 在 tag 上手动触发 Maven Central 发布，配置见 [docs/publishing.md](docs/publishing.md)。

## 与其它库对比

截至 2026-12-20 的公开信息：

| | Compose Glass（本库） | mttmcknn/sea-glass | mariorsh/sea-glass | Kyant Backdrop | Haze 2 / Cloudy |
|---|---|---|---|---|---|
| 海盐外观（调色板/颗粒/磨圆轮廓） | ✅ | ✅ | ✅（M3 设计系统） | ❌（液态玻璃） | ❌（模糊/液态玻璃） |
| 真实背景采样 + 模糊 | ✅（Backdrop） | ❌ 不采样背景 | ⚠️ 可选 Haze 模块 | ✅ | ✅ |
| 边缘折射 / 色散 | ✅（规整圆角矩形；`tumble>0` 跳过） | ❌ | ❌ | ✅ | Haze Glass / Cloudy lens |
| 高层组件 | ✅ 41 类（46 个 `Glass*` composable） | Button / Surface | 全套 M3 组件 | ❌ | 部分 |
| KMP 平台 | Android / JVM / WasmJs / iOS（均已发布；iOS 仅编译验证） | Android / JVM / iOS | Android / JVM / iOS / Wasm | Android / JVM / iOS / macOS / JS / Wasm | Android / iOS / JVM / Wasm |
| 发布 | ✅ Maven Central 1.0.0 | Maven Central 0.1.0 | Maven Central 0.2.0 / 0.3.0-alpha01 | Maven Central 2.0.2 | Maven Central |
| 许可 | Apache-2.0 | Apache-2.0 | Apache-2.0 | Apache-2.0 | Apache-2.0 |

## 文档

- [玻璃组件清单（41 类）](docs/components.md)
- [使用规范（放置 / 叠放 / 模糊预算）](docs/usage-guidelines.md)
- [Maven Central 发布说明](docs/publishing.md)
- [雷电模拟器验证记录](docs/verification/2026-12-19-ldplayer.md)
- [设计 spec](docs/superpowers/specs/2026-12-19-compose-glass-design.md) · [实现计划](docs/superpowers/plans/2026-12-19-compose-glass.md)

## 许可与致谢

- 本项目使用 [Apache License 2.0](LICENSE)。
- 背景捕获、模糊、折射/色散与色控依赖 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)（`io.github.kyant0:backdrop:2.0.2`，Apache-2.0）。
- 海盐配方字段、预设（Reference/Tumbled/Quiet）与 seeded 磨圆轮廓算法适配自 [mttmcknn/sea-glass](https://github.com/mttmcknn/sea-glass)（Apache-2.0）；调色板与材质分层思路亦参考该库。
- 使用规范参考 Apple HIG Liquid Glass 与 [Tideglass Standard](https://github.com/cocaina999/Tideglass-standard)（社区规范）。
- 调色板命名与 Oklab 染色概念参考 [mweinbach/SeaGlass](https://github.com/mweinbach/SeaGlass)（仓库无 LICENSE，仅思路与命名参考，未复制代码）。
