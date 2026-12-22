package cn.songxukeji.glass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassJelly
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.glassMotionSpec

enum class GlassCardVariant { Filled, Elevated, Outlined }

/** 玻璃卡片：Filled / Elevated / Outlined 三变体，可选点击（果冻按压）。 */
@Composable
fun GlassCard(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    variant: GlassCardVariant = GlassCardVariant.Filled,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val surfaceStyle = when (variant) {
        GlassCardVariant.Filled -> style.cardSurface()
        GlassCardVariant.Elevated -> style.cardSurface().copy(shadowRadius = 24.dp, shadowAlpha = 0.24f, tintDensity = 0.34f)
        GlassCardVariant.Outlined -> style.subtleSurface().copy(tintDensity = 0.12f, rimGlow = 0.95f, shadowAlpha = 0.04f)
    }
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        style = surfaceStyle,
        palette = palette,
        shape = RoundedCornerShape(24.dp),
        onClick = onClick,
        jelly = false,
        contentAlignment = Alignment.TopStart,
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}

/** 玻璃分隔线。 */
@Composable
fun GlassDivider(
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    thickness: Dp = 1.dp,
) {
    Box(modifier.fillMaxWidth().height(thickness).background(palette.ink.copy(alpha = 0.12f)))
}

/** 玻璃列表项：标题 + 辅助文案 + 前后图标插槽，可点击。 */
@Composable
fun GlassListItem(
    title: String,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val ink = palette.ink
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier.fillMaxWidth(),
        style = style.subtleSurface().copy(cornerRadius = 16.dp, tintDensity = 0.14f, shadowAlpha = 0.06f),
        palette = palette,
        shape = RoundedCornerShape(16.dp),
        onClick = onClick,
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            leadingIcon?.invoke(ink.copy(alpha = 0.8f))
            Column(Modifier.weight(1f)) {
                GlassLabel(title, ink, fontSize = 15, fontWeight = FontWeight.SemiBold)
                if (supporting != null) {
                    GlassLabel(supporting, ink.copy(alpha = 0.64f), fontSize = 12, fontWeight = FontWeight.Normal)
                }
            }
            trailingIcon?.invoke(ink.copy(alpha = 0.7f))
        }
    }
}

/** 玻璃列表容器（带分隔线的多个玻璃项）。 */
@Composable
fun GlassList(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    content: @Composable ColumnScope.() -> Unit,
) {
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        style = style.cardSurface().copy(tintDensity = 0.18f),
        palette = palette,
        shape = RoundedCornerShape(24.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp), content = content)
    }
}

/** 玻璃轮播（Carousel）：HorizontalPager + 指示点。 */
@Composable
fun GlassCarousel(
    pageCount: Int,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    pageContent: @Composable (Int) -> Unit,
) {
    val state = rememberPagerState(pageCount = { pageCount })
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassSurface(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth().height(150.dp),
            style = style.cardSurface().copy(cornerRadius = 24.dp, tintDensity = 0.26f),
            palette = palette,
            shape = RoundedCornerShape(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            HorizontalPager(state = state, modifier = Modifier.fillMaxSize()) { page ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { pageContent(page) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(pageCount) { index ->
                val selected = state.currentPage == index
                Box(
                    Modifier
                        .height(6.dp)
                        .width(if (selected) 18.dp else 6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.ink.copy(alpha = if (selected) 0.8f else 0.28f)),
                )
            }
        }
    }
}

/**
 * 模态底部抽屉：独立 [Dialog] 窗口层（`usePlatformDefaultWidth = false`）。
 *
 * - 任意位置调用均可全屏覆盖，不再占用父布局空间，也无需调用方手动放到根 `Box`。
 * - 支持系统返回键 / 遮罩点击关闭；仅在 `visible = true` 或退场动画未结束时挂载。
 * - 保留 Firm 弹簧滑入、`expressiveFastSpatial` 滑出与顶部拖拽把手外观。
 * - 玻璃面板继续使用传入的 [backdrop]；若平台在独立窗口上无法采样主窗口内容，
 *   Dialog 的遮罩与海盐渐变/亮边仍会保持面板清晰可读且不崩溃。
 */
@Composable
fun GlassBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrimState = remember { MutableTransitionState(false) }
    val panelState = remember { MutableTransitionState(false) }
    scrimState.targetState = visible
    panelState.targetState = visible
    if (scrimState.currentState || scrimState.targetState || panelState.currentState || panelState.targetState) {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(modifier.fillMaxSize()) {
                AnimatedVisibility(
                    visibleState = scrimState,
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
                    visibleState = panelState,
                    enter = slideInVertically(animationSpec = glassMotionSpec(GlassJelly.firm<IntOffset>())) { it },
                    exit = slideOutVertically(animationSpec = glassMotionSpec(GlassMotion.expressiveFastSpatial())) { it },
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    GlassSurface(
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth(),
                        style = style.cardSurface().copy(tintDensity = 0.42f, shadowRadius = 22.dp, shadowAlpha = 0.24f),
                        palette = palette,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                                .padding(horizontal = 18.dp)
                                .padding(top = 10.dp, bottom = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(Modifier.width(36.dp).height(4.dp).clip(RoundedCornerShape(50)).background(palette.ink.copy(alpha = 0.24f)))
                            Spacer(Modifier.height(14.dp))
                            Column(Modifier.fillMaxWidth(), content = content)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 玻璃对话框：独立 [Dialog] 窗口层（`usePlatformDefaultWidth = false`），仅 `visible = true` 时挂载。
 *
 * - 不再占用父布局，无需调用方手动挂到根 `Box`；全屏居中显示玻璃卡片。
 * - 点击遮罩或系统返回键触发 [onDismissRequest]。
 * - [dismissOnConfirm] 为 `true`（默认）时，点击确认按钮会先调用 [onConfirm] 再调用 [onDismissRequest]；
 *   为 `false` 时只调用 [onConfirm]，便于做校验后由调用方决定是否关闭。
 * - 玻璃面板继续使用传入的 [backdrop]；在独立窗口无法跨窗口采样主窗口内容时，
 *   Dialog 遮罩与海盐染色/亮边仍能保持清晰可读且不崩溃。
 */
@Composable
fun GlassDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    title: String? = null,
    confirmText: String = "Confirm",
    dismissText: String? = "Cancel",
    onConfirm: () -> Unit = {},
    dismissOnConfirm: Boolean = true,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.32f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismissRequest),
            )
            GlassSurface(
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.Center).padding(24.dp).fillMaxWidth(),
                style = style.cardSurface().copy(cornerRadius = 28.dp, tintDensity = 0.44f, shadowRadius = 24.dp, shadowAlpha = 0.24f),
                palette = palette,
                shape = RoundedCornerShape(28.dp),
                contentAlignment = Alignment.TopStart,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (title != null) GlassLabel(title, palette.ink, fontSize = 19, fontWeight = FontWeight.Bold)
                    content()
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                        if (dismissText != null) {
                            GlassButton(text = dismissText, onClick = onDismissRequest, backdrop = backdrop, variant = GlassButtonVariant.Text, palette = palette, style = style)
                        }
                        GlassButton(
                            text = confirmText,
                            onClick = {
                                onConfirm()
                                if (dismissOnConfirm) onDismissRequest()
                            },
                            backdrop = backdrop,
                            variant = GlassButtonVariant.Filled,
                            palette = palette,
                            style = style,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 模态侧边抽屉（SideSheet）：独立 [Dialog] 窗口层（`usePlatformDefaultWidth = false`），从右侧滑入。
 *
 * - 任意位置调用均可全屏覆盖且不占父布局，无需手动放到根 `Box`；支持系统返回键 / 遮罩关闭。
 * - 仅在 `visible = true` 或退场动画未结束时挂载，保留 Firm 弹簧入场与 fast spatial 退场。
 * - 玻璃面板继续使用传入的 [backdrop]，跨窗口采样不可用时仍保持清晰可读且不崩溃。
 */
@Composable
fun GlassSideSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    sheetWidth: Dp = 300.dp,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrimState = remember { MutableTransitionState(false) }
    val panelState = remember { MutableTransitionState(false) }
    scrimState.targetState = visible
    panelState.targetState = visible
    if (scrimState.currentState || scrimState.targetState || panelState.currentState || panelState.targetState) {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(modifier.fillMaxSize()) {
                AnimatedVisibility(
                    visibleState = scrimState,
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
                    visibleState = panelState,
                    enter = slideInHorizontally(animationSpec = glassMotionSpec(GlassJelly.firm<IntOffset>())) { it },
                    exit = slideOutHorizontally(animationSpec = glassMotionSpec(GlassMotion.expressiveFastSpatial())) { it },
                    modifier = Modifier.align(Alignment.CenterEnd),
                ) {
                    GlassSurface(
                        backdrop = backdrop,
                        modifier = Modifier.width(sheetWidth).fillMaxSize().padding(8.dp),
                        style = style.cardSurface().copy(cornerRadius = 28.dp, tintDensity = 0.42f, shadowRadius = 22.dp, shadowAlpha = 0.24f),
                        palette = palette,
                        shape = RoundedCornerShape(28.dp),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                                .padding(18.dp),
                            content = content,
                        )
                    }
                }
            }
        }
    }
}
