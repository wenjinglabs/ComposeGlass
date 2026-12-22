# Compose Glass

Compose Multiplatform 海盐玻璃材质与组件库。

- 仓库：<https://github.com/wenjinglabs/ComposeGlass>
- Maven Central：`cn.songxukeji.glass:compose-glass:1.0.0`
- 许可：Apache-2.0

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

支持 Android、Desktop (JVM)、WasmJs 与 iOS（arm64 / simulatorArm64）。

## 快速开始

```kotlin
@Composable
fun SeaGlassDemo() {
    val backdrop = rememberGlassBackdrop()

    Box(Modifier.fillMaxSize()) {
        // 1. 背景挂到 backdrop 上
        VividBackground(Modifier.fillMaxSize().glassBackdrop(backdrop))

        // 2. 前景玻璃自动采样 backdrop
        Column(
            modifier = Modifier
                .padding(24.dp)
                .seaGlass(
                    backdrop = backdrop,
                    palette = GlassPalette.SeafoamMint,
                    style = GlassStyle.Regular,
                    shape = RoundedCornerShape(28.dp),
                )
                .padding(20.dp),
        ) {
            Text("Sea Glass", color = GlassPalette.SeafoamMint.ink)
        }
    }
}
```

> 挂 `.glassBackdrop(backdrop)` 的背景节点必须和玻璃前景是**兄弟节点**，不要放在同一个父节点上。

`Modifier.seaGlass` 参数：

| 参数 | 默认 | 说明 |
|---|---|---|
| `backdrop` | 必填 | `rememberGlassBackdrop()` 返回的背景句柄 |
| `style` | `GlassTheme.style` | 材质样式 |
| `palette` | `GlassTheme.palette` | 调色板 |
| `shape` | `RoundedCornerShape(style.cornerRadius)` | 玻璃形状 |
| `forceFallback` | `false` | 强制使用渐变染色退化外观 |

## 主题与调色板

```kotlin
GlassTheme(
    palette = GlassPalette.CobaltTide,
    style = GlassStyle.Regular,
) {
    // 内部组件自动读取 GlassTheme.palette / GlassTheme.style
}
```

- 8 套调色板：`SeafoamMint`、`CobaltTide`、`BeachAmber`、`SeaLavender`、`RoseQuartz`、`KelpForest`、`MilkGlass`、`ObsidianTide`
- 7 个样式预设：`Thin`、`Regular`、`Thick`、`Clear`、`Reference`、`Tumbled`、`Quiet`
- 调整参数：

```kotlin
GlassStyle.Regular.copy(
    frostRadius = 12.dp,
    refractionHeight = 0.dp,
    tintDensity = 0.35f,
)
```

### Material You 动态取色

```kotlin
MaterialExpressiveTheme(colorScheme = dynamicLightColorScheme(context)) {
    val palette = GlassPalette.fromColorScheme(
        colorScheme = MaterialTheme.colorScheme,
        role = GlassColorRole.Primary, // Primary / Secondary / Tertiary / SurfaceContainer
    )
    GlassTheme(palette = palette) { /* ... */ }
}
```

也可以在 composable 中使用 `rememberGlassPalette(GlassColorRole.Tertiary)`。

## 使用玻璃组件

```kotlin
GlassTheme(palette = GlassPalette.SeafoamMint) {
    GlassCard(backdrop = backdrop, modifier = Modifier.fillMaxWidth()) {
        GlassTextField(
            value = query,
            onValueChange = { query = it },
            label = "标题",
            backdrop = backdrop,
        )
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

41 类、46 个公开 `Glass*` 组件的完整清单与参数见 [docs/components.md](docs/components.md)。

## 在自定义控件上加动效

```kotlin
val interaction = remember { MutableInteractionSource() }
Box(
    Modifier
        .glassJellyPress(
            interactionSource = interaction,
            pressedTint = palette.tint,
            shape = shape,
        )
        .clip(shape)
        .clickable(interactionSource = interaction, indication = null, onClick = { /* ... */ })
        .seaGlass(backdrop = backdrop, shape = shape)
)
```

- 果冻按压 `glassJellyPress`：按控件宽度自动选档（≤56dp → S，≤160dp → M，更宽 → L），也可显式传 `tier`（`S` / `M` / `L` / `Firm` / `Lift`）；包含 Dent 120ms 与 Peel 440ms 三关键帧。
- 轻量按压缩放可用 `glassPress(interaction, pressedScale = 0.95f)`。
- 弹层、页面转场等动画使用 `GlassMotion` 弹簧 token。
- 开启减少动效：`CompositionLocalProvider(LocalGlassMotionEnabled provides false) { ... }`，按下时不再缩放/挤压，改为淡至 85% 并加深 tint。

## 使用规则

- 只在悬浮控件、导航、弹层等**功能层**使用玻璃；正文与大段内容用普通表面。
- 小控件用轻量路径（内置组件已自动处理），一屏保留少量 live blur。
- 非圆角矩形 Shape 或 `tumble > 0` 时会自动跳过折射；无 RuntimeShader 时自动退化为渐变染色 + 描边亮边。
- 放置、叠放与模糊预算详见 [docs/usage-guidelines.md](docs/usage-guidelines.md)。
