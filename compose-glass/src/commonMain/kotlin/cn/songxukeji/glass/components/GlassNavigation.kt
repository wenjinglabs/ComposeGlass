package cn.songxukeji.glass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassJelly
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.glassJellyPress
import cn.songxukeji.glass.glassMotionSpec
import cn.songxukeji.glass.seaGlass

enum class GlassTopAppBarVariant { Small, CenterAligned, Medium, Large }
enum class GlassTabsVariant { Primary, Secondary }

/** 玻璃顶栏：Small / CenterAligned / Medium / Large 四种 M3E 布局。 */
@Composable
fun GlassTopAppBar(
    title: String,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    variant: GlassTopAppBarVariant = GlassTopAppBarVariant.Small,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val ink = palette.ink
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier.fillMaxWidth(),
        style = style.cardSurface().copy(cornerRadius = 24.dp, tintDensity = 0.30f),
        palette = palette,
        shape = RoundedCornerShape(24.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
            if (variant == GlassTopAppBarVariant.CenterAligned) {
                Box(Modifier.fillMaxWidth()) {
                    navigationIcon?.invoke()
                    GlassLabel(
                        text = title,
                        color = ink,
                        fontSize = 18,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) { actions() }
                }
            } else if (variant == GlassTopAppBarVariant.Small) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    navigationIcon?.invoke()
                    GlassLabel(
                        text = title,
                        color = ink,
                        fontSize = 18,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) { actions() }
                }
            } else {
                // Medium / Large：首行仅导航与操作，标题下移到第二行（M3 规范，避免重复标题与图标）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    navigationIcon?.invoke()
                    Spacer(Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) { actions() }
                }
                Spacer(Modifier.height(if (variant == GlassTopAppBarVariant.Medium) 8.dp else 14.dp))
                GlassLabel(
                    text = title,
                    color = ink,
                    fontSize = if (variant == GlassTopAppBarVariant.Large) 28 else 22,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** 玻璃底栏（BottomAppBar）：横向操作区。 */
@Composable
fun GlassBottomAppBar(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    content: @Composable RowScope.() -> Unit,
) {
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier.fillMaxWidth(),
        style = style.cardSurface().copy(cornerRadius = 24.dp, tintDensity = 0.26f),
        palette = palette,
        shape = RoundedCornerShape(24.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            content = content,
        )
    }
}

/** 玻璃底部导航栏：选中胶囊 + 效果弹簧背景 + 果冻按压。 */
@Composable
fun GlassNavigationBar(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        style = style.cardSurface().copy(cornerRadius = 30.dp, tintDensity = 0.30f, shadowRadius = 18.dp, shadowAlpha = 0.18f),
        palette = palette,
        shape = RoundedCornerShape(30.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val isSelected = selected
                val interaction = remember { MutableInteractionSource() }
                val bg by animateColorAsState(
                    targetValue = if (selected) palette.ink.copy(alpha = 0.14f) else Color.Transparent,
                    animationSpec = glassMotionSpec(GlassMotion.expressiveDefaultEffects()),
                    label = "navBarBg",
                )
                val contentColor = palette.ink.copy(alpha = if (selected) 1f else 0.74f)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .glassJellyPress(interaction, pressedTint = palette.tint, shape = RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(bg)
                        .clickable(interactionSource = interaction, indication = null) { onSelect(index) }
                        .semantics {
                            this.role = Role.Tab
                            this.selected = isSelected
                        }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Box {
                        item.icon(selected)
                        if (item.badge != null) GlassBadge(text = item.badge, modifier = Modifier.align(Alignment.TopEnd).padding(start = 14.dp))
                    }
                    GlassLabel(item.label, contentColor, fontSize = 11, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

/** 玻璃导航轨（NavigationRail）：纵向导航 + 顶部 header 插槽。 */
@Composable
fun GlassNavigationRail(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        style = style.cardSurface().copy(cornerRadius = 30.dp, tintDensity = 0.30f, shadowRadius = 18.dp, shadowAlpha = 0.18f),
        palette = palette,
        shape = RoundedCornerShape(30.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            header?.invoke()
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val isSelected = selected
                val interaction = remember { MutableInteractionSource() }
                val bg by animateColorAsState(
                    targetValue = if (selected) palette.ink.copy(alpha = 0.14f) else Color.Transparent,
                    animationSpec = glassMotionSpec(GlassMotion.expressiveDefaultEffects()),
                    label = "navRailBg",
                )
                Column(
                    modifier = Modifier
                        .width(64.dp)
                        .glassJellyPress(interaction, pressedTint = palette.tint, shape = RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(bg)
                        .clickable(interactionSource = interaction, indication = null) { onSelect(index) }
                        .semantics {
                            this.role = Role.Tab
                            this.selected = isSelected
                        }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    item.icon(selected)
                    GlassLabel(item.label, palette.ink.copy(alpha = if (selected) 1f else 0.74f), fontSize = 11)
                }
            }
        }
    }
}

/** 模态导航抽屉：左侧玻璃面板（Firm 弹簧入场）+ 半透明遮罩。 */
@Composable
fun GlassNavigationDrawer(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    Box(modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismissRequest),
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = slideInHorizontally(animationSpec = glassMotionSpec(GlassJelly.firm<IntOffset>())) { -it },
            exit = slideOutHorizontally(animationSpec = glassMotionSpec(GlassMotion.expressiveFastSpatial())) { -it },
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            GlassSurface(
                backdrop = backdrop,
                modifier = Modifier.width(280.dp).fillMaxHeight().padding(8.dp),
                style = style.cardSurface().copy(cornerRadius = 28.dp, tintDensity = 0.42f),
                palette = palette,
                shape = RoundedCornerShape(28.dp),
                contentAlignment = Alignment.TopStart,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    header?.invoke()
                    items.forEachIndexed { index, item ->
                        val selected = index == selectedIndex
                        val isSelected = selected
                        val interaction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassJellyPress(interaction, pressedTint = palette.tint, shape = RoundedCornerShape(22.dp))
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (selected) palette.ink.copy(alpha = 0.14f) else Color.Transparent)
                                .clickable(interactionSource = interaction, indication = null) {
                                    onSelect(index)
                                    onDismissRequest()
                                }
                                .semantics {
                                    this.role = Role.Tab
                                    this.selected = isSelected
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item.icon(selected)
                            GlassLabel(item.label, palette.ink, fontSize = 15, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

/** 自适应导航脚手架：宽度 < 600dp 用底部导航栏，否则用导航轨 + 内容。 */
@Composable
fun GlassNavigationSuiteScaffold(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    content: @Composable (PaddingValues) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        if (maxWidth < 600.dp) {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) { content(PaddingValues(0.dp)) }
                GlassNavigationBar(
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelect = onSelect,
                    backdrop = backdrop,
                    palette = palette,
                    style = style,
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                )
            }
        } else {
            Row(Modifier.fillMaxSize()) {
                GlassNavigationRail(
                    items = items,
                    selectedIndex = selectedIndex,
                    onSelect = onSelect,
                    backdrop = backdrop,
                    palette = palette,
                    style = style,
                    modifier = Modifier.padding(10.dp),
                )
                Box(Modifier.weight(1f).fillMaxHeight()) { content(PaddingValues(0.dp)) }
            }
        }
    }
}

/** 玻璃标签页：Primary（玻璃胶囊底 + 选中深色指示）/ Secondary（下划线指示）。 */
@Composable
fun GlassTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    variant: GlassTabsVariant = GlassTabsVariant.Primary,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val deep = palette.deepPalette()
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        style = style.subtleSurface().copy(cornerRadius = 24.dp, tintDensity = 0.14f),
        palette = palette,
        shape = RoundedCornerShape(24.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                val isSelected = selected
                val interaction = remember { MutableInteractionSource() }
                val bg by animateColorAsState(
                    targetValue = if (selected && variant == GlassTabsVariant.Primary) deep.tint.copy(alpha = 0.9f) else Color.Transparent,
                    animationSpec = glassMotionSpec(GlassMotion.expressiveDefaultEffects()),
                    label = "tabPill",
                )
                val contentColor = when {
                    selected && variant == GlassTabsVariant.Primary -> deep.ink
                    selected -> palette.ink
                    else -> palette.ink.copy(alpha = 0.72f)
                }
                Box(
                    modifier = Modifier
                        .glassJellyPress(interaction, pressedTint = palette.tint, shape = RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(bg)
                        .clickable(interactionSource = interaction, indication = null) { onSelect(index) }
                        .semantics {
                            this.role = Role.Tab
                            this.selected = isSelected
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    GlassLabel(
                        text = tab,
                        color = contentColor,
                        fontSize = 14,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                    if (selected && variant == GlassTabsVariant.Secondary) {
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(top = 22.dp)
                                .width(20.dp)
                                .height(3.dp)
                                .background(palette.tintDeep, RoundedCornerShape(50)),
                        )
                    }
                }
            }
        }
    }
}
