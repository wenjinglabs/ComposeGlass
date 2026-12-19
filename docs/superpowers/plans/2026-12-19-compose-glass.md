# Compose Glass v0.1 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 交付一个基于 Kyant Backdrop 的海盐玻璃 Compose Multiplatform 库（`cn.songxukeji.glass:compose-glass:0.1.0`），含材质核心、主题调色板、单测、桌面离屏渲染冒烟测试，以及一个对标 M3 Expressive gallery 的 Android gallery 示例应用，并在新建的雷电模拟器实例上验证。

**Architecture:** KMP 库模块 `compose-glass`（Android + desktop JVM）依赖 `io.github.kyant0:backdrop:2.0.2` 负责背景捕获/模糊/折射/色控；自研海盐覆盖层（AGSL/SkSL `RuntimeShader` 做 Oklab 体积染色 + 沙蚀颗粒 + 粉笔边，不支持时退化为 Compose 渐变+描边）。Android 应用模块 `sample` 依赖 `:compose-glass`，以固定高对比背景层 + `glassBackdrop` 捕获、前景 `Modifier.seaGlass` 绘制四页 gallery（Home / Palettes / Playground / Usage）。

**Tech Stack:** Kotlin 2.5.0, Compose Multiplatform 1.13.0 (material3 1.13.0), AGP 9.5.3, Gradle 9.9.2, JDK 17, Backdrop 2.0.2, kyant shapes 1.2.1, Android SDK compileSdk 37 / minSdk 24.

**Spec:** `docs/superpowers/specs/2026-12-19-compose-glass-design.md`

## Global Constraints

- 包名/group：`cn.songxukeji.glass`；库模块 `compose-glass`；示例应用 `sample`，applicationId `cn.songxukeji.glass.sample`；版本 `0.1.0`。
- 项目根：`<repo>`。
- 许可证 Apache-2.0；README/NOTICE 注明 Backdrop 与 mttmcknn/sea-glass（Apache-2.0）及 mweinbach/SeaGlass（仅思路参考）。
- 公开 API 只在 `cn.songxukeji.glass` 包：`GlassBackdrop`、`rememberGlassBackdrop`、`Modifier.glassBackdrop`、`Modifier.seaGlass`、`GlassStyle`(+Thin/Regular/Thick/Clear)、`GlassPalette`(+8 套)、`GlassTheme`/`LocalGlassStyle`/`LocalGlassPalette`。
- 渲染分层：Backdrop Shadow → 背景采样层(blur→colorControls→lens，仅圆角矩形形状加 lens) → 海盐覆盖层(shader 或 fallback) → 内容。
- 不在 draw 循环里分配 shader/数组；shader 用 `remember` 缓存；颗粒静态。
- 单测放 `commonTest`（desktopTest 也可），离屏冒烟测试放 `desktopTest`（JVM/Skiko）。
- 雷电模拟器：LDPlayer14，实例名 `ComposeGlass`（已创建，索引 12，1080x1920 dpi 480，Android 14 / API 34，adb 序列号 `emulator-5556`）。
- 验证命令：`./gradlew :compose-glass:desktopTest`、`./gradlew :compose-glass:compileAndroidMain`（或 `compileDebugKotlinAndroid` 以实际任务为准）、`./gradlew :sample:assembleDebug`、`./gradlew :compose-glass:publishToMavenLocal`。
- 提交信息格式：`feat(glass): ...` / `test(glass): ...` / `docs: ...` / `feat(sample): ...`，正文中文一句话。

---

### Task 1: 工程骨架与工具链

**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `.gitignore`, `LICENSE`, `gradle/libs.versions.toml`
- Create: `gradle/wrapper/gradle-wrapper.properties` + `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`（从 `AndroidLiquidGlass/gradle/wrapper` 与根目录复制，distributionUrl 改为 Gradle 9.9.2）
- Create: `compose-glass/build.gradle.kts`, `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/Placeholder.kt`
- Create: `sample/build.gradle.kts` 占位（Task 5 补全）

**Interfaces:**
- Produces: Gradle 多模块工程可配置；`:compose-glass` 可编译 desktop 与 android 两个目标。

- [ ] Step 1: 写 `settings.gradle.kts`（pluginManagement + dependencyResolutionManagement 只保留 google/mavenCentral/gradlePluginPortal，include `:compose-glass`、`:sample`）。
- [ ] Step 2: 写 `gradle/libs.versions.toml`（versions: agp=9.5.3、kotlin=2.5.0、compose=1.13.0、backdrop=2.0.2、kyantShapes=1.2.1、activityCompose=1.13.0、coreKtx=1.19.1、mavenPublish=0.37.0；libraries: compose-runtime/ui/ui-graphics/foundation/material3/animation、backdrop、kyant-shapes、androidx-activity-compose、androidx-core-ktx；plugins: android-application、android-multiplatform-library、kotlin-multiplatform、kotlin-compose、jetbrains-compose、maven-publish）。
- [ ] Step 3: 写 `compose-glass/build.gradle.kts`（KMP：`android` + `jvm("desktop")`；`android` 块用 `com.android.kotlin.multiplatform.library` 的 `kotlin { android { namespace = "cn.songxukeji.glass"; compileSdk = 37; minSdk = 24; compilerOptions.jvmTarget = JVM_17 } }`；commonMain 依赖 `api(libs.backdrop)`、`api(libs.compose.ui)`、`implementation(libs.compose.foundation)`、`implementation(libs.compose.ui.graphics)`、`implementation(libs.kyant.shapes)`；commonTest 依赖 `kotlin("test")`；desktopTest 依赖 `compose.desktop.currentOs`；`tasks.withType<Test> { systemProperty("java.awt.headless","true") }`；vanniktech mavenPublish 配置 coordinates `cn.songxukeji.glass:compose-glass:0.1.0` + pom；group/version 顶层设置）。
- [ ] Step 4: 写 `gradle.properties`（`org.gradle.jvmargs=-Xmx3072m -Dfile.encoding=UTF-8`、`android.useAndroidX=true`、`kotlin.code.style=official`、`android.nonTransitiveRClass=true`、`org.gradle.caching=true`，勿覆盖全局 `org.gradle.java.home`）。写 `.gitignore`（`.gradle/`, `build/`, `local.properties`, `.idea/`, `*.iml`, `captures/`, `.kotlin/`）。写 Apache-2.0 `LICENSE`。
- [ ] Step 5: 复制 wrapper，修改 distributionUrl 到 `gradle-9.9.2-bin.zip`，写占位 `sample/build.gradle.kts` 可用最小 android application 配置（Task 5 完整实现）。
- [ ] Step 6: 运行 `.\gradlew.bat :compose-glass:compileKotlinDesktop :compose-glass:compileAndroidMain`（JDK17：`$env:JAVA_HOME="<JDK17>"`，必要时 `-Dorg.gradle.java.home=...`），确认 BUILD SUCCESSFUL；提交 `chore: 初始化 Compose Glass KMP 工程骨架`。

**验证：** 编译通过；`git status` 干净。

---

### Task 2: Oklab、调色板、样式与主题 + 单测

**Files:**
- Create: `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/internal/Oklab.kt`
- Create: `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/GlassPalette.kt`
- Create: `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/GlassStyle.kt`
- Create: `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/GlassTheme.kt`
- Test: `compose-glass/src/commonTest/kotlin/cn/songxukeji/glass/OklabTest.kt`, `GlassCatalogTest.kt`

**Interfaces:**
- Produces:
  - `internal data class Oklab(val l: Float, val a: Float, val b: Float)`
  - `internal object OklabMath { fun rgbToOklab(color: Color): Oklab; fun oklabToColor(lab: Oklab, alpha: Float = 1f): Color; fun mixInOklab(start: Color, stop: Color, fraction: Float): Color; fun transmittance(density: Float, thickness: Float): Float }`
  - `@Immutable data class GlassPalette(val tint: Color, val tintDeep: Color, val rim: Color, val ink: Color)` + `companion { SeafoamMint, CobaltTide, BeachAmber, SeaLavender, RoseQuartz, KelpForest, MilkGlass, ObsidianTide }`
  - `@Immutable data class GlassStyle(...)`（字段与默认值严格按 spec §3.3）+ `companion { Thin, Regular, Thick, Clear }`
  - `LocalGlassPalette`, `LocalGlassStyle`, `object GlassTheme { val palette; val style }`, `@Composable fun GlassTheme(palette, style, content)`

- [ ] Step 1: 写失败测试 `OklabTest`：`rgbToOklab`→`oklabToColor` 对 8 个代表色（含纯白、纯黑、#6EE7C8、#6898FF）每通道误差 < 0.004；`mixInOklab(Color.Red, Color.Blue, 0f)==Red 近似`；`transmittance(0f, 1f)==1f`；`transmittance(0.5f, 1f) < transmittance(0.2f, 1f)`；`transmittance(1f, 2f) ≈ exp(-2.0)`（容差 1e-4）。
- [ ] Step 2: 写失败测试 `GlassCatalogTest`：8 个调色板非空且 `tint != tintDeep`；`GlassStyle.Regular` 各 0..1 字段在范围内；4 个预设的 `tintDensity` 排序 `Thin < Regular < Thick`、`Clear.tintDensity < Thin.tintDensity`、`Clear.chromaticAberration == true`；`GlassStyle()` 等于 `GlassStyle.Regular`。
- [ ] Step 3: 运行 `.\gradlew.bat :compose-glass:desktopTest` 确认编译失败（类不存在）。
- [ ] Step 4: 实现 `Oklab.kt`（sRGB→linear→LMS→Oklab 与逆变换，double 计算，`Color(red, green, blue, alpha)` 用 linear 转回 sRGB 的 gamma；`transmittance(density, thickness) = exp(-density * thickness)`），实现 `GlassPalette.kt`（8 套色值见实现：SeafoamMint #6EE7C8/#1FA98A/#EFFFF9/#06382D，CobaltTide #6898FF/#2B4FC7/#EBF1FF/#0B1E55，BeachAmber #FFB86B/#C97A22/#FFF3E2/#4A2800，SeaLavender #C59BFF/#7E4CC9/#F6EEFF/#2E1259，RoseQuartz #FF96B8/#C94B78/#FFF0F5/#55132E，KelpForest #58C991/#1F8A58/#ECFFF5/#0A3A22，MilkGlass #ECF4F8/#B8CBD8/#FFFFFF/#24323C，ObsidianTide #22344A/#0E1826/#A9C8EE/#EAF3FF），实现 `GlassStyle.kt` 与 `GlassTheme.kt`（CompositionLocal `staticCompositionLocalOf { GlassPalette.SeafoamMint }` / `{ GlassStyle.Regular }`，`GlassTheme` composable 用 `CompositionLocalProvider`）。
- [ ] Step 5: 运行 `.\gradlew.bat :compose-glass:desktopTest`，全部 PASS。
- [ ] Step 6: 提交 `feat(glass): 添加 Oklab 色算、海盐调色板、样式预设与 GlassTheme`。

---

### Task 3: 形状判断、GlassBackdrop 包装、Modifier.seaGlass（Backdrop 效果 + 退化覆盖层）

**Files:**
- Create: `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/internal/ShapeSupport.kt`
- Create: `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/internal/FallbackSurface.kt`
- Create: `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/GlassBackdrop.kt`
- Create: `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/SeaGlass.kt`
- Test: `compose-glass/src/commonTest/kotlin/cn/songxukeji/glass/ShapeSupportTest.kt`, `FallbackSurfaceTest.kt`

**Interfaces:**
- Produces:
  - `internal fun Shape.supportsBackdropLens(): Boolean`
  - `internal fun cornerRadiiFor(shape: Shape, size: Size, layoutDirection: LayoutDirection, density: Density): FloatArray`
  - `internal fun fallbackTintPair(style: GlassStyle, palette: GlassPalette): Pair<Float, Float>`（alpha 与 deep 混合因子；供单测和 FallbackSurface 共用）
  - `internal fun DrawScope.drawFallbackSurface(style: GlassStyle, palette: GlassPalette, shape: Shape)`
  - `typealias GlassBackdrop = LayerBackdrop`
  - `@Composable fun rememberGlassBackdrop(onDraw: ContentDrawScope.() -> Unit = { drawContent() }): GlassBackdrop`
  - `fun Modifier.glassBackdrop(backdrop: GlassBackdrop): Modifier`
  - `@Composable fun Modifier.seaGlass(backdrop: GlassBackdrop, style: GlassStyle = GlassTheme.style, palette: GlassPalette = GlassTheme.palette, shape: Shape = RoundedCornerShape(style.cornerRadius), forceFallback: Boolean = false): Modifier`

**实现要点：**
- `ShapeSupport.kt`：`supportsBackdropLens = this is CornerBasedShape || this is AbsoluteRoundedCornerShape || this is RoundedRectangularShape`（`com.kyant.shapes.RoundedRectangularShape`，依赖 `libs.kyant.shapes`）。`cornerRadiiFor` 仿照 Backdrop `Lens.kt`：CornerBasedShape/AbsoluteRoundedCornerShape 计算 4 个角半径并 clamp 到 `size.minDimension/2f`；RoundedRectangularShape 用 `shape.corners(size, layoutDirection, density)`（如 API 不符则用 `density` 直接调用并据编译结果调整）；其他返回 `FloatArray(4) { size.minDimension / 2f }`。
- `FallbackSurface.kt`：`fallbackTintPair` 返回 `alpha = (0.22f + tintDensity * 0.52f).coerceIn(0f,1f)` 与 `deepMix = (0.25f + tintDensity * 0.6f).coerceIn(0f,1f)`；`drawFallbackSurface` 计算 shape 的 Path（`Path().also { it.addOutline(shape.createOutline(size, layoutDirection, this)) }`），`clipPath` 内画 `Brush.linearGradient(listOf(tint.copy(alpha=alpha), tintDeep.copy(alpha=alpha)), start=Offset.Zero, end=Offset(size.width, size.height))` 的 `drawRect`；`rimGlow>0` 时 `drawPath(path, color = palette.rim.copy(alpha = 0.85f * rimGlow), style = Stroke(width = 1.5.dp.toPx()))`；`coarseness` 在 fallback 中仅用于让亮边宽度略增（如 `1.5.dp * (1f + 0.5f * coarseness)`）。
- `GlassBackdrop.kt`：
  ```kotlin
  typealias GlassBackdrop = com.kyant.backdrop.backdrops.LayerBackdrop
  @Composable fun rememberGlassBackdrop(onDraw: ContentDrawScope.() -> Unit = { drawContent() }): GlassBackdrop =
      com.kyant.backdrop.backdrops.rememberLayerBackdrop(onDraw = onDraw)
  fun Modifier.glassBackdrop(backdrop: GlassBackdrop): Modifier =
      this.then(com.kyant.backdrop.backdrops.run { layerBackdrop(backdrop) }) // 实际写 this.layerBackdrop(backdrop)
  ```
- `SeaGlass.kt`：`@Composable fun Modifier.seaGlass(...)` 内 `val surfaceShader = rememberSeaGlassSurfaceShader()`（Task 4 提供；本任务先返回 `null` 的占位实现 `internal expect/actual`? 简化：在 SeaGlass.kt 里先写 `val shader: RuntimeShader? = null` 并由 Task 4 改为 `rememberSeaGlassSurfaceShader()`）；然后 `return remember(this, backdrop, style, palette, shape, forceFallback, shader) { this.drawBackdrop(backdrop = backdrop, shape = { shape }, effects = { ... }, shadow = if (style.shadowAlpha > 0f && style.shadowRadius > 0.dp) ({ Shadow(radius = style.shadowRadius, color = Color.Black.copy(alpha = style.shadowAlpha.coerceIn(0f,1f))) }) else null, highlight = null, innerShadow = null, onDrawSurface = { ... }) }`。
  - effects：`if (forceFallback)` 只保留 `blur` 与 `colorControls`（模拟退化，无 lens）；否则 `blur(style.frostRadius.toPx(), TileMode.Clamp)` → `colorControls(style.brightness, contrast = 1f, style.saturation.coerceAtLeast(0f))`（仅当参数非默认）→ 当 `shape.supportsBackdropLens()` 且 `refractionHeight > 0.dp && refractionAmount > 0.dp` 时 `lens(h, a, depthEffect = false, chromaticAberration = style.chromaticAberration)`。
  - onDrawSurface：若 `forceFallback || shader == null` 调 `drawFallbackSurface(style, palette, shape)`；否则调 Task 4 的 `drawSeaGlassSurface(shader, style, palette, shape)`（本任务先用 fallback）。
- [ ] Step 1: 写失败测试 `ShapeSupportTest`：`RoundedCornerShape(12.dp).supportsBackdropLens() == true`；`AbsoluteRoundedCornerShape(12.dp) == true`；`CutCornerShape(12.dp) == false`；`CircleShape == true`；`cornerRadiiFor(RoundedCornerShape(topStart=8.dp, bottomEnd=16.dp), Size(200f,100f), Ltr, Density(1f))` 返回近似 `[8, 0, 16, 0]`（尺寸单位按 dp→px，density=1）。
- [ ] Step 2: 写失败测试 `FallbackSurfaceTest`：`fallbackTintPair` 对 `tintDensity=0f` → alpha≈0.22、deepMix≈0.25；对 `tintDensity=1f` → alpha≈0.74、deepMix≈0.85；越界值（-1f/2f）被 clamp。
- [ ] Step 3: 跑 `:compose-glass:desktopTest` 确认失败。
- [ ] Step 4: 实现上述 4 个文件；跑 `:compose-glass:desktopTest` 全 PASS + `:compose-glass:compileAndroidMain` 通过。
- [ ] Step 5: 提交 `feat(glass): 接入 Backdrop 采样与焦距效果，添加形状守卫和退化覆盖层`。

---

### Task 4: 海盐覆盖层 shader + 桌面离屏渲染冒烟测试

**Files:**
- Create: `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/internal/SeaGlassSurfaceShader.kt`
- Modify: `compose-glass/src/commonMain/kotlin/cn/songxukeji/glass/SeaGlass.kt`
- Test: `compose-glass/src/desktopTest/kotlin/cn/songxukeji/glass/OffscreenRenderTest.kt`

**Interfaces:**
- Produces: `internal const val SeaGlassSurfaceShaderString: String`；`@Composable internal fun rememberSeaGlassSurfaceShader(): RuntimeShader?`；`internal fun DrawScope.drawSeaGlassSurface(shader: RuntimeShader?, style: GlassStyle, palette: GlassPalette, shape: Shape)`

**shader uniform 契约（覆盖层 `main(float2 coord)`）：**
```
uniform float2 size;
uniform float4 cornerRadii;
uniform float4 tintColor;
uniform float4 tintDeepColor;
uniform float4 rimColor;
uniform float tintDensity;
uniform float coarseness;
uniform float rimGlow;
```
算法（AGSL/SkSL 公共子集，写法参考 Backdrop Shaders.kt）：`sdRoundedRect` + `radiusAt` → `edge = clamp(1.0 + sd / bevel, 0.0, 1.0)`，`bevel = clamp(min(size.x, size.y) * 0.22, 6.0, 48.0)`；`thickness = mix(0.45, 1.0, edge * edge)`；`coverage = 1.0 - exp(-2.2 * tintDensity * thickness)`；`deepMix = clamp(tintDensity * thickness * 1.35, 0.0, 1.0)`；在 Oklab 中混合 `tintColor`/`tintDeepColor`；多频 hash 颗粒（1.6px/3.2px/6.4px 权重 0.55/0.3/0.15）使 rgb 加 `(n-0.5) * 0.16 * coarseness`；`rim = smoothstep(0.62, 1.0, edge) * rimGlow`，`rgb = mix(rgb, rimColor.rgb, rim)`；`alpha = clamp(coverage + rim * 0.25, 0.0, 1.0)`；返回 `half4(rgb * alpha, alpha)`。
- `rememberSeaGlassSurfaceShader()`：`remember { if (isRuntimeShaderSupported()) RuntimeShader(SeaGlassSurfaceShaderString) else null }`。
- `drawSeaGlassSurface`：设置全部 uniform（颜色用 r/g/b/1 的 float4），`clipPath(shape path) { drawRect(brush = ShaderBrush(shader.asComposeShader())) }`；uniform 更新用缓存 `FloatArray` 避免分配（`cornerRadiiFor` 每帧返回新数组可接受，仅 4 个 float；其余用标量 setFloatUniform）。
- [ ] Step 1: 写 `OffscreenRenderTest`：`@OptIn(ExperimentalComposeUiApi::class)`，用 `ImageComposeScene(width = 480, height = 320, density = Density(2f)) { ... }` 组合：`Val = rememberGlassBackdrop()`；Box(fillMaxSize) { Box(Modifier.fillMaxSize().glassBackdrop(backdrop)) { Canvas 画彩色条纹/圆点背景 }； Box(Modifier.align(Center).size(220.dp, 120.dp).seaGlass(backdrop, GlassStyle.Regular, GlassPalette.SeafoamMint, RoundedCornerShape(28.dp))) { Text("Sea Glass", Modifier.align(Center), color = Color.White) } }；`val image = scene.render(); val bytes = image.encodeToData()!!.bytes; scene.close()`；把 bytes 写到 `build/reports/glass/offscreen.png`（先 `mkdirs`），断言 `bytes.isNotEmpty()` 且采样图像像素亮度方差 > 0（用 `image.toComposeImageBitmap().toPixelMap()` 或读取 bytes 长度与前 100 像素不全部相同）；用 try/catch 确保 shader 异常会让测试失败。测试类加 `-Djava.awt.headless=true`（build.gradle 已配）。
- [ ] Step 2: 跑 `:compose-glass:desktopTest`，确认先失败（函数不存在/编译失败）。
- [ ] Step 3: 实现 shader 文件与接线（SeaGlass.kt 改用 `rememberSeaGlassSurfaceShader()` 和 `drawSeaGlassSurface`）。若 SkSL 编译器报 AGSL 语法问题，按错误调整（如 `pow` 负数保护、`sign` 等）。
- [ ] Step 4: 跑 `:compose-glass:desktopTest`，全 PASS；检查 `compose-glass/build/reports/glass/offscreen.png` 生成且肉眼可见玻璃卡片（可读取图片确认）。
- [ ] Step 5: 提交 `feat(glass): 添加海盐覆盖层 AGSL/SkSL shader 与桌面离屏渲染冒烟测试`。

---

### Task 5: Android Gallery 示例应用（`sample`）

**Files:**
- Create/Modify: `sample/build.gradle.kts`, `sample/src/main/AndroidManifest.xml`, `sample/src/main/res/values/{strings,themes}.xml`
- Create: `sample/src/main/kotlin/cn/songxukeji/glass/sample/MainActivity.kt`
- Create: `sample/src/main/kotlin/cn/songxukeji/glass/sample/ui/GalleryBackground.kt`
- Create: `sample/src/main/kotlin/cn/songxukeji/glass/sample/ui/Common.kt`（GlyphIcon、GlassCard、GlassPill、SectionTitle、paletteEntries 列表等）
- Create: `sample/src/main/kotlin/cn/songxukeji/glass/sample/ui/GalleryScaffold.kt`（页面枚举、底部玻璃导航、全局 palette/style 状态）
- Create: `sample/src/main/kotlin/cn/songxukeji/glass/sample/ui/pages/{HomePage,PalettePage,PlaygroundPage,UsagePage}.kt`

**Interfaces:**
- `sample` 依赖 `project(":compose-glass")`、`libs.compose.ui`、`libs.compose.ui.graphics`、`libs.compose.foundation`、`libs.compose.material3`、`libs.compose.animation`、`libs.androidx.activity.compose`、`libs.androidx.core.ktx`。
- `MainActivity : ComponentActivity`，`enableEdgeToEdge()`，`setContent { GalleryApp() }`。
- `GalleryApp()`：`val backdrop = rememberGlassBackdrop()`；状态 `page: GalleryPage`、`paletteIndex: Int`、`style: GlassStyle`、`forceFallback: Boolean`；`GlassTheme(palette, style) { Box(Modifier.fillMaxSize()) { GalleryBackground(Modifier.fillMaxSize().glassBackdrop(backdrop)); ... } }`。
- `GalleryBackground(modifier)`：Canvas 绘制多色渐变 + 多组大圆/斜条纹/圆点网格；另叠加一个竖向慢速移动的大字号文字列（"SEA GLASS ✦ TIDE ✦ SHELLS ✦ COBALT ..." 重复多行，`rememberInfiniteTransition` 线性移动并 `graphicsLayer { translationY = ... }`），让折射/模糊可见。
- `GalleryScaffold`：当前页内容区域（全屏 `Box` 内按页显示，`systemBarsPadding` 顶部留白）+ 底部悬浮玻璃导航条（`Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp).seaGlass(backdrop, style = GlassStyle.Regular.copy(cornerRadius = 30.dp, shadowRadius = 18.dp, shadowAlpha = 0.18f), palette = palette, shape = RoundedCornerShape(30.dp))`，内部 Row 4 项，每项 `GlyphIcon` + 选中胶囊底色 `palette.ink.copy(alpha=0.12f)` + 标签）。
- `GlyphIcon(kind: Glyph, color: Color, modifier)`：Canvas 画 4 种简洁图标（Home: 圆+小方块；Palettes: 四色点/四格；Playground: 三条滑杆横线+圆点；Usage: 2x2 方格）。
- 页面内容（`Modifier.verticalScroll(rememberScrollState())` / LazyColumn，底部留出 120dp 给导航条）：
  - `HomePage`：玻璃顶栏（标题 Compose Glass + 副标题 海盐玻璃 Sea Glass）；hero 玻璃卡（标题“海盐玻璃”、说明文案、内嵌玻璃胶囊“v0.1 · Backdrop 驱动”）；“8 种调色板”玻璃卡内 2 列/流式小玻璃块（每块显示调色板名与主色）；“三步接入”玻璃卡（等宽字体的三步代码文本，内容用 `.clip(shape)`）。
  - `PalettePage`：可滚动列 8 张调色板玻璃卡（名称、hex 列表、4 个色块圆点、`palette.ink` 示例文字、选中标记“当前调色板”）；点击卡片切换全局调色板并触发 `onPaletteSelected(index)`。
  - `PlaygroundPage`：实时预览玻璃卡（显示当前预设/调色板/参数摘要）；预设胶囊行（Thin/Regular/Thick/Clear 点击设 `style`）；调色板圆点行；滑杆 `Slider`：frostRadius 0..40dp、refractionHeight 0..28dp、refractionAmount 0..40dp、tintDensity 0..1、coarseness 0..1、rimGlow 0..1、saturation 0.5..1.6；`Switch`：chromaticAberration、模拟退化（`forceFallback`，把全局 forceFallback 传给所有 seaGlass 调用，方便整页预览退化）；每个滑杆右侧显示当前数值；增加“重置”文字按钮恢复 `GlassStyle.Regular`。
  - `UsagePage`：分节展示：卡片、胶囊/标签、按钮（普通 + 图标圆形）、搜索栏、列表项（3 行）、悬浮 Tab 栏静态示意、FAB（圆形 + 扩展）、弹层卡片、异形（CutCornerShape 退化提示 + CircleShape 徽章）；每节带小标题与说明。
- [ ] Step 1: 写 `sample/build.gradle.kts`（plugins: android.application + kotlin.compose；namespace/applicationId `cn.songxukeji.glass.sample`；compileSdk 37, minSdk 24, targetSdk 36；buildFeatures.compose = true；compileOptions Java 17）与 manifest（theme `@style/Theme.ComposeGlass`，MainActivity exported LAUNCHER，label "Compose Glass"，图标 `@android:drawable/sym_def_app_icon`）、strings/themes（parent `android:Theme.Material.Light.NoActionBar`，windowLayoutInDisplayCutoutMode shortEdges，透明状态栏）。
- [ ] Step 2: 实现 `Common.kt`、`GalleryBackground.kt`、`GalleryScaffold.kt`、`MainActivity.kt` 与四个页面。
- [ ] Step 3: 运行 `.\gradlew.bat :sample:assembleDebug`（JDK17）编译通过；若有 Material3 API 差异（如 `Slider`/`Switch` 签名）按编译错误修正。
- [ ] Step 4: 提交 `feat(sample): 添加海盐玻璃 Android gallery 示例应用`。

---

### Task 6: 雷电模拟器验证、观感调参、README、发布验证

**Files:**
- Create: `README.md`, `NOTICE`
- Modify: 按模拟器观感调整 `GlassStyle`/`GlassPalette`/shader 常量（如需要）
- Create: `docs/verification/2026-12-19-ldplayer.md`（记录设备/版本/每页截图路径与结果）

- [ ] Step 1: 确认模拟器就绪：`adb -s emulator-5556 shell getprop ro.build.version.sdk` 返回 34；`adb -s emulator-5556 install -r sample/build/outputs/apk/debug/sample-debug.apk`；`adb -s emulator-5556 shell am start -n cn.songxukeji.glass.sample/.MainActivity`；等待 3 秒。
- [ ] Step 2: 截图 `adb -s emulator-5556 exec-out screencap -p > docs/verification/home.png`（用 PowerShell 二进制重定向注意用 `cmd /c` 或 `adb exec-out screencap -p | Set-Content -Encoding Byte` 不可靠——用 `adb -s emulator-5556 shell screencap -p /sdcard/home.png` + `adb pull` 最稳），逐页点底部导航（`adb shell input tap x y` 按 1080x1920 计算坐标，导航条在底部约 y=1790，四项 x≈178/418/658/898；若分辨率/insets 不同先 `adb shell wm size` + 截图确认），截 Palettes / Playground / Usage 四页 PNG 并用 read 工具查看确认：玻璃可见、背景采样模糊生效、无 FATAL（`adb logcat -d -s AndroidRuntime:E`）。
- [ ] Step 3: 根据截图调整预设/默认值/配色（提升可读性与海盐观感），重新安装截图确认；把最终数值写回 spec 或 README。
- [ ] Step 4: 写 `README.md`（简介、特性、安装坐标 `cn.songxukeji.glass:compose-glass:0.1.0`、Quickstart 代码、调色板表、样式预设、平台能力矩阵、gallery 截图引用、许可与致谢）与 `NOTICE`（Backdrop Apache-2.0、mttmcknn/sea-glass Apache-2.0 参考、mweinbach/SeaGlass 无 LICENSE 仅思路参考）。
- [ ] Step 5: 运行 `.\gradlew.bat :compose-glass:desktopTest :compose-glass:publishToMavenLocal :sample:assembleDebug` 全通过；确认本地 maven 仓库生成 `cn/songxukeji/glass/compose-glass/0.1.0/`。
- [ ] Step 6: 提交 `docs: 添加 README、NOTICE 与雷电模拟器验证记录`；如调参改动则单独 `fix(glass): 根据模拟器观感调整默认预设参数` 提交。

**完成标准：** spec §6 的 1–6 全部满足。

