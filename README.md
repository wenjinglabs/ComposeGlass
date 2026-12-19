# Compose Glass — 海盐玻璃（Sea Glass）for Compose Multiplatform

基于 [Kyant Backdrop](https://github.com/Kyant0/AndroidLiquidGlass) 的海盐玻璃 Compose Multiplatform 库：粉彩磨砂、圆润透光边缘、细沙蚀刻的哑光质感，并真实施加背景采样、模糊、边缘折射与色散。

| Home | Palettes | Playground | Usage |
|---|---|---|---|
| ![Home](docs/verification/01-home.png) | ![Palettes](docs/verification/02-palettes.png) | ![Playground](docs/verification/03-playground.png) | ![Usage](docs/verification/04-usage.png) |

## 特性

- **真实背景采样**：通过 Backdrop 的 `LayerBackdrop` 捕获背景，玻璃覆盖在滚动/动画/彩色内容之上会实时模糊与折射。
- **海盐材质层**：一个 AGSL/SkSL `RuntimeShader` 同时完成 Oklab 体积染色、沙蚀颗粒（`coarseness`）与粉笔感边缘亮光（`rimGlow`）；Android 13+ 与桌面 Skia 共用同一份 shader 源码。
- **自动退化**：无 RuntimeShader 时退化为 Compose 渐变染色 + 描边亮边；非圆角矩形 Shape 自动跳过折射（Backdrop lens 限制）。
- **8 套调色板**：Seafoam Mint / Cobalt Tide / Beach Amber / Sea Lavender / Rose Quartz / Kelp Forest / Milk Glass / Obsidian Tide。
- **主题**：`GlassTheme` 提供默认 `GlassStyle` 与 `GlassPalette`，也可逐处显式传参。
- **Gallery 示例**：`sample` 模块是一个对标 M3 Expressive gallery 的 Android 演示应用（Home / Palettes / Playground / Usage）。

## 安装

v0.1.0 通过 `publishToMavenLocal` 发布到本机 Maven 仓库：

```bash
./gradlew :compose-glass:publishToMavenLocal
```

```kotlin
repositories {
    mavenLocal()
    google()
    mavenCentral()
}

dependencies {
    implementation("cn.songxukeji.glass:compose-glass:0.1.0")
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

        // 3. 前景玻璃：自动采样 backdrop 并裁剪内容到 shape
        Column(
            modifier = Modifier
                .padding(24.dp)
                .seaGlass(
                    backdrop = backdrop,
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
GlassTheme(palette = GlassPalette.CobaltTide, style = GlassStyle.Thin) {
    // Modifier.seaGlass(backdrop) 自动读取 GlassTheme.palette / GlassTheme.style
}
```

`Modifier.seaGlass` 参数：`backdrop`（必填）、`style = GlassTheme.style`、`palette = GlassTheme.palette`、`shape = RoundedCornerShape(style.cornerRadius)`、`forceFallback = false`。

## API

### `GlassStyle`

| 参数 | 默认 | 说明 |
|---|---|---|
| `cornerRadius` | `24.dp` | 默认形状圆角 |
| `frostRadius` | `18.dp` | 背景模糊半径（Backdrop `blur`） |
| `refractionHeight` | `12.dp` | 边缘折射带宽度（Backdrop `lens`） |
| `refractionAmount` | `20.dp` | 边缘折射强度 |
| `chromaticAberration` | `false` | 色散开关（Backdrop 色散折射 shader） |
| `tintDensity` | `0.45f` | 0..1 体积染色强度 |
| `coarseness` | `0.35f` | 0..1 沙蚀颗粒 / 哑光程度 |
| `rimGlow` | `0.5f` | 0..1 粉笔感边缘亮光 |
| `saturation` | `1.05f` | 背景色控饱和度 |
| `brightness` | `0f` | 背景色控亮度 |
| `shadowRadius` | `16.dp` | 投影半径 |
| `shadowAlpha` | `0.12f` | 投影透明度 |

预设：`Thin`（大模糊、低染色、小折射）、`Regular`（默认）、`Thick`（小模糊、高染色、强颗粒与亮边）、`Clear`（极低染色、高折射、开色散）。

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

## 平台能力矩阵

| 平台 / 版本 | 能力 | 表现 |
|---|---|---|
| Android 13+（API 33+） | RenderEffect + AGSL RuntimeShader | 完整：模糊 + 色控 + 折射/色散 + 染色/颗粒/亮边 shader |
| Android 12（API 31–32） | RenderEffect，无 AGSL | 模糊 + 色控 + 渐变染色 + 描边亮边（无折射/颗粒） |
| Android 7–11（API 24–30） | Backdrop 效果 no-op | 渐变染色 + 描边亮边 + 阴影 |
| Desktop JVM（Skiko） | RenderEffect + SkSL RuntimeShader | 完整效果（与 Android 13+ 同一份 shader 源码） |
| 非圆角矩形 Shape（如 `CutCornerShape`） | 无 lens | 模糊 + 色控 + 染色覆盖层 + 阴影 |
| `forceFallback = true` | 跳过折射与 shader 覆盖层 | 模糊 + 色控 + 渐变染色 + 描边亮边 |

## Gallery 示例（`sample`）

```bash
./gradlew :sample:assembleDebug
adb install -r sample/build/outputs/apk/debug/sample-debug.apk
adb shell am start -n cn.songxukeji.glass.sample/.MainActivity
```

- **Home**：顶栏、hero 玻璃卡、8 套调色板迷你预览、三步接入代码、深色调色板预演
- **Palettes**：8 张调色板玻璃卡，点击切换全局主题
- **Playground**：预设 / 调色板切换、光学参数滑杆（frostRadius、refractionHeight、refractionAmount、tintDensity、coarseness、rimGlow、saturation）、chromaticAberration 与「模拟退化」开关
- **Usage**：用 `Modifier.seaGlass` 组合出的卡片、胶囊/标签、按钮、搜索栏、列表项、悬浮 Tab 栏、FAB、弹层卡片、圆形与 `CutCornerShape` 退化示例

已在雷电模拟器 14 新建实例 `ComposeGlass`（Android 14 / API 34）上逐页验证，见 [验证记录](docs/verification/2026-12-19-ldplayer.md)。

## 开发与测试

要求 JDK 21（Backdrop 2.0.2 为 Java 21 字节码）与 Android SDK 37.2。

```bash
./gradlew :compose-glass:desktopTest        # 单测 + 桌面离屏渲染冒烟测试
./gradlew :sample:assembleDebug             # 构建 gallery APK
./gradlew :compose-glass:publishToMavenLocal
```

桌面离屏冒烟测试会输出 `compose-glass/build/reports/glass/offscreen.png`，用于防止 Shader 语法回归。

## 设计文档

- 设计 spec：`docs/superpowers/specs/2026-12-19-compose-glass-design.md`
- 实现计划：`docs/superpowers/plans/2026-12-19-compose-glass.md`
- 雷电模拟器验证记录：`docs/verification/2026-12-19-ldplayer.md`

## 许可与致谢

- 本项目使用 [Apache License 2.0](LICENSE)。
- 背景捕获、模糊、折射/色散与色控依赖 [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)（`io.github.kyant0:backdrop:2.0.2`，Apache-2.0）。
- 海盐玻璃的视觉与参数思路参考 [mttmcknn/sea-glass](https://github.com/mttmcknn/sea-glass)（Apache-2.0）与 [mweinbach/SeaGlass](https://github.com/mweinbach/SeaGlass)（仓库无 LICENSE，仅作思路与参数命名参考，未复制其代码）。
