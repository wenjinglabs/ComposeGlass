# 玻璃组件库（M3E 41 类）

`cn.songxukeji.glass.components` 提供 **46 个公开 `Glass*` composable**，按官方 Compose Material 3 Catalog 的 **41 个组件分类**逐一实现，其中包含 Material 3 Expressive（M3E）新增的 ButtonGroup、SplitButton、ToggleButton、FloatingToolbar、FAB Menu、Wavy Progress、LoadingIndicator（MaterialShapes 变形）、Short 风格导航、Large TopAppBar 布局等。

所有组件都经由 `Modifier.seaGlass` 渲染，按控件大小自动分层：

- **小控件**（按钮 / 芯片 / 图标按钮 / 输入框 / 列表项 / 工具栏项等）使用 `compactSurface()` 轻量材质：不采样 backdrop、不叠模糊/折射/投影，直接画 Oklab 渐变染色 + 亮边，也不创建 `RuntimeShader` 与离屏层
- **大表面**（卡片 / 顶栏 / 底栏 / 导航栏 / 弹窗 / 抽屉 / 日期卡 / 轮播 / 菜单）使用 `cardSurface()`：保留 backdrop 模糊 + RuntimeShader + 阴影，默认关闭折射/色散
- 带显式阴影的 FAB / Extended FAB 仍走 backdrop 采样 + 投影（无模糊/折射）

所有组件复用：

- `GlassTheme.palette` / `GlassTheme.style`（可逐组件覆盖 `palette`、`style`）
- Tideglass 果冻按压 `Modifier.glassJellyPress`（按宽度自动选 S / M / L 档、触点 origin、dent/peel 关键帧、6% tint）
- M3E `GlassMotion` 弹簧（空间 / 效果 token）与 `LocalGlassMotionEnabled` 减少动效
- 平台自动退化：Android 13+ / 桌面 Skia 走完整 shader；无 Shader 环境退化为渐变染色 + 描边亮边

## 接入方式

```kotlin
val backdrop = rememberGlassBackdrop()

Box(Modifier.fillMaxSize()) {
    // 背景必须是 backdrop 的兄弟节点（不要和玻璃共用同一个父节点挂 glassBackdrop）
    VividBackground(Modifier.fillMaxSize().glassBackdrop(backdrop))

    GlassTheme(palette = GlassPalette.SeafoamMint, style = GlassStyle.Regular) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassTopAppBar(title = "海盐玻璃", backdrop = backdrop)

            GlassCard(backdrop = backdrop, modifier = Modifier.fillMaxWidth()) {
                GlassTextField(value = query, onValueChange = { query = it }, label = "标题", backdrop = backdrop)
                GlassButton(text = "应用", onClick = { apply() }, backdrop = backdrop)
            }

            GlassFabMenu(
                backdrop = backdrop,
                expanded = menuOpen,
                onExpandedChange = { menuOpen = it },
                items = listOf(
                    GlassFabMenuItem("新建", { c -> Icon(Icons.Default.Add, null, tint = c) }) { create() },
                ),
            )
        }
    }
}
```

减少动效开关：

```kotlin
MaterialExpressiveTheme(
    colorScheme = MaterialTheme.colorScheme,
    motionScheme = if (reducedMotion) MotionScheme.standard() else MotionScheme.expressive(),
) {
    CompositionLocalProvider(LocalGlassMotionEnabled provides !reducedMotion) {
        GalleryApp()
    }
}
```

## 组件清单（按 Compose M3 Catalog 41 类）

| # | M3 Catalog 分类 | 本库 API | 说明 |
|---|---|---|---|
| 1 | Adaptive | `GlassAdaptiveScaffold` | 按宽度给出 Compact(<600dp) / Medium(<840dp) / Expanded 窗口档 |
| 2 | Badge | `GlassBadgedBox`, `GlassBadge` | 小圆点徽标 / 数字文本胶囊，可叠在任意内容右上角 |
| 3 | BottomAppBars | `GlassBottomAppBar` | 底部玻璃操作栏（RowScope 插槽） |
| 4 | BottomSheets | `GlassBottomSheet`, `GlassSideSheet` | 模态底部 / 侧边玻璃面板；Firm 弹簧入场、遮罩点击或返回关闭、面板吞掉点击 |
| 5 | Buttons | `GlassButton` | Filled / Tonal / Elevated / Outlined / Text 5 变体 × Small / Medium / Large 3 档，支持前后图标 |
| 6 | ButtonGroups | `GlassButtonGroup`, `GlassSegmentedButtons` | connected（间距 2dp、内角 8dp，选中项变全圆角胶囊）或 standard（间距 12dp）；单选 / 多选；Segmented 为连接式单选 |
| 7 | Card | `GlassCard`, `GlassDivider` | Filled / Elevated / Outlined 三变体；可选点击、分隔线 |
| 8 | Carousel | `GlassCarousel` | 玻璃容器内 `HorizontalPager` + 指示点，可左右滑动 |
| 9 | Checkboxes | `GlassCheckbox` | 选中路径按 M3E 空间弹簧逐段描出，果冻按压 |
| 10 | Chips | `GlassChip` | Assist / Filter / Input / Suggestion 四类；Filter 选中态变深色玻璃 + 勾 |
| 11 | DatePickers | `GlassDatePicker` | 月切换 + 一~日 7 列日历网格；选中日深色玻璃圆点；日期算法有单测 |
| 12 | Dialogs | `GlassDialog` | 居中玻璃面板，scale .92→1 + fade 入场；标题 / 内容 / 取消 / 确认 |
| 13 | ExtendedFAB | `GlassExtendedFab` | 图标 + 文字胶囊 FAB，Small / Medium / Large 高度 44 / 56 / 68dp |
| 14 | FABs | `GlassFab` | 圆形玻璃 FAB，Small 40dp / Medium 56dp / Large 82dp |
| 15 | FloatingActionButtonMenu | `GlassFabMenu`, `GlassFabMenuItem` | 触发器 + 旋转 45° 成 ×，向上展开带标签的动作圆钮（渐隐 + 垂直展开） |
| 16 | FloatingToolbars | `GlassFloatingToolbar`, `GlassVerticalFloatingToolbar`, `GlassToolbarItem` | 横向胶囊 / 纵向玻璃工具栏，选中态深色玻璃，可带文字标签 |
| 17 | IconButtons | `GlassIconButton` | Filled / Tonal / Outlined / Text 变体，支持 `selected` 选中态 |
| 18 | Lists | `GlassList`, `GlassListItem` | 玻璃列表容器 + 标题 / 辅助文案 / 前后图标列表项 |
| 19 | LoadingIndicators | `GlassLoadingIndicator` | 在 `MaterialShapes` Circle → Cookie4 → Cookie7 → Pill → Sunny 之间连续 Morph 的玻璃指示器 |
| 20 | Menus | `GlassDropdownMenu`, `GlassMenuItem` | 玻璃下拉菜单；`children` 支持嵌套子菜单展开 / 收起 |
| 21 | NavigationBar | `GlassNavigationBar`, `GlassNavItem` | 底部玻璃导航条，选中背景 / 文字颜色用效果弹簧过渡，支持徽标 |
| 22 | NavigationDrawer | `GlassNavigationDrawer` | 左侧模态玻璃抽屉，遮罩 + Firm 弹簧滑入 |
| 23 | NavigationRail | `GlassNavigationRail` | 纵向玻璃导航轨，可带顶部 header 插槽 |
| 24 | NavigationSuiteScaffold | `GlassNavigationSuiteScaffold` | 自适应导航脚手架：宽度 <600dp 用底部导航条，否则用导航轨 |
| 25 | ProgressIndicators | `GlassLinearProgressIndicator`, `GlassCircularProgressIndicator` | 线性 / 圆形；`progress = null` 为不确定态，`wavy = true` 为 M3E 波浪进度；确定态不运行动画 |
| 26 | PullToRefreshIndicators | `GlassPullToRefreshBox` | 基于 `NestedScroll`：内部列表到顶继续下拉累积距离，超过 90dp 阈值触发 `onRefresh`；不拦截向上滚动与正常列表滑动 |
| 27 | RadioButtons | `GlassRadioButton` | 外圈玻璃 + 内点空间弹簧缩放 |
| 28 | ScrollField | `GlassScrollField` | 滚轮选择字段的玻璃下拉形态（标签 + 当前值胶囊 + 选项菜单） |
| 29 | SearchBars | `GlassSearchBar` | 收起态胶囊 / 展开态输入框 + 建议列表（按查询过滤） |
| 30 | SegmentedButtons | `GlassSegmentedButtons` | 连接式单选分段按钮（ButtonGroup 封装） |
| 31 | Sliders | `GlassSlider` | 玻璃轨道 + 渐变活性段 + M3E 竖条手柄；支持点击与水平拖动、离散 `steps` |
| 32 | Snackbars | `GlassSnackbar` | 深色玻璃提示条 + 可选动作按钮 |
| 33 | SplitButtons | `GlassSplitButton` | 主操作 + 2dp 间隔的下拉触发按钮，菜单可嵌套 |
| 34 | Switches | `GlassSwitch` | 玻璃轨道 + 24dp 滑块位移，颜色用效果弹簧过渡 |
| 35 | Tabs | `GlassTabs` | Primary（选中深色胶囊）/ Secondary（下划线指示）两种 |
| 36 | TextFields | `GlassTextField` | 标签 + 占位 + 前后图标插槽，`BasicTextField` 单行 / 多行 |
| 37 | TimePickers | `GlassTimePicker` | 24 小时制时 / 分步进圆钮 + 大号数字显示 |
| 38 | ToggleButtons | `GlassToggleButton` | 未选中胶囊 → 选中态果冻形变为方角深色玻璃（圆角弹簧动画） |
| 39 | Tooltips | `GlassTooltip` | 气泡玻璃提示；支持点击切换与长按显示，不阻断内部按钮点击，滚动时取消 |
| 40 | TopAppBar | `GlassTopAppBar` | Small / CenterAligned / Medium / Large 四种布局；Medium/Large 标题下移第二行，不重复图标与标题 |
| 41 | Transitions | `GlassAnimatedContent` | M3E 效果淡入 + 空间滑动切换；减少动效时退化为 150ms 淡入淡出 |

辅助类型：`GlassComponentSize`、`GlassButtonVariant`、`GlassCardVariant`、`GlassChipVariant`、`GlassNavItem`、`GlassMenuItem`、`GlassToolbarItem`、`GlassFabMenuItem`、`GlassMorphShape` 等。

## M3E 新增能力的落点

| M3E 能力 | 本库实现 |
|---|---|
| Button groups | `GlassButtonGroup`（connected / standard、多选）、`GlassSegmentedButtons` |
| Split button | `GlassSplitButton` |
| Toggle button | `GlassToggleButton`（选中态胶囊→方角形变） |
| Floating toolbar | `GlassFloatingToolbar` / `GlassVerticalFloatingToolbar` |
| FAB menu | `GlassFabMenu`（触发器旋转 + 标签化动作项） |
| Wavy / loading progress | `GlassLinearProgressIndicator(wavy = true)`、`GlassCircularProgressIndicator(wavy = true)`、`GlassLoadingIndicator`（`GlassMorphShape` 驱动 M3E `MaterialShapes` Morph） |
| Expressive top app bar | `GlassTopAppBar` Medium / Large 布局 |
| Expressive motion | 组件选中态、圆角 morph、菜单 / 弹层 / 页面切换统一走 `GlassMotion` 弹簧；减少动效统一由 `LocalGlassMotionEnabled` 驱动 |

## 性能约定

- 组件目录使用 `LazyColumn`，只组合屏幕附近的示例；示例卡片本身是普通半透明面板，避免「玻璃里再叠几十块玻璃」。
- 组件层的 `deepButton()` / `tonalButton()` / `subtleSurface()` 都会先经过 `compactSurface()`：`frostRadius = 0`、折射/色散 = 0、`shadowAlpha = 0`、`saturation = 1`。`Modifier.seaGlass` 检测到这类样式后直接走 `drawFallbackSurface` 轻量路径，跳过 Backdrop 离屏层与 RuntimeShader 创建。
- `cardSurface()` 保留 12dp 背景模糊（Backdrop + RuntimeShader）与阴影，但把折射/色散归零；适合一屏不超过数个的大面板。
- 列表 / 网格里大量重复的交互控件请用 `compactSurface()` 系样式，或直接用 `GlassTheme` 的调色板绘制普通半透明表面；不要把带模糊的玻璃放进滚动列表项。
- 不确定态进度条与 LoadingIndicator 只在可见时持续动画；确定态进度条不启动无限动画。
- 新增组件时如需 backdrop 模糊/阴影，请确认每屏实时模糊层数预算（Tideglass 建议 ≤6），并优先让默认样式走轻量路径。

## 范围与行为说明

- 这些组件是**玻璃材质化的 M3 / M3E 组件**，不是 Material3 组件的 `Modifier` 包装；API 以 `backdrop` + 主题为主，不依赖 `MaterialTheme` 的颜色角色（由 `GlassPalette` 控制）。
- `GlassTooltip` 面向触摸演示提供「点击切换 + 长按显示」；`GlassPullToRefreshBox` 需要内部有可滚动容器并触发 `NestedScroll`；`GlassDatePicker` / `GlassTimePicker` 提供日历网格与步进圆钮形态；`GlassScrollField` 为下拉选项形态。
- 溢出与遮挡：全屏模态组件（`GlassDialog` / `GlassBottomSheet` / `GlassSideSheet` / `GlassNavigationDrawer`）应放在页面根 `Box`，避免被滚动区域裁剪。
- 使用规则（玻璃放置、叠放预算、亮边与颗粒、退化策略）仍遵循 [usage-guidelines.md](usage-guidelines.md)。
