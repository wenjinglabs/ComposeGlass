package cn.songxukeji.glass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.graphics.shapes.Morph
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.glassMotionSpec
import cn.songxukeji.glass.seaGlass
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** 玻璃徽标：小圆点（text=null）或数字/文本胶囊。 */
@Composable
fun GlassBadge(
    modifier: Modifier = Modifier,
    text: String? = null,
    palette: GlassPalette = GlassTheme.palette,
) {
    val deep = palette.deepPalette()
    if (text == null) {
        Box(modifier.size(9.dp).clip(CircleShape).background(deep.tint))
    } else {
        Box(
            modifier = modifier
                .height(18.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(deep.tint)
                .padding(horizontal = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Text(text, color = deep.ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** 在内容右上角叠加徽标。 */
@Composable
fun GlassBadgedBox(
    badge: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier) {
        content()
        Box(Modifier.align(Alignment.TopEnd), content = badge)
    }
}

/** 线性进度指示器：progress=null 为不确定态；wavy=true 为 M3E 波浪进度。 */
@Composable
fun GlassLinearProgressIndicator(
    progress: Float?,
    modifier: Modifier = Modifier,
    wavy: Boolean = false,
    palette: GlassPalette = GlassTheme.palette,
) {
    // 仅不确定态运行动画；确定态静态绘制，避免目录中多个进度条持续重绘
    val phase = if (progress == null) {
        val transition = rememberInfiniteTransition(label = "linearProgress")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing)),
            label = "linearPhase",
        )
        value
    } else {
        0f
    }
    val trackWavePath = remember { Path() }
    val activeWavePath = remember { Path() }
    Canvas(modifier.fillMaxWidth().height(if (wavy) 20.dp else 10.dp)) {
        val h = size.height
        val cy = center.y
        val trackColor = palette.tintDeep.copy(alpha = 0.22f)
        val activeColor = palette.tintDeep
        val stroke = Stroke(width = h * if (wavy) 0.38f else 0.55f, cap = StrokeCap.Round)
        if (wavy) {
            fun buildWavePath(target: Path, startX: Float, endX: Float, amp: Float, shift: Float) {
                target.reset()
                val wavelength = size.width * 0.22f
                var x = startX
                var first = true
                while (x <= endX) {
                    val y = cy + sin((x / wavelength) * 2f * PI.toFloat() + shift) * amp
                    if (first) {
                        target.moveTo(x, y)
                        first = false
                    } else {
                        target.lineTo(x, y)
                    }
                    x += 2f
                }
            }
            val amp = 3.2f.dp.toPx()
            if (progress == null) {
                val start = ((phase * 1.4f) - 0.4f) * size.width
                val end = start + size.width * 0.45f
                buildWavePath(trackWavePath, 0f, size.width, amp, 0f)
                drawPath(trackWavePath, trackColor, style = stroke)
                buildWavePath(activeWavePath, maxOf(0f, start), minOf(size.width, end), amp, phase * 10f)
                if (minOf(size.width, end) >= maxOf(0f, start)) {
                    drawPath(activeWavePath, activeColor, style = stroke)
                }
            } else {
                val f = progress.coerceIn(0f, 1f)
                buildWavePath(trackWavePath, 0f, size.width, amp, 0f)
                drawPath(trackWavePath, trackColor, style = stroke)
                buildWavePath(activeWavePath, 0f, size.width * f, amp, 0f)
                drawPath(activeWavePath, activeColor, style = stroke)
            }
        } else {
            drawLine(trackColor, Offset(stroke.width / 2, cy), Offset(size.width - stroke.width / 2, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
            if (progress == null) {
                val seg = size.width * 0.32f
                val start = ((phase * 1.3f) - 0.3f) * size.width
                drawLine(
                    activeColor,
                    Offset(start.coerceIn(0f, size.width - seg) + seg / 2, cy),
                    Offset((start + seg).coerceIn(seg, size.width) - seg / 2, cy),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round,
                )
            } else if (progress > 0f) {
                drawLine(activeColor, Offset(stroke.width / 2, cy), Offset(maxOf(stroke.width / 2, size.width * progress.coerceIn(0f, 1f)), cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
        }
    }
}

/** 圆形进度指示器：progress=null 为不确定旋转；wavy=true 为 M3E 波浪环。 */
@Composable
fun GlassCircularProgressIndicator(
    progress: Float?,
    modifier: Modifier = Modifier,
    wavy: Boolean = false,
    palette: GlassPalette = GlassTheme.palette,
) {
    // 仅不确定态旋转；确定态固定从 12 点方向起画
    val rotation = if (progress == null) {
        val transition = rememberInfiniteTransition(label = "circularProgress")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
            label = "rotation",
        )
        value
    } else {
        0f
    }
    val wavyPath = remember { Path() }
    Canvas(modifier.size(44.dp)) {
        val strokeWidth = size.minDimension * 0.13f
        val radius = (size.minDimension - strokeWidth) / 2f
        val trackColor = palette.tintDeep.copy(alpha = 0.22f)
        val activeColor = palette.tintDeep
        drawCircle(trackColor, radius = radius, style = Stroke(width = strokeWidth))
        val fraction = progress?.coerceIn(0f, 1f) ?: 0.28f
        val startAngle = if (progress == null) rotation else -90f
        val sweep = fraction * 360f
        if (wavy) {
            val steps = 48
            wavyPath.reset()
            for (i in 0..steps) {
                val a = ((startAngle + sweep * i / steps) * PI / 180f).toFloat()
                val wobble = 1f + 0.07f * sin(a * 9f + rotation / 30f)
                val x = center.x + cos(a) * radius * wobble
                val y = center.y + sin(a) * radius * wobble
                if (i == 0) wavyPath.moveTo(x, y) else wavyPath.lineTo(x, y)
            }
            drawPath(wavyPath, activeColor, style = Stroke(width = strokeWidth * 1.2f, cap = StrokeCap.Round))
        } else {
            drawArc(
                color = activeColor,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
    }
}

/** M3E Loading Indicator：在 MaterialShapes 之间连续变形（圆形→四瓣→七瓣→胶囊循环）。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GlassLoadingIndicator(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 48.dp,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val shapes = remember {
        val list = listOf(
            MaterialShapes.Circle,
            MaterialShapes.Cookie4Sided,
            MaterialShapes.Cookie7Sided,
            MaterialShapes.Pill,
            MaterialShapes.Sunny,
        )
        List(list.size) { i -> Morph(list[i], list[(i + 1) % list.size]) }
    }
    val transition = rememberInfiniteTransition(label = "loadingIndicator")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 2200, easing = LinearEasing)),
        label = "loadingMorph",
    )
    val total = shapes.size
    val scaled = t * total
    val index = scaled.toInt().coerceIn(0, total - 1)
    val local = scaled - index
    val shape = GlassMorphShape(shapes[index], local)
    val deep = palette.deepPalette()
    Box(
        modifier = modifier
            .size(size)
            .seaGlass(
                backdrop = backdrop,
                style = style.deepButton().copy(cornerRadius = size / 2),
                palette = deep,
                shape = shape,
            ),
    )
}

/** 玻璃 Snackbar：深色玻璃条 + 动作按钮。 */
@Composable
fun GlassSnackbar(
    message: String,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val deep = palette.deepPalette()
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        style = style.deepButton().copy(cornerRadius = 16.dp, tintDensity = 0.78f, shadowRadius = 14.dp, shadowAlpha = 0.2f),
        palette = deep,
        shape = RoundedCornerShape(16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassLabel(message, deep.ink, fontSize = 14, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f, fill = false))
            if (actionLabel != null && onAction != null) {
                GlassPlainPress(onClick = onAction) {
                    Box(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        GlassLabel(actionLabel, deep.ink, fontSize = 14, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** 玻璃 Tooltip：点击内容切换提示气泡。 */
@Composable
fun GlassTooltip(
    text: String,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableFloatStateOf(0f) }
    Box(
        modifier.pointerInput(Unit) {
            // 在 Initial 阶段旁路观察点击：不消费事件，内部按钮仍可正常点击；
            // 滑动超过 touchSlop 视为滚动，不切换提示。
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                var moved = false
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) moved = true
                    if (!change.pressed) {
                        if (!moved) {
                            val longPress = change.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis
                            visible = when {
                                longPress -> 1f
                                visible > 0.5f -> 0f
                                else -> 1f
                            }
                        }
                        break
                    }
                }
            }
        },
    ) {
        content()
        AnimatedVisibility(
            visible = visible > 0.5f,
            enter = fadeIn(glassMotionSpec(GlassMotion.expressiveFastEffects())),
            exit = fadeOut(glassMotionSpec(GlassMotion.expressiveFastEffects())),
            modifier = Modifier.align(Alignment.TopCenter).offset(y = (-34).dp),
        ) {
            GlassSurface(
                backdrop = backdrop,
                style = style.subtleSurface().copy(cornerRadius = 8.dp, tintDensity = 0.36f, shadowAlpha = 0.14f),
                palette = palette,
                shape = RoundedCornerShape(8.dp),
            ) {
                Box(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    GlassLabel(text, palette.ink, fontSize = 12, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

/** 下拉刷新容器：下拉显示玻璃进度环，超过阈值松手触发 onRefresh。 */
@Composable
fun GlassPullToRefreshBox(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    content: @Composable BoxScope.() -> Unit,
) {
    val threshold = 90.dp
    var pull by remember { mutableFloatStateOf(0f) }
    val currentOnRefresh by rememberUpdatedState(onRefresh)
    val density = LocalDensity.current
    val thresholdPx = with(density) { threshold.toPx() }
    val maxPullPx = thresholdPx * 1.6f
    val nestedScroll = remember(thresholdPx, maxPullPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // 向上滚动时立刻收起下拉态，其余滚动全部交还给列表
                if (source == NestedScrollSource.UserInput && available.y < 0f) pull = 0f
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                // 仅当内部列表已经到顶、仍有向下过卷时才累计下拉距离，并吃掉这段过卷，
                // 避免外层页面同时滚动；向上滚动则原样放行给外层。
                if (source == NestedScrollSource.UserInput && available.y > 0f && !refreshing) {
                    pull = (pull + available.y * 0.5f).coerceIn(0f, maxPullPx)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pull >= thresholdPx) currentOnRefresh()
                pull = 0f
                return Velocity.Zero
            }
        }
    }
    val indicatorVisible = pull > 0f || refreshing
    val indicatorScale by animateFloatAsState(
        targetValue = if (indicatorVisible) 1f else 0f,
        animationSpec = glassMotionSpec(GlassMotion.expressiveFastSpatial()),
        label = "ptrScale",
    )
    Box(modifier.nestedScroll(nestedScroll)) {
        Box(
            Modifier.graphicsLayer {
                translationY = if (refreshing) threshold.toPx() * 0.6f else pull
            },
            content = content,
        )
        if (indicatorVisible || indicatorScale > 0.05f) {
            GlassSurface(
                backdrop = backdrop,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(42.dp)
                    .graphicsLayer {
                        translationY = 8.dp.toPx() + pull / 2f
                        scaleX = indicatorScale
                        scaleY = indicatorScale
                    },
                style = style.subtleSurface().copy(cornerRadius = 21.dp, tintDensity = 0.3f),
                palette = palette,
                shape = CircleShape,
            ) {
                if (refreshing) {
                    GlassCircularProgressIndicator(progress = null, modifier = Modifier.size(24.dp), palette = palette)
                } else {
                    Canvas(Modifier.size(22.dp)) {
                        val s = size.minDimension
                        drawArc(
                            color = palette.tintDeep,
                            startAngle = -90f,
                            sweepAngle = 360f * (pull / threshold.toPx()).coerceIn(0f, 1f),
                            useCenter = false,
                            style = Stroke(width = s * 0.12f, cap = StrokeCap.Round),
                        )
                    }
                }
            }
        }
    }
}
