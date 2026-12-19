package cn.songxukeji.glass.sample.ui.tideglass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassJelly
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.LocalGlassMotionEnabled
import cn.songxukeji.glass.glassJellyPress
import cn.songxukeji.glass.glassMotionSpec
import cn.songxukeji.glass.seaGlass

/** Tideglass 背景：ground 基色 + 四个柔和色池 + 对应场景的浅色纹理。 */
@Composable
fun TideglassBackground(
    modifier: Modifier,
    brand: TideglassBrand,
    pattern: TideglassPattern,
) {
    Box(modifier.background(brand.ground)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            fun pool(center: Offset, radius: Float, color: Color, alpha: Float) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
            }

            pool(Offset(w * 0.12f, h * 0.10f), w * 0.85f, brand.tint, 0.30f)
            pool(Offset(w * 0.95f, h * 0.28f), w * 0.70f, brand.rimA, 0.60f)
            pool(Offset(w * 0.85f, h * 0.85f), w * 0.75f, brand.rimC, 0.50f)
            pool(Offset(w * 0.10f, h * 0.72f), w * 0.70f, brand.rimB, 0.32f)

            when (pattern) {
                TideglassPattern.Contour -> drawContourPattern(brand)
                TideglassPattern.Fish -> drawFishPattern(brand)
                TideglassPattern.Warm -> drawWarmPattern(brand)
            }
        }
    }
}

private fun DrawScope.drawContourPattern(brand: TideglassBrand) {
    val color = brand.tint.copy(alpha = 0.16f)
    val stroke = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
    val w = size.width
    val h = size.height
    val centers = listOf(
        Offset(w * 0.85f, h * 0.18f),
        Offset(w * 0.08f, h * 0.55f),
        Offset(w * 0.78f, h * 0.82f),
    )
    centers.forEachIndexed { index, c ->
        val base = w * (0.16f + 0.02f * index)
        for (ring in 0..3) {
            val r = base + ring * w * 0.085f
            val path = Path().apply {
                val points = 28
                for (i in 0..points) {
                    val a = i.toFloat() / points * 2f * Math.PI.toFloat()
                    val wobble = 1f + 0.13f * kotlin.math.sin(a * 3f + ring * 0.9f + index) +
                        0.06f * kotlin.math.cos(a * 5f - ring)
                    val x = c.x + kotlin.math.cos(a) * r * wobble
                    val y = c.y + kotlin.math.sin(a) * r * wobble * 0.72f
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(path, color, style = stroke)
        }
    }
}

private fun DrawScope.drawFishPattern(brand: TideglassBrand) {
    val line = brand.deep.copy(alpha = 0.12f)
    val stroke = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val w = size.width
    val h = size.height
    val cell = w * 0.24f
    var row = 0
    var y = h * 0.04f
    while (y < h) {
        var x = if (row % 2 == 0) -cell * 0.3f else cell * 0.3f
        while (x < w + cell) {
            // fish body
            val body = Path().apply {
                moveTo(x, y)
                quadraticTo(x + cell * 0.22f, y - cell * 0.14f, x + cell * 0.44f, y)
                quadraticTo(x + cell * 0.22f, y + cell * 0.14f, x, y)
            }
            drawPath(body, line, style = stroke)
            drawLine(line, Offset(x, y), Offset(x - cell * 0.12f, y - cell * 0.10f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawLine(line, Offset(x, y), Offset(x - cell * 0.12f, y + cell * 0.10f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            // small wave between fish
            val wave = Path().apply {
                val wx = x + cell * 0.62f
                val wy = y + cell * 0.16f
                moveTo(wx, wy)
                quadraticTo(wx + cell * 0.08f, wy - cell * 0.07f, wx + cell * 0.16f, wy)
                quadraticTo(wx + cell * 0.24f, wy + cell * 0.07f, wx + cell * 0.32f, wy)
            }
            drawPath(wave, line, style = stroke)
            x += cell
        }
        row++
        y += h * 0.115f
    }
}

private fun DrawScope.drawWarmPattern(brand: TideglassBrand) {
    val color = brand.tint.copy(alpha = 0.14f)
    val stroke = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
    val w = size.width
    val h = size.height
    val cx = w * 0.82f
    val cy = h * 0.16f
    for (ring in 0..5) {
        val r = w * (0.10f + ring * 0.09f)
        val path = Path().apply {
            val points = 24
            for (i in 0..points) {
                val a = i.toFloat() / points * 2f * Math.PI.toFloat()
                val wobble = 1f + 0.10f * kotlin.math.sin(a * 4f + ring)
                val x = cx + kotlin.math.cos(a) * r * wobble
                val y = cy + kotlin.math.sin(a) * r * wobble
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(path, color, style = stroke)
    }
    // faint horizontal waves near bottom
    var y = h * 0.78f
    var i = 0
    while (y < h) {
        val path = Path().apply {
            moveTo(-w * 0.1f, y)
            var x = -w * 0.1f
            var up = true
            while (x < w * 1.1f) {
                val nx = x + w * 0.18f
                quadraticTo(x + w * 0.09f, y + (if (up) -10f else 10f), nx, y)
                x = nx
                up = !up
            }
        }
        drawPath(path, brand.tint.copy(alpha = 0.10f), style = stroke)
        y += h * 0.07f
        i++
    }
}

/** 圆形磨砂按钮（图标按钮）。 */
@Composable
fun TideCircleButton(
    backdrop: GlassBackdrop,
    brand: TideglassBrand,
    glyph: TideGlyph,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    onClick: (() -> Unit)? = null,
    deep: Boolean = false,
) {
    val style = tideDeepStyle(cornerRadius = size / 2, shadowRadius = 8.dp, shadowAlpha = 0.14f)
        .copy(frostRadius = 8.dp, tintDensity = 0.88f)
    val palette = if (deep) brand.deepPalette else brand.cardPalette
    val iconColor = if (deep) Color.White else brand.ink
    val shape = CircleShape
    val interaction = remember { MutableInteractionSource() }
    val base = modifier.size(size)
        .then(
            if (onClick != null) {
                Modifier
                    .glassJellyPress(interaction, pressedTint = brand.tint, shape = shape)
                    .clip(shape)
                    .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            } else {
                Modifier
            }
        )
        .seaGlass(
            backdrop = backdrop,
            style = if (deep) style else tideCardStyle(cornerRadius = size / 2, tintDensity = 0.16f, shadowRadius = 8.dp, shadowAlpha = 0.12f),
            palette = palette,
            shape = shape,
        )
    Box(base, contentAlignment = Alignment.Center) {
        TideIcon(glyph, iconColor, size = size * 0.46f)
    }
}

@Composable
fun TideAvatar(
    text: String,
    brand: TideglassBrand,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    ring: Boolean = false,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(brand.rimA)
            .then(
                if (ring) {
                    Modifier.background(brand.rimA)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = brand.ink, fontSize = (size.value * 0.3f).sp, fontWeight = FontWeight.SemiBold)
    }
}

/** 玻璃卡片：统一走 Modifier.seaGlass 的哑光阅读材质。 */
@Composable
fun TideCard(
    backdrop: GlassBackdrop,
    brand: TideglassBrand,
    modifier: Modifier = Modifier,
    style: GlassStyle = tideCardStyle(cornerRadius = 26.dp),
    palette: GlassPalette = brand.cardPalette,
    shape: Shape = RoundedCornerShape(style.cornerRadius),
    padding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .glassJellyPress(interaction, intensity = 0.8f)
                        .clip(shape)
                        .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .seaGlass(backdrop = backdrop, style = style, palette = palette, shape = shape)
            .padding(padding),
        content = content,
    )
}

/** 玻璃 Box（用于底层容器、插槽等）。 */
@Composable
fun TideGlassBox(
    backdrop: GlassBackdrop,
    brand: TideglassBrand,
    modifier: Modifier = Modifier,
    style: GlassStyle = tideCardStyle(cornerRadius = 26.dp),
    palette: GlassPalette = brand.cardPalette,
    shape: Shape = RoundedCornerShape(style.cornerRadius),
    contentAlignment: Alignment = Alignment.TopStart,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .glassJellyPress(interaction, intensity = 0.9f)
                        .clip(shape)
                        .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .seaGlass(backdrop = backdrop, style = style, palette = palette, shape = shape),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/** 分段控件：玻璃底 + 共享选中 blob（Tideglass Glide 弹簧滑动）+ 每项果冻按压。 */
@Composable
fun TideSegmented(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    brand: TideglassBrand,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
) {
    val containerStyle = tideCardStyle(cornerRadius = height / 2, tintDensity = 0.10f, shadowRadius = 10.dp, shadowAlpha = 0.10f)
    val blobStyle = tideDeepStyle(cornerRadius = (height - 8.dp) / 2, shadowRadius = 6.dp, shadowAlpha = 0.10f)
        .copy(tintDensity = 0.26f, thickness = 5.dp, rimGlow = 0.45f)
    val density = LocalDensity.current
    val motionEnabled = LocalGlassMotionEnabled.current
    var rowWidthPx by remember { mutableIntStateOf(0) }
    val count = options.size.coerceAtLeast(1)
    val itemWidthPx = rowWidthPx / count
    val indicatorOffset by animateIntOffsetAsState(
        targetValue = IntOffset(itemWidthPx * selectedIndex.coerceIn(0, count - 1), 0),
        animationSpec = if (motionEnabled) GlassJelly.glide() else tween(150),
        label = "segIndicatorOffset",
    )
    Box(
        modifier = modifier
            .seaGlass(
                backdrop = backdrop,
                style = containerStyle,
                palette = brand.cardPalette,
                shape = RoundedCornerShape(height / 2),
            )
            .padding(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height - 8.dp)
                .onSizeChanged { rowWidthPx = it.width },
        ) {
            if (itemWidthPx > 0) {
                Box(
                    modifier = Modifier
                        .offset { indicatorOffset }
                        .width(with(density) { itemWidthPx.toDp() })
                        .height(height - 8.dp)
                        .seaGlass(
                            backdrop = backdrop,
                            style = blobStyle,
                            palette = brand.cardPalette,
                            shape = RoundedCornerShape((height - 8.dp) / 2),
                        ),
                )
            }
            Row(Modifier.fillMaxWidth()) {
                options.forEachIndexed { index, option ->
                    val selected = index == selectedIndex
                    val interaction = remember { MutableInteractionSource() }
                    val textColor by animateColorAsState(
                        targetValue = if (selected) brand.ink else brand.inkSoft,
                        animationSpec = glassMotionSpec(GlassMotion.expressiveDefaultEffects()),
                        label = "segTextColor",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(height - 8.dp)
                            .glassJellyPress(interaction, pressedTint = brand.tint, shape = RoundedCornerShape((height - 8.dp) / 2))
                            .clip(RoundedCornerShape((height - 8.dp) / 2))
                            .clickable(interactionSource = interaction, indication = null) { onSelect(index) }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option,
                            color = textColor,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** 小胶囊（chip / 标签）：选中/未选中用效果弹簧过渡 tint 与 ink，按压走果冻档位。 */
@Composable
fun TideChip(
    text: String,
    backdrop: GlassBackdrop,
    brand: TideglassBrand,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    leadingGlyph: TideGlyph? = null,
    tintDensity: Float = if (selected) 0.42f else 0.12f,
    palette: GlassPalette = brand.cardPalette,
    ink: Color = brand.ink,
) {
    val animatedDensity by animateFloatAsState(
        targetValue = tintDensity,
        animationSpec = glassMotionSpec(GlassMotion.expressiveFastEffects()),
        label = "chipTintDensity",
    )
    val animatedInk by animateColorAsState(
        targetValue = ink,
        animationSpec = glassMotionSpec(GlassMotion.expressiveDefaultEffects()),
        label = "chipInk",
    )
    val style = tideCardStyle(cornerRadius = 18.dp, tintDensity = animatedDensity, shadowRadius = 8.dp, shadowAlpha = 0.10f)
        .copy(frostRadius = 10.dp)
    val shape = RoundedCornerShape(50)
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .glassJellyPress(interaction, pressedTint = brand.tint, shape = shape)
                        .clip(shape)
                        .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .seaGlass(backdrop = backdrop, style = style, palette = palette, shape = shape)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (leadingGlyph != null) TideIcon(leadingGlyph, animatedInk, size = 15.dp)
        Text(text, color = animatedInk, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}

data class TideDockItem(val label: String, val glyph: TideGlyph, val badge: String? = null)

/** 底部玻璃 dock：共享选中 blob 用 Tideglass Glide 弹簧滑动，每项果冻按压。 */
@Composable
fun TideDock(
    backdrop: GlassBackdrop,
    brand: TideglassBrand,
    items: List<TideDockItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = tideCardStyle(cornerRadius = 30.dp, tintDensity = 0.24f, shadowRadius = 18.dp, shadowAlpha = 0.16f)
        .copy(frostRadius = 12.dp)
    val density = LocalDensity.current
    val motionEnabled = LocalGlassMotionEnabled.current
    var rowWidthPx by remember { mutableIntStateOf(0) }
    val count = items.size.coerceAtLeast(1)
    val itemWidthPx = rowWidthPx / count
    val indicatorOffset by animateIntOffsetAsState(
        targetValue = IntOffset(itemWidthPx * selectedIndex.coerceIn(0, count - 1), 0),
        animationSpec = if (motionEnabled) GlassJelly.glide() else tween(150),
        label = "dockIndicatorOffset",
    )
    Box(
        modifier = modifier
            .seaGlass(backdrop = backdrop, style = style, palette = brand.cardPalette, shape = RoundedCornerShape(30.dp))
            .padding(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .onSizeChanged { rowWidthPx = it.width },
        ) {
            if (itemWidthPx > 0) {
                Box(
                    modifier = Modifier
                        .offset { indicatorOffset }
                        .width(with(density) { itemWidthPx.toDp() })
                        .height(56.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(brand.tint.copy(alpha = 0.40f)),
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val interaction = remember { MutableInteractionSource() }
                    val contentColor by animateColorAsState(
                        targetValue = brand.ink.copy(alpha = if (selected) 1f else 0.82f),
                        animationSpec = glassMotionSpec(GlassMotion.expressiveDefaultEffects()),
                        label = "dockTabColor",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .glassJellyPress(interaction, pressedTint = brand.tint, shape = RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(interactionSource = interaction, indication = null) { onSelect(index) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box {
                            TideIcon(item.glyph, contentColor, 20.dp)
                            if (item.badge != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 8.dp, y = (-6).dp)
                                        .size(15.dp)
                                        .clip(CircleShape)
                                        .background(brand.deep),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(item.badge, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            item.label,
                            color = contentColor,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

enum class TideGlyph {
    Back, More, Plus, Minus, Mic, Smile, Calendar, Timer, Flame, Peak, Chart, Route, User,
    Bell, Play, Bulb, Lamp, Blinds, Speaker, ChevronRight, Home, Bolt, Sliders,
}

@Composable
fun TideIcon(glyph: TideGlyph, color: Color, size: Dp = 20.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val stroke = Stroke(width = s * 0.105f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, width: Float = s * 0.105f) {
            drawLine(color, Offset(s * x1, s * y1), Offset(s * x2, s * y2), strokeWidth = width, cap = StrokeCap.Round)
        }
        fun circle(cx: Float, cy: Float, r: Float, filled: Boolean = false) {
            if (filled) drawCircle(color, s * r, Offset(s * cx, s * cy))
            else drawCircle(color, s * r, Offset(s * cx, s * cy), style = stroke)
        }
        when (glyph) {
            TideGlyph.Back -> {
                line(0.64f, 0.18f, 0.30f, 0.50f)
                line(0.30f, 0.50f, 0.64f, 0.82f)
            }
            TideGlyph.More -> {
                circle(0.2f, 0.5f, 0.075f, filled = true)
                circle(0.5f, 0.5f, 0.075f, filled = true)
                circle(0.8f, 0.5f, 0.075f, filled = true)
            }
            TideGlyph.Plus -> {
                line(0.5f, 0.16f, 0.5f, 0.84f)
                line(0.16f, 0.5f, 0.84f, 0.5f)
            }
            TideGlyph.Minus -> line(0.18f, 0.5f, 0.82f, 0.5f)
            TideGlyph.Mic -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(s * 0.36f, s * 0.10f),
                    size = Size(s * 0.28f, s * 0.48f),
                    cornerRadius = CornerRadius(s * 0.14f),
                    style = stroke,
                )
                val arc = Path().apply {
                    moveTo(s * 0.22f, s * 0.46f)
                    quadraticTo(s * 0.24f, s * 0.80f, s * 0.5f, s * 0.80f)
                    quadraticTo(s * 0.76f, s * 0.80f, s * 0.78f, s * 0.46f)
                }
                drawPath(arc, color, style = stroke)
                line(0.5f, 0.80f, 0.5f, 0.94f)
            }
            TideGlyph.Smile -> {
                circle(0.5f, 0.5f, 0.38f)
                circle(0.36f, 0.42f, 0.045f, filled = true)
                circle(0.64f, 0.42f, 0.045f, filled = true)
                val smile = Path().apply {
                    moveTo(s * 0.32f, s * 0.60f)
                    quadraticTo(s * 0.5f, s * 0.78f, s * 0.68f, s * 0.60f)
                }
                drawPath(smile, color, style = stroke)
            }
            TideGlyph.Calendar -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(s * 0.14f, s * 0.22f),
                    size = Size(s * 0.72f, s * 0.64f),
                    cornerRadius = CornerRadius(s * 0.14f),
                    style = stroke,
                )
                line(0.14f, 0.42f, 0.86f, 0.42f)
                line(0.34f, 0.10f, 0.34f, 0.26f)
                line(0.66f, 0.10f, 0.66f, 0.26f)
            }
            TideGlyph.Timer -> {
                circle(0.5f, 0.56f, 0.34f)
                line(0.5f, 0.56f, 0.5f, 0.36f)
                line(0.42f, 0.10f, 0.58f, 0.10f)
            }
            TideGlyph.Flame -> {
                val p = Path().apply {
                    moveTo(s * 0.5f, s * 0.08f)
                    cubicTo(s * 0.78f, s * 0.34f, s * 0.86f, s * 0.56f, s * 0.74f, s * 0.76f)
                    cubicTo(s * 0.62f, s * 0.94f, s * 0.32f, s * 0.94f, s * 0.24f, s * 0.72f)
                    cubicTo(s * 0.16f, s * 0.50f, s * 0.38f, s * 0.36f, s * 0.5f, s * 0.08f)
                    close()
                }
                drawPath(p, color, style = stroke)
            }
            TideGlyph.Peak -> {
                val p = Path().apply {
                    moveTo(s * 0.06f, s * 0.86f)
                    lineTo(s * 0.40f, s * 0.30f)
                    lineTo(s * 0.58f, s * 0.60f)
                    lineTo(s * 0.70f, s * 0.44f)
                    lineTo(s * 0.94f, s * 0.86f)
                    close()
                }
                drawPath(p, color, style = stroke)
            }
            TideGlyph.Chart -> {
                line(0.10f, 0.86f, 0.90f, 0.86f)
                line(0.30f, 0.82f, 0.30f, 0.52f)
                line(0.52f, 0.82f, 0.52f, 0.24f)
                line(0.74f, 0.82f, 0.74f, 0.42f)
            }
            TideGlyph.Route -> {
                circle(0.22f, 0.74f, 0.11f, filled = false)
                circle(0.78f, 0.26f, 0.11f, filled = false)
                val p = Path().apply {
                    moveTo(s * 0.30f, s * 0.66f)
                    cubicTo(s * 0.56f, s * 0.62f, s * 0.38f, s * 0.38f, s * 0.70f, s * 0.34f)
                }
                drawPath(p, color, style = stroke)
            }
            TideGlyph.User -> {
                circle(0.5f, 0.34f, 0.17f)
                val p = Path().apply {
                    moveTo(s * 0.18f, s * 0.88f)
                    quadraticTo(s * 0.5f, s * 0.58f, s * 0.82f, s * 0.88f)
                }
                drawPath(p, color, style = stroke)
            }
            TideGlyph.Bell -> {
                val p = Path().apply {
                    moveTo(s * 0.20f, s * 0.72f)
                    quadraticTo(s * 0.32f, s * 0.62f, s * 0.32f, s * 0.44f)
                    quadraticTo(s * 0.34f, s * 0.18f, s * 0.5f, s * 0.18f)
                    quadraticTo(s * 0.66f, s * 0.18f, s * 0.68f, s * 0.44f)
                    quadraticTo(s * 0.68f, s * 0.62f, s * 0.80f, s * 0.72f)
                    close()
                }
                drawPath(p, color, style = stroke)
                circle(0.5f, 0.84f, 0.07f, filled = true)
            }
            TideGlyph.Play -> {
                val p = Path().apply {
                    moveTo(s * 0.30f, s * 0.18f)
                    lineTo(s * 0.82f, s * 0.50f)
                    lineTo(s * 0.30f, s * 0.82f)
                    close()
                }
                drawPath(p, color)
            }
            TideGlyph.Bulb -> {
                circle(0.5f, 0.40f, 0.26f)
                line(0.40f, 0.78f, 0.60f, 0.78f)
                line(0.43f, 0.90f, 0.57f, 0.90f)
            }
            TideGlyph.Lamp -> {
                val p = Path().apply {
                    moveTo(s * 0.26f, s * 0.56f)
                    lineTo(s * 0.38f, s * 0.18f)
                    lineTo(s * 0.62f, s * 0.18f)
                    lineTo(s * 0.74f, s * 0.56f)
                    close()
                }
                drawPath(p, color, style = stroke)
                line(0.5f, 0.56f, 0.5f, 0.86f)
                line(0.32f, 0.86f, 0.68f, 0.86f)
            }
            TideGlyph.Blinds -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(s * 0.18f, s * 0.14f),
                    size = Size(s * 0.64f, s * 0.42f),
                    cornerRadius = CornerRadius(s * 0.06f),
                    style = stroke,
                )
                line(0.18f, 0.28f, 0.82f, 0.28f)
                line(0.18f, 0.42f, 0.82f, 0.42f)
                line(0.5f, 0.56f, 0.5f, 0.84f)
                circle(0.5f, 0.88f, 0.05f, filled = true)
            }
            TideGlyph.Speaker -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(s * 0.24f, s * 0.10f),
                    size = Size(s * 0.52f, s * 0.80f),
                    cornerRadius = CornerRadius(s * 0.12f),
                    style = stroke,
                )
                circle(0.5f, 0.62f, 0.16f)
                circle(0.5f, 0.28f, 0.05f, filled = true)
            }
            TideGlyph.ChevronRight -> {
                line(0.36f, 0.18f, 0.68f, 0.50f)
                line(0.68f, 0.50f, 0.36f, 0.82f)
            }
            TideGlyph.Home -> {
                val roof = Path().apply {
                    moveTo(s * 0.12f, s * 0.48f)
                    lineTo(s * 0.5f, s * 0.14f)
                    lineTo(s * 0.88f, s * 0.48f)
                }
                drawPath(roof, color, style = stroke)
                val house = Path().apply {
                    moveTo(s * 0.24f, s * 0.44f)
                    lineTo(s * 0.24f, s * 0.86f)
                    lineTo(s * 0.76f, s * 0.86f)
                    lineTo(s * 0.76f, s * 0.44f)
                }
                drawPath(house, color, style = stroke)
            }
            TideGlyph.Bolt -> {
                val p = Path().apply {
                    moveTo(s * 0.56f, s * 0.08f)
                    lineTo(s * 0.26f, s * 0.54f)
                    lineTo(s * 0.50f, s * 0.54f)
                    lineTo(s * 0.42f, s * 0.92f)
                    lineTo(s * 0.74f, s * 0.44f)
                    lineTo(s * 0.50f, s * 0.44f)
                    close()
                }
                drawPath(p, color, style = stroke)
            }
            TideGlyph.Sliders -> {
                line(0.12f, 0.30f, 0.88f, 0.30f)
                circle(0.34f, 0.30f, 0.10f, filled = true)
                line(0.12f, 0.72f, 0.88f, 0.72f)
                circle(0.66f, 0.72f, 0.10f, filled = true)
            }
        }
    }
}
