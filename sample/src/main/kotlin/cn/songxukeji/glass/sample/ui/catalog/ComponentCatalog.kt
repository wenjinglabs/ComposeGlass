package cn.songxukeji.glass.sample.ui.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.components.GlassAdaptiveScaffold
import cn.songxukeji.glass.components.GlassAnimatedContent
import cn.songxukeji.glass.components.GlassBadge
import cn.songxukeji.glass.components.GlassBadgedBox
import cn.songxukeji.glass.components.GlassBottomAppBar
import cn.songxukeji.glass.components.GlassBottomSheet
import cn.songxukeji.glass.components.GlassButton
import cn.songxukeji.glass.components.GlassButtonGroup
import cn.songxukeji.glass.components.GlassButtonVariant
import cn.songxukeji.glass.components.GlassCard
import cn.songxukeji.glass.components.GlassCarousel
import cn.songxukeji.glass.components.GlassCheckbox
import cn.songxukeji.glass.components.GlassChip
import cn.songxukeji.glass.components.GlassChipVariant
import cn.songxukeji.glass.components.GlassCircularProgressIndicator
import cn.songxukeji.glass.components.GlassComponentSize
import cn.songxukeji.glass.components.GlassDatePicker
import cn.songxukeji.glass.components.GlassDialog
import cn.songxukeji.glass.components.GlassDivider
import cn.songxukeji.glass.components.GlassDropdownMenu
import cn.songxukeji.glass.components.GlassExtendedFab
import cn.songxukeji.glass.components.GlassFab
import cn.songxukeji.glass.components.GlassFabMenu
import cn.songxukeji.glass.components.GlassFabMenuItem
import cn.songxukeji.glass.components.GlassFloatingToolbar
import cn.songxukeji.glass.components.GlassIconButton
import cn.songxukeji.glass.components.GlassLinearProgressIndicator
import cn.songxukeji.glass.components.GlassList
import cn.songxukeji.glass.components.GlassListItem
import cn.songxukeji.glass.components.GlassLoadingIndicator
import cn.songxukeji.glass.components.GlassMenuItem
import cn.songxukeji.glass.components.GlassNavItem
import cn.songxukeji.glass.components.GlassNavigationBar
import cn.songxukeji.glass.components.GlassNavigationDrawer
import cn.songxukeji.glass.components.GlassNavigationRail
import cn.songxukeji.glass.components.GlassNavigationSuiteScaffold
import cn.songxukeji.glass.components.GlassPullToRefreshBox
import cn.songxukeji.glass.components.GlassRadioButton
import cn.songxukeji.glass.components.GlassScrollField
import cn.songxukeji.glass.components.GlassSearchBar
import cn.songxukeji.glass.components.GlassSegmentedButtons
import cn.songxukeji.glass.components.GlassSideSheet
import cn.songxukeji.glass.components.GlassSlider
import cn.songxukeji.glass.components.GlassSnackbar
import cn.songxukeji.glass.components.GlassSplitButton
import cn.songxukeji.glass.components.GlassSwitch
import cn.songxukeji.glass.components.GlassTabs
import cn.songxukeji.glass.components.GlassTabsVariant
import cn.songxukeji.glass.components.GlassTextField
import cn.songxukeji.glass.components.GlassTimePicker
import cn.songxukeji.glass.components.GlassToggleButton
import cn.songxukeji.glass.components.GlassToolbarItem
import cn.songxukeji.glass.components.GlassTooltip
import cn.songxukeji.glass.components.GlassTopAppBar
import cn.songxukeji.glass.components.GlassTopAppBarVariant
import cn.songxukeji.glass.glassBackdrop
import cn.songxukeji.glass.rememberGlassBackdrop
import cn.songxukeji.glass.sample.ui.GalleryBackground
import cn.songxukeji.glass.sample.ui.Glyph
import cn.songxukeji.glass.sample.ui.GlyphIcon
import kotlinx.coroutines.delay

/**
 * 对照官方 Compose Material 3 Catalog 的 41 个组件分类，逐个演示 Glass* 组件。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlassComponentCatalog(onBack: () -> Unit) {
    val backdrop = rememberGlassBackdrop()
    val palette = GlassTheme.palette
    val style = GlassTheme.style
    val ink = palette.ink

    var buttonGroupSelection by remember { mutableStateOf(setOf(0)) }
    var segmented by remember { mutableIntStateOf(0) }
    var tab by remember { mutableIntStateOf(0) }
    var secondaryTab by remember { mutableIntStateOf(0) }
    var nav by remember { mutableIntStateOf(0) }
    var toggle by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(true) }
    var radio by remember { mutableIntStateOf(0) }
    var switchOn by remember { mutableStateOf(true) }
    var slider by remember { mutableFloatStateOf(0.45f) }
    var filterSelected by remember { mutableStateOf(true) }
    var menuOpen by remember { mutableStateOf(false) }
    var fabMenuOpen by remember { mutableStateOf(false) }
    var drawerOpen by remember { mutableStateOf(false) }
    var sheetOpen by remember { mutableStateOf(false) }
    var sideSheetOpen by remember { mutableStateOf(false) }
    var dialogOpen by remember { mutableStateOf(false) }
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var textValue by remember { mutableStateOf("海盐玻璃") }
    var scrollFieldIndex by remember { mutableIntStateOf(1) }
    var refreshing by remember { mutableStateOf(false) }
    var refreshDemoOpen by remember { mutableStateOf(false) }
    var dateText by remember { mutableStateOf("2026-12-19") }
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(41) }
    var toolbarSelected by remember { mutableIntStateOf(0) }
    var transitionState by remember { mutableIntStateOf(0) }

    val navItems = listOf(
        GlassNavItem("首页", { selected -> GlyphIcon(Glyph.Home, ink.copy(alpha = if (selected) 1f else 0.72f), size = 20.dp) }),
        GlassNavItem("调色", { selected -> GlyphIcon(Glyph.Palettes, ink.copy(alpha = if (selected) 1f else 0.72f), size = 20.dp) }),
        GlassNavItem("搜索", { selected -> GlyphIcon(Glyph.Search, ink.copy(alpha = if (selected) 1f else 0.72f), size = 20.dp) }, badge = "2"),
        GlassNavItem("用法", { selected -> GlyphIcon(Glyph.Usage, ink.copy(alpha = if (selected) 1f else 0.72f), size = 20.dp) }),
    )

    BackHandler(
        enabled = refreshDemoOpen || sheetOpen || sideSheetOpen || dialogOpen || drawerOpen,
    ) {
        when {
            refreshDemoOpen -> refreshDemoOpen = false
            sheetOpen -> sheetOpen = false
            sideSheetOpen -> sideSheetOpen = false
            dialogOpen -> dialogOpen = false
            drawerOpen -> drawerOpen = false
        }
    }
    LaunchedEffect(refreshing) {
        if (refreshing) {
            delay(3000)
            refreshing = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        GalleryBackground(
            modifier = Modifier
                .fillMaxSize()
                .glassBackdrop(backdrop),
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "catalog-header") {
            GlassTopAppBar(
                title = "M3E 玻璃组件库（41 个）",
                backdrop = backdrop,
                navigationIcon = {
                    GlassIconButton(
                        onClick = onBack,
                        backdrop = backdrop,
                        variant = GlassButtonVariant.Filled,
                        size = GlassComponentSize.Small,
                        icon = { c -> Text("‹", color = c, fontSize = 22.sp, fontWeight = FontWeight.Bold) },
                    )
                },
            )
            Text(
                "对照 Compose Material 3 Catalog 的组件分类：每个组件都基于 Modifier.seaGlass + Tideglass 果冻按压 + M3E 弹簧。",
                color = palette.ink,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.rim.copy(alpha = 0.6f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
            Spacer(Modifier.height(2.dp))
            }
            item(key = "catalog-1") {
                Demo(backdrop, "1 · Adaptive · GlassAdaptiveScaffold") {
                    GlassAdaptiveScaffold(backdrop, Modifier.fillMaxWidth().height(64.dp)) { sizeClass ->
                        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(palette.tint.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
                            Text("窗口档：${sizeClass.name}", color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            item(key = "catalog-2") {
                Demo(backdrop, "2 · Badge · GlassBadge / GlassBadgedBox") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        GlassBadgedBox(badge = { GlassBadge(text = "3", palette = palette) }) {
                            GlassIconButton(onClick = {}, backdrop = backdrop, icon = { c -> GlyphIcon(Glyph.Search, c, size = 18.dp) })
                        }
                        GlassBadge(palette = palette)
                        Text("通知徽标", color = ink.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                }
            }
            item(key = "catalog-3") {
                Demo(backdrop, "3 · BottomAppBar · GlassBottomAppBar") {
                    GlassBottomAppBar(backdrop) {
                        GlassIconButton(onClick = {}, backdrop = backdrop, variant = GlassButtonVariant.Text, icon = { c -> GlyphIcon(Glyph.Home, c, size = 18.dp) })
                        GlassIconButton(onClick = {}, backdrop = backdrop, variant = GlassButtonVariant.Text, icon = { c -> GlyphIcon(Glyph.Search, c, size = 18.dp) })
                        Spacer(Modifier.weight(1f))
                        GlassIconButton(onClick = {}, backdrop = backdrop, variant = GlassButtonVariant.Filled, icon = { c -> GlyphIcon(Glyph.Add, c, size = 18.dp) })
                    }
                }
            }
            item(key = "catalog-4") {
                Demo(backdrop, "4 · BottomSheets · GlassBottomSheet / GlassSideSheet") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallAction("底部抽屉", backdrop) { sheetOpen = true }
                        SmallAction("侧边抽屉", backdrop) { sideSheetOpen = true }
                    }
                }
            }
            item(key = "catalog-5") {
                Demo(backdrop, "5 · Buttons · GlassButton（5 变体 × 3 尺寸）") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            GlassButton("Filled", {}, backdrop, variant = GlassButtonVariant.Filled, size = GlassComponentSize.Small)
                            GlassButton("Tonal", {}, backdrop, variant = GlassButtonVariant.Tonal, size = GlassComponentSize.Small)
                            GlassButton("Elevated", {}, backdrop, variant = GlassButtonVariant.Elevated, size = GlassComponentSize.Small)
                            GlassButton("Outlined", {}, backdrop, variant = GlassButtonVariant.Outlined, size = GlassComponentSize.Small)
                            GlassButton("Text", {}, backdrop, variant = GlassButtonVariant.Text, size = GlassComponentSize.Small)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassButton("小", {}, backdrop, size = GlassComponentSize.Small)
                            GlassButton("中", {}, backdrop, size = GlassComponentSize.Medium, leadingIcon = { c -> GlyphIcon(Glyph.Sparkle, c, size = 16.dp) })
                            GlassButton("大", {}, backdrop, size = GlassComponentSize.Large)
                        }
                    }
                }
            }
            item(key = "catalog-6") {
                Demo(backdrop, "6 · ButtonGroups · GlassButtonGroup / GlassSegmentedButtons") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassButtonGroup(
                            options = listOf("复制", "收藏", "分享"),
                            selectedIndices = buttonGroupSelection,
                            onSelectedChange = { buttonGroupSelection = it },
                            backdrop = backdrop,
                            multiSelect = true,
                            size = GlassComponentSize.Small,
                        )
                        GlassSegmentedButtons(
                            options = listOf("日", "周", "月"),
                            selectedIndex = segmented,
                            onSelect = { segmented = it },
                            backdrop = backdrop,
                        )
                    }
                }
            }
            item(key = "catalog-7") {
                Demo(backdrop, "7 · Card · GlassCard（Filled / Elevated / Outlined）") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassCard(backdrop, Modifier.weight(1f), padding = PaddingValues(12.dp)) {
                            Text("Filled", color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("填充玻璃卡", color = ink.copy(alpha = 0.68f), fontSize = 11.sp)
                        }
                        GlassCard(backdrop, Modifier.weight(1f), variant = cn.songxukeji.glass.components.GlassCardVariant.Elevated, padding = PaddingValues(12.dp)) {
                            Text("Elevated", color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("投影更深", color = ink.copy(alpha = 0.68f), fontSize = 11.sp)
                        }
                    }
                }
            }
            item(key = "catalog-8") {
                Demo(backdrop, "8 · Carousel · GlassCarousel（HorizontalPager）") {
                    GlassCarousel(pageCount = 3, backdrop = backdrop) { page ->
                        Text("第 ${page + 1} 页 · 左右滑动", color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            item(key = "catalog-9") {
                Demo(backdrop, "9 · Checkboxes · GlassCheckbox") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassCheckbox(checked = checked, onCheckedChange = { checked = it }, backdrop = backdrop)
                        Text(if (checked) "已勾选（M3E 描边动画）" else "未勾选", color = ink, fontSize = 13.sp)
                    }
                }
            }
            item(key = "catalog-10") {
                Demo(backdrop, "10 · Chips · GlassChip（Assist / Filter / Input / Suggestion）") {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassChip("Assist", backdrop, variant = GlassChipVariant.Assist, leadingIcon = { c -> GlyphIcon(Glyph.Sparkle, c, size = 14.dp) })
                        GlassChip("Filter", backdrop, variant = GlassChipVariant.Filter, selected = filterSelected, onClick = { filterSelected = !filterSelected })
                        GlassChip("Input", backdrop, variant = GlassChipVariant.Input, trailingClose = true)
                        GlassChip("Suggestion", backdrop, variant = GlassChipVariant.Suggestion)
                    }
                }
            }
            item(key = "catalog-11") {
                Demo(backdrop, "11 · DatePickers · GlassDatePicker（$dateText）") {
                    GlassDatePicker(
                        backdrop = backdrop,
                        weekdays = listOf("一", "二", "三", "四", "五", "六", "日"),
                        monthTitle = { y, m -> "${y}年${m}月" },
                        selectedLabel = { y, m, d ->
                            "已选：$y-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
                        },
                        previousMonthContentDescription = "上个月",
                        nextMonthContentDescription = "下个月",
                        onDateSelected = { y, m, d ->
                            dateText = "$y-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
                        },
                    )
                }
            }
            item(key = "catalog-12") {
                Demo(backdrop, "12 · Dialogs · GlassDialog") {
                    SmallAction("打开对话框", backdrop) { dialogOpen = true }
                }
            }
            item(key = "catalog-13") {
                Demo(backdrop, "13 · Extended FAB · GlassExtendedFab") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassExtendedFab("新建", {}, backdrop, icon = { c -> GlyphIcon(Glyph.Add, c, size = 18.dp) })
                        GlassExtendedFab("Large", {}, backdrop, size = GlassComponentSize.Large)
                    }
                }
            }
            item(key = "catalog-14") {
                Demo(backdrop, "14 · FABs · GlassFab（Small / Medium / Large）") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassFab({}, backdrop, size = GlassComponentSize.Small, icon = { c -> GlyphIcon(Glyph.Add, c, size = 16.dp) })
                        GlassFab({}, backdrop, icon = { c -> GlyphIcon(Glyph.Sparkle, c, size = 20.dp) })
                        GlassFab({}, backdrop, size = GlassComponentSize.Large, icon = { c -> GlyphIcon(Glyph.Playground, c, size = 26.dp) })
                    }
                }
            }
            item(key = "catalog-15") {
                Demo(backdrop, "15 · FloatingActionButtonMenu · GlassFabMenu") {
                    Box(Modifier.fillMaxWidth().height(if (fabMenuOpen) 190.dp else 64.dp), contentAlignment = Alignment.BottomEnd) {
                        GlassFabMenu(
                            backdrop = backdrop,
                            items = listOf(
                                GlassFabMenuItem("新建笔记", { c -> GlyphIcon(Glyph.Add, c, size = 18.dp) }) {},
                                GlassFabMenuItem("搜索", { c -> GlyphIcon(Glyph.Search, c, size = 18.dp) }) {},
                            ),
                            expanded = fabMenuOpen,
                            onExpandedChange = { fabMenuOpen = it },
                        )
                    }
                }
            }
            item(key = "catalog-16") {
                Demo(backdrop, "16 · FloatingToolbars · GlassFloatingToolbar") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassFloatingToolbar(
                            backdrop = backdrop,
                            items = listOf(
                                GlassToolbarItem("home", "首页", { selected -> GlyphIcon(Glyph.Home, ink.copy(alpha = if (selected) 1f else 0.72f), size = 18.dp) }, selected = toolbarSelected == 0, onClick = { toolbarSelected = 0 }),
                                GlassToolbarItem("pal", null, { selected -> GlyphIcon(Glyph.Palettes, ink.copy(alpha = if (selected) 1f else 0.72f), size = 18.dp) }, selected = toolbarSelected == 1, onClick = { toolbarSelected = 1 }),
                                GlassToolbarItem("use", null, { selected -> GlyphIcon(Glyph.Usage, ink.copy(alpha = if (selected) 1f else 0.72f), size = 18.dp) }, selected = toolbarSelected == 2, onClick = { toolbarSelected = 2 }),
                            ),
                        )
                    }
                }
            }
            item(key = "catalog-17") {
                Demo(backdrop, "17 · IconButtons · GlassIconButton") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassIconButton({}, backdrop, variant = GlassButtonVariant.Filled, icon = { c -> GlyphIcon(Glyph.Add, c, size = 18.dp) })
                        GlassIconButton({}, backdrop, variant = GlassButtonVariant.Tonal, icon = { c -> GlyphIcon(Glyph.Sparkle, c, size = 18.dp) })
                        GlassIconButton({}, backdrop, variant = GlassButtonVariant.Outlined, icon = { c -> GlyphIcon(Glyph.Search, c, size = 18.dp) })
                        GlassIconButton({}, backdrop, variant = GlassButtonVariant.Text, icon = { c -> GlyphIcon(Glyph.Home, c, size = 18.dp) })
                        GlassIconButton({}, backdrop, selected = true, icon = { c -> GlyphIcon(Glyph.Palettes, c, size = 18.dp) })
                    }
                }
            }
            item(key = "catalog-18") {
                Demo(backdrop, "18 · Lists · GlassList / GlassListItem") {
                    GlassList(backdrop) {
                        GlassListItem(
                            title = "海盐玻璃卡片",
                            supporting = "支持标题 + 辅助文案 + 前后图标",
                            backdrop = backdrop,
                            leadingIcon = { c -> GlyphIcon(Glyph.Sparkle, c, size = 18.dp) },
                            trailingIcon = { c -> Text("›", color = c, fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                            onClick = {},
                        )
                        GlassDivider(palette = palette)
                        GlassListItem(
                            title = "第二项",
                            supporting = "点击有果冻按压",
                            backdrop = backdrop,
                            leadingIcon = { c -> GlyphIcon(Glyph.Usage, c, size = 18.dp) },
                            onClick = {},
                        )
                    }
                }
            }
            item(key = "catalog-19") {
                Demo(backdrop, "19 · LoadingIndicators · GlassLoadingIndicator") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        GlassLoadingIndicator(backdrop, size = 48.dp)
                        Text("MaterialShapes 连续变形（36 / 48 / 64dp 三档）", color = ink.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                }
            }
            item(key = "catalog-20") {
                Demo(backdrop, "20 · Menus · GlassDropdownMenu（含嵌套子菜单）") {
                    Box(Modifier.fillMaxWidth()) {
                        SmallAction("打开菜单", backdrop) { menuOpen = true }
                        GlassDropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                            items = listOf(
                                GlassMenuItem("复制", leadingIcon = { Text("⧉", color = ink) }, onClick = {}),
                                GlassMenuItem("分享", onClick = {}),
                                GlassMenuItem(
                                    text = "更多选项",
                                    children = listOf(
                                        GlassMenuItem("另存为", onClick = {}),
                                        GlassMenuItem("导出", onClick = {}),
                                    ),
                                ),
                            ),
                            backdrop = backdrop,
                            modifier = Modifier.padding(top = 52.dp),
                        )
                    }
                }
            }
            item(key = "catalog-21") {
                Demo(backdrop, "21 · NavigationBar · GlassNavigationBar") {
                    GlassNavigationBar(items = navItems, selectedIndex = nav, onSelect = { nav = it }, backdrop = backdrop, modifier = Modifier.fillMaxWidth())
                }
            }
            item(key = "catalog-22") {
                Demo(backdrop, "22 · NavigationDrawer · GlassNavigationDrawer") {
                    SmallAction("打开抽屉", backdrop) { drawerOpen = true }
                }
            }
            item(key = "catalog-23") {
                Demo(backdrop, "23 · NavigationRail · GlassNavigationRail") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlassNavigationRail(
                            items = navItems.take(3),
                            selectedIndex = nav.coerceAtMost(2),
                            onSelect = { nav = it },
                            backdrop = backdrop,
                        )
                        Text("Rail 适合宽屏 / 平板", color = ink.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                }
            }
            item(key = "catalog-24") {
                Demo(backdrop, "24 · NavigationSuiteScaffold · GlassNavigationSuiteScaffold") {
                    Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(18.dp)).background(palette.tint.copy(alpha = 0.18f))) {
                        GlassNavigationSuiteScaffold(
                            items = navItems,
                            selectedIndex = nav,
                            onSelect = { nav = it },
                            backdrop = backdrop,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("内容区（<600dp 显示底部导航栏）", color = ink, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            item(key = "catalog-25") {
                Demo(backdrop, "25 · ProgressIndicators · 线性 / 圆形 / 波浪") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassLinearProgressIndicator(0.62f, palette = palette)
                        GlassLinearProgressIndicator(null, palette = palette)
                        GlassLinearProgressIndicator(0.7f, wavy = true, palette = palette)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            GlassCircularProgressIndicator(0.7f, palette = palette)
                            GlassCircularProgressIndicator(null, palette = palette)
                            GlassCircularProgressIndicator(0.65f, wavy = true, palette = palette)
                        }
                    }
                }
            }
            item(key = "catalog-26") {
                Demo(backdrop, "26 · PullToRefreshIndicators · GlassPullToRefreshBox") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "下拉刷新盒子使用 NestedScroll：内部列表到顶后继续下拉累积距离，超过阈值松手触发 onRefresh；向上滚动不拦截。",
                            color = ink.copy(alpha = 0.72f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                        )
                        SmallAction("打开全屏下拉刷新演示", backdrop) { refreshDemoOpen = true }
                    }
                }
            }
            item(key = "catalog-27") {
                Demo(backdrop, "27 · RadioButtons · GlassRadioButton") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        listOf("A", "B", "C").forEachIndexed { index, label ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GlassRadioButton(selected = radio == index, onClick = { radio = index }, backdrop = backdrop)
                                Text(label, color = ink, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
            item(key = "catalog-28") {
                Demo(backdrop, "28 · ScrollField · GlassScrollField") {
                    GlassScrollField(
                        options = listOf("自动", "低功耗", "高性能"),
                        selectedIndex = scrollFieldIndex,
                        onSelectedChange = { scrollFieldIndex = it },
                        label = "渲染模式",
                        backdrop = backdrop,
                    )
                }
            }
            item(key = "catalog-29") {
                Demo(backdrop, "29 · SearchBars · GlassSearchBar") {
                    GlassSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        backdrop = backdrop,
                        expanded = searchExpanded,
                        onExpandedChange = { searchExpanded = it },
                        placeholder = "搜索",
                        suggestions = listOf("海沫薄荷", "钴潮", "海滩琥珀", "海藻森林"),
                    )
                }
            }
            item(key = "catalog-30") {
                Demo(backdrop, "30 · SegmentedButtons · GlassSegmentedButtons") {
                    GlassSegmentedButtons(
                        options = listOf("轻", "中", "重"),
                        selectedIndex = segmented,
                        onSelect = { segmented = it },
                        backdrop = backdrop,
                    )
                }
            }
            item(key = "catalog-31") {
                Demo(backdrop, "31 · Sliders · GlassSlider（${"%.2f".format(slider)}）") {
                    GlassSlider(value = slider, onValueChange = { slider = it }, backdrop = backdrop)
                }
            }
            item(key = "catalog-32") {
                Demo(backdrop, "32 · Snackbars · GlassSnackbar") {
                    GlassSnackbar("已复制到剪贴板", backdrop, actionLabel = "撤销", onAction = {}, modifier = Modifier.fillMaxWidth())
                }
            }
            item(key = "catalog-33") {
                Demo(backdrop, "33 · SplitButtons · GlassSplitButton") {
                    GlassSplitButton(
                        label = "发送",
                        onClick = {},
                        menuItems = listOf(
                            GlassMenuItem("定时发送", onClick = {}),
                            GlassMenuItem("保存草稿", onClick = {}),
                        ),
                        backdrop = backdrop,
                    )
                }
            }
            item(key = "catalog-34") {
                Demo(backdrop, "34 · Switches · GlassSwitch") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassSwitch(checked = switchOn, onCheckedChange = { switchOn = it }, backdrop = backdrop)
                        Text(if (switchOn) "已开启" else "已关闭", color = ink, fontSize = 13.sp)
                    }
                }
            }
            item(key = "catalog-35") {
                Demo(backdrop, "35 · Tabs · GlassTabs（Primary / Secondary）") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassTabs(listOf("概览", "详情", "设置"), tab, { tab = it }, backdrop = backdrop)
                        GlassTabs(listOf("Primary", "Secondary"), secondaryTab, { secondaryTab = it }, backdrop = backdrop, variant = GlassTabsVariant.Secondary)
                    }
                }
            }
            item(key = "catalog-36") {
                Demo(backdrop, "36 · TextFields · GlassTextField") {
                    GlassTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        label = "标题",
                        placeholder = "输入文字…",
                        leadingIcon = { c -> GlyphIcon(Glyph.Sparkle, c, size = 16.dp) },
                        backdrop = backdrop,
                    )
                }
            }
            item(key = "catalog-37") {
                Demo(backdrop, "37 · TimePickers · GlassTimePicker") {
                    GlassTimePicker(
                        hour = hour,
                        minute = minute,
                        onTimeChange = { h, m -> hour = h; minute = m },
                        backdrop = backdrop,
                        hourIncreaseContentDescription = "增加小时",
                        hourDecreaseContentDescription = "减少小时",
                        minuteIncreaseContentDescription = "增加分钟",
                        minuteDecreaseContentDescription = "减少分钟",
                    )
                }
            }
            item(key = "catalog-38") {
                Demo(backdrop, "38 · ToggleButtons · GlassToggleButton（选中变方形）") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassToggleButton("加粗", toggle, { toggle = it }, backdrop = backdrop, leadingIcon = { c -> GlyphIcon(Glyph.Sparkle, c, size = 16.dp) })
                        Text(if (toggle) "已选中：胶囊→方角形变" else "未选中：胶囊", color = ink.copy(alpha = 0.72f), fontSize = 12.sp)
                    }
                }
            }
            item(key = "catalog-39") {
                Demo(backdrop, "39 · Tooltips · GlassTooltip（点击切换 / 长按显示）") {
                    GlassTooltip(text = "提示：M3E 淡入气泡", backdrop = backdrop) {
                        GlassButton("点我看提示", {}, backdrop, variant = GlassButtonVariant.Tonal, size = GlassComponentSize.Small)
                    }
                }
            }
            item(key = "catalog-40") {
                Demo(backdrop, "40 · TopAppBar · GlassTopAppBar（Large 变体）") {
                    GlassTopAppBar(
                        title = "海盐玻璃",
                        backdrop = backdrop,
                        variant = GlassTopAppBarVariant.Large,
                        navigationIcon = {
                            GlassIconButton({}, backdrop, variant = GlassButtonVariant.Text, icon = { c -> GlyphIcon(Glyph.Home, c, size = 18.dp) })
                        },
                        actions = {
                            GlassIconButton({}, backdrop, variant = GlassButtonVariant.Tonal, icon = { c -> GlyphIcon(Glyph.Search, c, size = 18.dp) })
                        },
                    )
                }
            }
            item(key = "catalog-41") {
                Demo(backdrop, "41 · Transitions · GlassAnimatedContent") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassAnimatedContent(targetState = transitionState, modifier = Modifier.height(44.dp)) { state ->
                            Box(
                                Modifier.clip(RoundedCornerShape(14.dp)).background(palette.tint.copy(alpha = 0.3f)).padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("页面 $state · M3E 淡入 + 滑动", color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        GlassButton("切换状态", { transitionState = (transitionState + 1) % 4 }, backdrop, variant = GlassButtonVariant.Tonal, size = GlassComponentSize.Small)
                    }
                }
            }
}

        // 全屏模态层放在根 Box，避免被目录卡片/滚动区域裁剪
        GlassBottomSheet(visible = sheetOpen, onDismissRequest = { sheetOpen = false }, backdrop = backdrop) {
            Text("玻璃底部抽屉", color = ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Firm 弹簧从底部滑入，遮罩点击关闭。", color = ink.copy(alpha = 0.72f), fontSize = 12.sp)
        }
        GlassSideSheet(visible = sideSheetOpen, onDismissRequest = { sideSheetOpen = false }, backdrop = backdrop, sheetWidth = 280.dp) {
            Text("侧边抽屉", color = ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("从右侧滑入的玻璃面板，点击遮罩关闭。", color = ink.copy(alpha = 0.72f), fontSize = 12.sp)
        }
        GlassDialog(
            visible = dialogOpen,
            onDismissRequest = { dialogOpen = false },
            backdrop = backdrop,
            title = "启用海盐玻璃？",
            confirmText = "应用",
            dismissText = "取消",
        ) {
            Text("独立 Dialog 窗口层：居中玻璃卡片，点击遮罩或按系统返回键关闭。", color = ink.copy(alpha = 0.74f), fontSize = 12.sp)
        }
        GlassNavigationDrawer(
            expanded = drawerOpen,
            onDismissRequest = { drawerOpen = false },
            items = navItems,
            selectedIndex = nav,
            onSelect = { nav = it },
            backdrop = backdrop,
            header = { Text("海盐导航", color = ink, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
        )

        if (refreshDemoOpen) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.36f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        refreshDemoOpen = false
                    },
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(10.dp),
            ) {
                GlassCard(
                    backdrop = backdrop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
                    padding = PaddingValues(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GlassIconButton(
                            onClick = { refreshDemoOpen = false },
                            backdrop = backdrop,
                            variant = GlassButtonVariant.Filled,
                            size = GlassComponentSize.Small,
                            icon = { c -> Text("‹", color = c, fontSize = 22.sp, fontWeight = FontWeight.Bold) },
                        )
                        Text("下拉刷新", color = ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (refreshing) {
                            Text("刷新中…", color = ink.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    GlassPullToRefreshBox(
                        refreshing = refreshing,
                        onRefresh = { refreshing = true },
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth().weight(1f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            repeat(10) { index ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.tint.copy(alpha = 0.14f))
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(Modifier.size(28.dp).clip(CircleShape).background(palette.tintDeep.copy(alpha = 0.35f)))
                                    Column(Modifier.weight(1f)) {
                                        Text("海盐条目 ${index + 1}", color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            if (index == 0) "列表到顶后继续下拉，松手触发刷新" else "可上下滚动 · 不拦截列表滑动",
                                            color = ink.copy(alpha = 0.65f),
                                            fontSize = 11.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Demo(
    @Suppress("UNUSED_PARAMETER") backdrop: GlassBackdrop,
    title: String,
    content: @Composable () -> Unit,
) {
    val palette = GlassTheme.palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.tint.copy(alpha = 0.13f))
            .border(1.dp, palette.rim.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .padding(14.dp),
    ) {
        Text(title, color = palette.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun SmallAction(text: String, backdrop: GlassBackdrop, onClick: () -> Unit) {
    GlassButton(text, onClick, backdrop, variant = GlassButtonVariant.Tonal, size = GlassComponentSize.Small)
}
