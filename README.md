# Compose Glass — 海盐玻璃（Sea Glass）for Compose Multiplatform

仓库：<https://github.com/wenjinglabs/ComposeGlass> · Maven 坐标：`cn.songxukeji.glass:compose-glass:1.0.0`（已发布到 Maven Central）

基于 [Kyant Backdrop](https://github.com/Kyant0/AndroidLiquidGlass) 的海盐玻璃 Compose Multiplatform 库：粉彩磨砂、seeded 磨圆轮廓、细沙蚀刻的哑光质感，并真实采样、模糊、折射玻璃背后的内容。

配方字段与磨圆轮廓参照 [mttmcknn/sea-glass](https://github.com/mttmcknn/sea-glass)（Apache-2.0）已验证的海玻璃材质；使用规则参照 Apple HIG Liquid Glass 与 [Tideglass Standard](https://github.com/cocaina999/Tideglass-standard)（见 [docs/usage-guidelines.md](docs/usage-guidelines.md)）。

| Home | Palettes | Playground | Usage |
|---|---|---|---|
| ![Home](docs/verification/01-home.png) | ![Palettes](docs/verification/02-palettes.png) | ![Playground](docs/verification/03-playground.png) | ![Usage](docs/verification/04-usage.png) |

Tumbled 预设（seeded 磨圆轮廓，`tumble = 0.055`）：

![Tumbled](docs/verification/11-playground-tumbled.png)

## 特性

- **真实背景采样**：通过 Backdrop 的 `LayerBackdrop` 捕获背景，玻璃覆盖在滚动/动画/彩色内容之上会实时模糊与折射。
- **海盐材质层**：一个 AGSL/SkSL `RuntimeShader` 完成 Oklab 体积染色（`tintDensity` + `thickness` + `bulge`）、沙蚀颗粒（`coarseness`）、按受光方向的粉笔感边缘亮带（`rimGlow` + `lightDegrees`）与底部透射光（`transmission`）；Android 13+ 与桌面 Skia 共用同一份 shader 源码。
- **磨圆轮廓**：`tumble`（0..0.065）+ `seed` 生成可复现的不规则磨圆轮廓（移植自 mttmcknn/sea-glass 的 seeded 轮廓 + 周期 B 样条）；`tumble > 0` 时自动跳过只能作用于规整圆角矩形的折射。
- **自动退化**：无 RuntimeShader 时退化为 Compose 渐变染色 + 描边亮边；非圆角矩形 Shape 自动跳过折射。
- **8 套调色板** + `GlassTheme` 默认样式；4 个通用预设（Thin/Regular/Thick/Clear）+ 3 个参照预设（Reference/Tumbled/Quiet）。
- **M3E 动效与材质反馈**：`GlassMotion` 提供与 `androidx.compose.material3` 1.5.0 `MotionScheme` 一致的弹簧 token；`Modifier.glassPress`（M3E 按压缩放回弹）与 `Modifier.glassJellyPress`（Tideglass dent/peel 果冻按压：按下压扁 + 松手弹性回弹）；sample 用 `MaterialExpressiveTheme(motionScheme = MotionScheme.expressive())`，页面切换、选中态、MaterialShapes morph 均使用对应弹簧。
- **Material You 动态色**：`GlassPalette.fromColorScheme(colorScheme, role)` / `rememberGlassPalette(role)` 从 M3 `ColorScheme`（含 Android 12+ `dynamicLightColorScheme`）的 Primary / Secondary / Tertiary / SurfaceContainer 角色派生海盐调色板。
- **M3E 形状变形**：sample Usage 页提供 `MaterialShapes.Circle ↔ Cookie9Sided` 的 `Morph` 玻璃控件（`MaterialMorphShape` + 空间弹簧）。
- **41 类玻璃组件（46 个公开 `Glass*` composable）**：`cn.songxukeji.glass.components` 按官方 Compose Material 3 Catalog 的 41 个分类逐一实现：按钮 / 按钮组 / 分裂按钮 / 切换按钮 / FAB 与 FAB 菜单 / 悬浮工具栏 / 卡片 / 列表 / 菜单 / 底部与侧边抽屉 / 对话框 / 文本框 / 搜索栏 / 滚动字段 / 日期与时间选择 / 复选框 / 单选框 / 开关 / 滑杆 / 芯片 / 分段按钮 / 标签页 / Badge / Snackbar / Tooltip / 顶部与底部 App Bar / 导航栏 / 导航轨 / 抽屉 / 自适应导航脚手架 / 进度与 LoadingIndicator（MaterialShapes 连续变形）/ 下拉刷新 / 转场。完整清单与用法见 [docs/components.md](docs/components.md)。
- **Gallery 示例**：`sample` 模块是对标 M3 Expressive gallery 的 Android 演示应用，内置「M3E 玻璃组件目录（41 个）」全屏页面，并包含 Tideglass 素材图复刻界面。

## 与其它库的定位对比

截至 2026-12-20 的公开信息：

| | Compose Glass（本库） | mttmcknn/sea-glass | mariorsh/sea-glass | Kyant Backdrop | Haze 2 / Cloudy |
|---|---|---|---|---|---|
| 海盐外观（调色板/颗粒/磨圆轮廓） | ✅ | ✅ | ✅（M3 设计系统） | ❌（液态玻璃） | ❌（模糊/液态玻璃） |
| 真实背景采样 + 模糊 | ✅（Backdrop） | ❌ 不采样背景 | ⚠️ 可选 Haze 模块 | ✅ | ✅ |
| 边缘折射 / 色散 | ✅（规整圆角矩形；`tumble>0` 跳过） | ❌ | ❌ | ✅ | Haze Glass / Cloudy lens |
| 高层组件 | ✅ 41 类（46 个 `Glass*` composable，覆盖 Compose M3 Catalog 与 M3E 新增组件） | Button / Surface | 全套 M3 组件 | ❌ | 部分 |
| KMP 平台 | Android / JVM / WasmJs（编译验证）；iOS 目标仅 macOS 构建启用 | Android / JVM / iOS | Android / JVM / iOS / Wasm | Android / JVM / iOS / macOS / JS / Wasm | Android / iOS / JVM / Wasm |
| 发布 | ✅ Maven Central 1.0.0（Android / Desktop / WasmJs / iOS） | Maven Central 0.1.0 | Maven Central 0.2.0 / 0.3.0-alpha01 | Maven Central 2.0.2 | Maven Central |
| 许可 | Apache-2.0 | Apache-2.0 | Apache-2.0 | Apache-2.0 | Apache-2.0 |

## 安装

本库已配置好 Maven Central 发布与签名（见 [docs/publishing.md](docs/publishing.md)）；首次发布前可先用本机仓库：

```bash
./gradlew :compose-glass:publishToMavenLocal
```

```kotlin
repositories {
    mavenLocal() // 发布到 Maven Central 后改为（或保留）mavenCentral()
    google()
    mavenCentral()
}

dependencies {
    implementation("cn.songxukeji.glass:compose-glass:1.0.0")
}
```

## 快速开始

```kotlin
@Composable
fun SeaGlassDemo() {
    val backdrop = rememberGlassBackdrop() // 1. 记住背景捕获句柄

    Box(Modifier.fillMaxSize()) {
        // 2. 背景内容挂到 backdrop 上
        VividBackground(Modifier.fillMaxSize().glassBackdrop(backdrop))

        // 3. 前景玻璃：自动采样 backdrop 并按 shape 裁剪内容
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

配主题：

```kotlin
GlassTheme(palette = GlassPalette.CobaltTide, style = GlassStyle.Regular) {
    // Modifier.seaGlass(backdrop) 自动读取 GlassTheme.palette / GlassTheme.style
}
```

`Modifier.seaGlass` 参数：`backdrop`（必填）、`style = GlassTheme.style`、`palette = GlassTheme.palette`、`shape = RoundedCornerShape(style.cornerRadius)`、`forceFallback = false`。

### 玻璃组件（41 类）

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

全部 41 个分类与对应 API 见 [docs/components.md](docs/components.md)；示例 App 的「M3E 玻璃组件目录（41 个）」可滚动查看每个组件的交互效果。

### 动效（M3 Expressive MotionScheme）

```kotlin
val interaction = remember { MutableInteractionSource() }
Box(
    Modifier
        .glassPress(interaction, pressedScale = 0.95f) // 按下缩放，松手回弹
        .clip(shape)
        .clickable(interactionSource = interaction, indication = null, onClick = { ... })
        .seaGlass(backdrop = backdrop, shape = shape)
)
```

- `GlassMotion.expressiveFastSpatial<T>()` / `expressiveDefaultSpatial<T>()` / `expressiveSlowSpatial<T>()`
- `GlassMotion.standardFastSpatial<T>()` / `standardDefaultSpatial<T>()` / `standardSlowSpatial<T>()`
- `GlassMotion.expressiveFastEffects<T>()` / `expressiveDefaultEffects<T>()` / `expressiveSlowEffects<T>()`
- 数值与 `MotionScheme.expressive()` / `standard()` 一致：空间 0.6/800、0.8/380、0.8/200（expressive）与 0.9/1400、0.9/700、0.9/300（standard）；效果 1.0/3800、1.0/1600、1.0/800
- `Modifier.glassPress(interactionSource, enabled, pressedScale, animationSpec = GlassMotion.ExpressiveFastSpatial)`

### 果冻按压（Tideglass 04-touch / 05-motion，按规范完整实现）

```kotlin
val interaction = remember { MutableInteractionSource() }
Box(
    Modifier
        .glassJellyPress(
            interactionSource = interaction,
            // tier 不传时按宽度自动选档：≤56dp → S，≤160dp → M，更宽 → L
            pressedTint = palette.tint,
            shape = shape,
        )
        .clip(shape)
        .clickable(interactionSource = interaction, indication = null, onClick = { ... })
        .seaGlass(backdrop = backdrop, shape = shape)
)
```

- 分档 `GlassJellyTier`：S（≤56dp：1.035/0.93 压下，1px；peel 0.985/1.05 上提 1.5px；settle 1.008/0.992）、M（57–160dp：1.02/0.955、0.5px；0.992/1.03、上提 1px；settle 1.004/0.996）、L（更宽：0.985 均匀；peel 1.004）、Firm（0.97 均匀，无 peel，Firm 弹簧回弹）、Lift（1.15 放大上浮 4px，Glide 回落）
- **Dent**：120ms `cubic-bezier(.3,.7,.4,1)`，从触点开始变形（TO-3），tint 加深约 6%；提前松手仍补足完整 dent（TO-2：至少 90ms）再进入 peel
- **Peel**：440ms 关键帧，不是单弹簧近似：0→167ms（38%）到 peel pose（ease `.2,.7,.3,1`）→ 308ms（70%）到 settle pose（ease `.4,0,.5,1`）→ 440ms 回正（ease `.3,0,.3,1`）
- `GlassJelly.Glide`（0.75 / 247）、`GlassJelly.Firm`（1.0 / 439）、`GlassJelly.Peel`（0.45 / 342）
- **减少动效**：`LocalGlassMotionEnabled = false` 时不缩放/不挤压，按下淡到 85% 并加深 tint，松手 150ms 淡回；示例 Playground 的「减少动效（150ms 无回弹）」开关会同时把 `MaterialTheme` motionScheme 切到 `standard()`、页面切换变 150ms 淡入淡出、调色板/选中态颜色变 150ms tween、形状 morph 变 150ms 无回弹

### 其它动效

- 分段控件与底部 dock 的选中 blob 用 Tideglass **Glide** 弹簧（0.40s / 0.75）在选项间滑动（`TideSegmented` / `TideDock`）
- 调色板切换（含 Material You 动态色/角色切换）：`animatedGlassPalette` 用 M3E 效果弹簧逐色过渡
- 芯片选中态 tintDensity、设备磁贴开关的配色/材质、dock 文字颜色：效果弹簧过渡；选中缩放：空间弹簧
- 页面切换：进入 `fadeIn(效果 1.0/1600) + slide(空间 0.6/800)`，退出 `fadeOut(1.0/3800) + slide(0.6/800)`

### Material You / 颜色角色

```kotlin
MaterialExpressiveTheme(colorScheme = dynamicLightColorScheme(context)) {
    val palette = GlassPalette.fromColorScheme(MaterialTheme.colorScheme, GlassColorRole.Primary)
    GlassTheme(palette = palette) { /* ... */ }
}

// 或在 composable 里:
val palette = rememberGlassPalette(GlassColorRole.Tertiary)
```

- `GlassColorRole`：`Primary` / `Secondary` / `Tertiary` / `SurfaceContainer`
- 映射：`tint = container 色`、`tintDeep = accent 色`、`rim = lerp(container, White, 0.72)`、`ink = onContainer`
- sample 的 Playground 页新增「Material You 动态取色」开关与角色胶囊：Android 12+ 读取系统 `dynamicLightColorScheme`，低版本回退到本库品牌种子 `lightColorScheme`；开启后整个 gallery 的主题色跟随 M3 ColorScheme 重新派生

### MaterialShapes 变形

sample 的 `MaterialMorphShape` 把 `androidx.graphics.shapes.Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided)` 在 progress 处转成 Compose `Shape`，驱动 `Modifier.seaGlass(shape = morphShape)` 随 `GlassMotion.expressiveDefaultSpatial()` 弹簧在圆与九瓣曲奇之间连续变形（Usage 页「M3E 形状变形 MaterialShapes」）。

## API

### `GlassStyle`

| 参数 | 默认 | 范围 / 说明 |
|---|---|---|
| `cornerRadius` | `24.dp` | 默认形状圆角 |
| `frostRadius` | `18.dp` | 背景模糊半径（Backdrop `blur`） |
| `refractionHeight` | `12.dp` | 边缘折射带宽度（Backdrop `lens`） |
| `refractionAmount` | `20.dp` | 边缘折射强度 |
| `chromaticAberration` | `false` | 色散开关（Backdrop 色散折射 shader） |
| `tintDensity` | `0.45f` | 0..1 体积染色强度 |
| `coarseness` | `0.35f` | 0..1 沙蚀颗粒 / 哑光程度（对应参考配方的 grain） |
| `rimGlow` | `0.5f` | 0..1 粉笔感边缘亮光（静止 1px 亮边） |
| `saturation` | `1.05f` | 背景色控饱和度 |
| `brightness` | `0f` | 背景色控亮度 |
| `shadowRadius` | `16.dp` | 投影半径 |
| `shadowAlpha` | `0.12f` | 投影透明度 |
| `tumble` | `0f` | 0..0.065，seeded 磨圆轮廓比例；`>0` 时跳过折射（`lens` 只支持规整圆角矩形） |
| `thickness` | `6.dp` | 0..14.dp，光学厚度（放大体积染色吸收） |
| `bulge` | `0.65f` | 0..1，体部鼓胀/弧度 |
| `transmission` | `0.58f` | 0..1，底部透射光亮带 |
| `lightDegrees` | `315f` | 受光方位角（0 上，90 右） |
| `seed` | `42` | 每块玻璃的稳定身份（轮廓确定性变化） |

预设：

| 预设 | 定位 |
|---|---|
| `Thin` / `Regular` / `Thick` / `Clear` | 通用四档；`Regular` 走完整折射管线；`Clear` 开色散 |
| `Reference` / `Tumbled` / `Quiet` | 映射自 mttmcknn/sea-glass 的同名配方（`tumble` 分别为 0.025 / 0.055 / 0.012，带磨圆轮廓，跳过折射） |

### 调色板 `GlassPalette`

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

### `GlassTheme`

- `GlassTheme(palette = GlassPalette.SeafoamMint, style = GlassStyle.Regular) { ... }`
- `LocalGlassPalette` / `LocalGlassStyle` / `GlassTheme.palette` / `GlassTheme.style`

完整使用规则（玻璃放哪里、叠放与模糊预算、可读性）见 [docs/usage-guidelines.md](docs/usage-guidelines.md)。

## 平台能力矩阵

| 平台 / 版本 | 能力 | 表现 |
|---|---|---|
| Android 13+（API 33+） | RenderEffect + AGSL RuntimeShader | 完整：模糊 + 色控 + 折射/色散 + 染色/颗粒/亮边/透射 shader |
| Android 12（API 31–32） | RenderEffect，无 AGSL | 模糊 + 色控 + 渐变染色 + 描边亮边（无折射/颗粒） |
| Android 7–11（API 24–30） | Backdrop 效果 no-op | 渐变染色 + 描边亮边 + 阴影 |
| Desktop JVM（Skiko） | RenderEffect + SkSL RuntimeShader | 完整效果（与 Android 13+ 同一份 shader 源码） |
| WasmJs（Skiko） | 已通过 `compileKotlinWasmJs` 编译检查 | 渲染未在浏览器实测 |
| iOS（`iosArm64` / `iosSimulatorArm64`） | 目标仅在 macOS 构建（或 `-Pglass.ios=true`）时声明 | 未在 iOS 设备/模拟器编译验证 |
| 非圆角矩形 Shape（如 `CutCornerShape`） | 无 lens | 模糊 + 色控 + 染色覆盖层 + 阴影 |
| `tumble > 0`（Reference/Tumbled/Quiet） | 无 lens（Backdrop 限制） | 模糊 + 色控 + 磨圆轮廓染色/颗粒/亮边/透射 + 阴影 |
| `forceFallback = true` | 跳过折射与 shader 覆盖层 | 模糊 + 色控 + 渐变染色 + 描边亮边 |

## Gallery 示例（`sample`）

```bash
./gradlew :sample:assembleDebug
adb install -r sample/build/outputs/apk/debug/sample-debug.apk
adb shell am start -n cn.songxukeji.glass.sample/.MainActivity
```

- **Home**：顶栏、hero 玻璃卡、入口卡（M3E 组件目录 41 / Tideglass 场景复刻 / 8 套调色板 / 接入代码 / 深色预演）、三步接入代码、深色预演
- **Palettes**：8 张调色板玻璃卡，点击切换全局主题
- **Playground**：7 个预设（含 Reference/Tumbled/Quiet）、调色板切换、光学参数滑杆、色散与「模拟退化」开关
- **Usage**：卡片、胶囊/标签、按钮、搜索栏、列表项、悬浮 Tab 栏、FAB、弹层卡片、圆形与 `CutCornerShape` 退化示例
- **M3E 玻璃组件目录（41 类）**：从 Home 的「打开组件目录（41）」进入，全屏滚动展示 1–41 全部组件；底部抽屉 / 侧边抽屉 / 对话框 / 导航抽屉放在根 Box 全屏显示；第 26 项打开全屏下拉刷新列表（`GlassPullToRefreshBox` + `NestedScroll`），支持真实下拉触发、3 秒后自动结束

已在雷电模拟器 14 新建实例 `ComposeGlass`（Android 14 / API 34）与 `ComposeGlass2`（`emulator-5580`）上逐页验证，见 [验证记录](docs/verification/2026-12-19-ldplayer.md)。

### M3E 玻璃组件目录

| 目录顶部（1–4） | 中部（交互控件） | 弹层（全屏根 Box） |
|---|---|---|
| ![Catalog Top](docs/verification/38-catalog-top.png) | ![Catalog Mid](docs/verification/39-catalog-mid.png) | ![Dialog](docs/verification/40-catalog-dialog.png) |

| Tooltip | 下拉刷新（触发中） | 下拉刷新（刷新中） |
|---|---|---|
| ![Tooltip](docs/verification/41-catalog-tooltip.png) | ![PullToRefresh](docs/verification/43-catalog-pullrefresh-open.png) | ![Refreshing](docs/verification/44-catalog-pullrefresh-refreshing.png) |

### Tideglass 场景复刻

Home 页的「Tideglass 场景复刻」可全屏打开三个按 [Tideglass Standard](https://github.com/cocaina999/Tideglass-standard) 素材图复刻的界面（全部玻璃由本库 `Modifier.seaGlass` 绘制，配色取自其 `kit/tideglass-presets.css` 的 kelly / lavender / amber 三个品牌预设）：

| Fitness · Tern | Messages · Shoal | Smart home · Hearth |
|---|---|---|
| ![Fitness](docs/verification/16-tideglass-fitness.png) | ![Messages](docs/verification/18-tideglass-messages.png) | ![Smart](docs/verification/20-tideglass-smarthome.png) |

- **Fitness**：Tern 顶栏、Good run 标题、周距离卡（分段控件 + 柱状图 + 目标行）、3 张数据卡、路线地图片、Saturday 卡片、底部 dock + 绿色 Play 圆钮
- **Messages**：重叠头像顶栏、Today 标签、Ines/Theo/Sam 收发气泡、日落山湖插画图卡、🔥 2 反应、输入栏 + 紫色麦克风圆钮
- **Smart home**：Linden House 顶栏、房间分段条、恒温卡（21.5° + 步进圆钮 + Auto/Heat/Cool/Off chips）、Ceiling lights 滑杆卡、2×2 设备磁贴（选中态深琥珀）、底部 dock

代码位于 `sample/.../ui/tideglass/`：`TideglassModels.kt`、`TideglassCommon.kt`、`TideglassFitness.kt`、`TideglassMessages.kt`、`TideglassSmartHome.kt`、`TideglassReplica.kt`。

## 性能说明

- 覆盖层 shader 的调色板 Oklab 转换在 CPU 端预计算并随每块玻璃缓存，shader 内只做混合与一次 sRGB 编码
- 每块玻璃用 `SeaGlassDrawCache` 复用 Path / 角半径 / Oklab 数组，不在 draw 回调里每帧分配
- 示例背景保持静止，避免 backdrop 图层每帧重录带动所有玻璃重绘；小控件使用更小的模糊半径，嵌套迷你卡关闭模糊（遵循 Tideglass「每屏 live blur 预算有限、不要处处模糊」规则）
- 拖动 Playground 滑杆时状态只留在本页，避免整页重组
- 进度指示器仅不确定态运行动画，确定态静态绘制；下拉刷新只在内部滚动到顶且向下过卷时消耗事件，不拦截正常列表滑动
- **组件目录性能**：41 类组件页改为 `LazyColumn` 只组合可见项；示例分区用普通半透明面板而非玻璃套玻璃。
- **组件材质分级**：按钮 / 芯片 / 输入框 / 列表项 / 工具栏项等小控件走 `compactSurface()` 轻量路径（不采样 backdrop、不叠模糊/折射/投影，直接绘制 Oklab 染色渐变 + 亮边，也不创建 `RuntimeShader` 与离屏层）；`GlassCard`、顶栏/底栏、导航栏、弹窗、面板、日期卡、轮播、菜单等大表面保留 backdrop 模糊 + 阴影，但默认关闭折射/色散。组件目录实测连续 12 次滑动：330–334 帧，Janky 1.21–1.50%，50th 18ms / 90th 19–21ms / 99th 27ms（优化前 Janky 19.44% / 90th 105ms / 99th 117ms）；Loading 区静止时 0 Janky（50th–99th 5ms）

## 开发与测试

要求 JDK 21（Backdrop 2.0.2 为 Java 21 字节码）与 Android SDK 37.2。

```bash
./gradlew :compose-glass:desktopTest        # 单测 + 桌面离屏渲染冒烟测试
./gradlew :compose-glass:compileKotlinWasmJs # Wasm 编译检查
./gradlew :sample:assembleDebug             # 构建 gallery APK
./gradlew :compose-glass:publishToMavenLocal
```

CI（`.github/workflows/ci.yml`）在 push/PR 时执行桌面测试、Wasm 编译检查与 gallery APK 构建；`publish.yml` 在 tag 上手动触发 Maven Central 发布（见 [docs/publishing.md](docs/publishing.md)）。

## 文档

- 设计 spec：`docs/superpowers/specs/2026-12-19-compose-glass-design.md`
- 实现计划：`docs/superpowers/plans/2026-12-19-compose-glass.md`
- 玻璃组件清单（41 类）：`docs/components.md`
- 使用规范：`docs/usage-guidelines.md`
- 发布说明：`docs/publishing.md`
- 雷电模拟器验证记录：`docs/verification/2026-12-19-ldplayer.md`

## 许可与致谢

- 本项目使用 [Apache License 2.0](LICENSE)。
- 背景捕获、模糊、折射/色散与色控依赖 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)（`io.github.kyant0:backdrop:2.0.2`，Apache-2.0）。
- 海盐配方字段、预设（Reference/Tumbled/Quiet）与 seeded 磨圆轮廓算法移植/适配自 [mttmcknn/sea-glass](https://github.com/mttmcknn/sea-glass)（Apache-2.0）；调色板与材质分层思路亦参考该库。
- 使用规范参考 Apple HIG Liquid Glass 与 [Tideglass Standard](https://github.com/cocaina999/Tideglass-standard)（社区规范）。
- 调色板命名与 Oklab 染色概念参考 [mweinbach/SeaGlass](https://github.com/mweinbach/SeaGlass)（仓库无 LICENSE，仅思路与命名参考，未复制代码）。
