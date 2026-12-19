package cn.songxukeji.glass.sample.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.LocalGlassMotionEnabled
import cn.songxukeji.glass.glassJellyPress
import cn.songxukeji.glass.glassPress
import cn.songxukeji.glass.seaGlass

data class PaletteEntry(val name: String, val hexNote: String, val palette: GlassPalette)

val PaletteEntries = listOf(
    PaletteEntry("海沫薄荷", "海浪磨圆的松石绿", GlassPalette.SeafoamMint),
    PaletteEntry("钴潮", "旧药瓶钴蓝", GlassPalette.CobaltTide),
    PaletteEntry("海滩琥珀", "阳光蜂蜜琥珀", GlassPalette.BeachAmber),
    PaletteEntry("海雾薰衣草", "日晒锰紫", GlassPalette.SeaLavender),
    PaletteEntry("玫瑰石英", "珊瑚贝壳粉", GlassPalette.RoseQuartz),
    PaletteEntry("海藻森林", "深海植物绿", GlassPalette.KelpForest),
    PaletteEntry("牛奶玻璃", "粉笔奶白霜", GlassPalette.MilkGlass),
    PaletteEntry("黑曜潮汐", "火山烟熏板岩", GlassPalette.ObsidianTide),
)

data class PresetEntry(val name: String, val style: GlassStyle)

val PresetEntries = listOf(
    PresetEntry("轻薄", GlassStyle.Thin),
    PresetEntry("标准", GlassStyle.Regular),
    PresetEntry("厚实", GlassStyle.Thick),
    PresetEntry("通透", GlassStyle.Clear),
    PresetEntry("参考", GlassStyle.Reference),
    PresetEntry("磨圆", GlassStyle.Tumbled),
    PresetEntry("安静", GlassStyle.Quiet),
)

enum class Glyph { Home, Palettes, Playground, Usage, Search, Add, Sparkle }

@Composable
fun GlyphIcon(
    glyph: Glyph,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val stroke = Stroke(width = s * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (glyph) {
            Glyph.Home -> {
                val roof = Path().apply {
                    moveTo(s * 0.5f, s * 0.10f)
                    lineTo(s * 0.90f, s * 0.44f)
                    lineTo(s * 0.10f, s * 0.44f)
                    close()
                }
                drawPath(roof, color, style = stroke)
                drawRect(
                    color = color,
                    topLeft = Offset(s * 0.22f, s * 0.48f),
                    size = Size(s * 0.56f, s * 0.40f),
                    style = stroke,
                )
            }

            Glyph.Palettes -> {
                val r = s * 0.15f
                val positions = listOf(
                    Offset(s * 0.30f, s * 0.30f),
                    Offset(s * 0.70f, s * 0.30f),
                    Offset(s * 0.30f, s * 0.70f),
                    Offset(s * 0.70f, s * 0.70f),
                )
                positions.forEachIndexed { index, center ->
                    drawCircle(
                        color = color.copy(alpha = if (index == 0) 1f else 0.55f),
                        radius = r,
                        center = center,
                    )
                }
            }

            Glyph.Playground -> {
                val ys = listOf(0.25f, 0.5f, 0.75f)
                val knobs = listOf(0.36f, 0.68f, 0.46f)
                ys.forEachIndexed { index, y ->
                    drawLine(
                        color = color.copy(alpha = 0.7f),
                        start = Offset(s * 0.12f, s * y),
                        end = Offset(s * 0.88f, s * y),
                        strokeWidth = s * 0.08f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(color = color, radius = s * 0.10f, center = Offset(s * knobs[index], s * y))
                }
            }

            Glyph.Usage -> {
                val cells = listOf(
                    Offset(0.14f, 0.14f),
                    Offset(0.56f, 0.14f),
                    Offset(0.14f, 0.56f),
                    Offset(0.56f, 0.56f),
                )
                cells.forEachIndexed { index, cell ->
                    drawRoundRect(
                        color = color.copy(alpha = if (index == 1) 0.55f else 1f),
                        topLeft = Offset(s * cell.x, s * cell.y),
                        size = Size(s * 0.30f, s * 0.30f),
                        cornerRadius = CornerRadius(s * 0.07f),
                    )
                }
            }

            Glyph.Search -> {
                drawCircle(color = color, radius = s * 0.27f, center = Offset(s * 0.43f, s * 0.43f), style = stroke)
                drawLine(
                    color = color,
                    start = Offset(s * 0.63f, s * 0.63f),
                    end = Offset(s * 0.86f, s * 0.86f),
                    strokeWidth = s * 0.11f,
                    cap = StrokeCap.Round,
                )
            }

            Glyph.Add -> {
                drawLine(
                    color = color,
                    start = Offset(s * 0.5f, s * 0.18f),
                    end = Offset(s * 0.5f, s * 0.82f),
                    strokeWidth = s * 0.12f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = Offset(s * 0.18f, s * 0.5f),
                    end = Offset(s * 0.82f, s * 0.5f),
                    strokeWidth = s * 0.12f,
                    cap = StrokeCap.Round,
                )
            }

            Glyph.Sparkle -> {
                val star = Path().apply {
                    moveTo(s * 0.5f, s * 0.06f)
                    quadraticTo(s * 0.56f, s * 0.44f, s * 0.94f, s * 0.5f)
                    quadraticTo(s * 0.56f, s * 0.56f, s * 0.5f, s * 0.94f)
                    quadraticTo(s * 0.44f, s * 0.56f, s * 0.06f, s * 0.5f)
                    quadraticTo(s * 0.44f, s * 0.44f, s * 0.5f, s * 0.06f)
                    close()
                }
                drawPath(star, color)
            }
        }
    }
}

/** 带玻璃材质的 Box：可选点击、自动按 shape 裁剪水波纹。 */
@Composable
fun GlassBox(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassTheme.style,
    palette: GlassPalette = GlassTheme.palette,
    shape: Shape = RoundedCornerShape(style.cornerRadius),
    forceFallback: Boolean = false,
    onClick: (() -> Unit)? = null,
    jellyPress: Boolean = false,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val clickable = if (onClick != null) {
        Modifier
            .then(
                if (jellyPress) {
                    Modifier.glassJellyPress(interaction, pressedTint = palette.tint, shape = shape)
                } else {
                    Modifier.glassPress(interaction)
                }
            )
            .clip(shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .then(clickable)
            .seaGlass(backdrop, style, palette, shape, forceFallback),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/** 带内边距的玻璃面板（Column 布局）。 */
@Composable
fun GlassPanel(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassTheme.style,
    palette: GlassPalette = GlassTheme.palette,
    shape: Shape = RoundedCornerShape(style.cornerRadius),
    forceFallback: Boolean = false,
    onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val clickable = if (onClick != null) {
        Modifier
            .glassPress(interaction, pressedScale = 0.97f)
            .clip(shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .then(clickable)
            .seaGlass(backdrop, style, palette, shape, forceFallback)
            .padding(padding),
        content = content,
    )
}

@Composable
fun GlassPill(
    backdrop: GlassBackdrop,
    text: String,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassStyle.Regular,
    forceFallback: Boolean = false,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val pillStyle = style.copy(
        cornerRadius = style.cornerRadius.coerceAtMost(22.dp),
        frostRadius = 8.dp,
        shadowRadius = 10.dp,
        shadowAlpha = 0.1f,
    )
    val shape = RoundedCornerShape(50)
    val ink = palette.ink
    GlassBox(
        backdrop = backdrop,
        modifier = modifier,
        style = pillStyle,
        palette = palette,
        shape = shape,
        forceFallback = forceFallback,
        onClick = onClick,
        jellyPress = true,
    ) {
        Text(
            text = text,
            color = ink.copy(alpha = if (selected) 1f else 0.78f),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier
                .then(if (selected) Modifier.background(ink.copy(alpha = 0.14f), shape) else Modifier)
                .padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val palette = GlassTheme.palette
    Text(
        text = text,
        color = palette.ink,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.3.sp,
        modifier = modifier
            .padding(start = 4.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.78f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
fun PageHeader(
    backdrop: GlassBackdrop,
    title: String,
    subtitle: String,
    forceFallback: Boolean = false,
) {
    val palette = GlassTheme.palette
    val style = GlassTheme.style
    GlassBox(
        backdrop = backdrop,
        modifier = Modifier,
        style = style.copy(cornerRadius = 24.dp, shadowRadius = 14.dp),
        palette = palette,
        shape = RoundedCornerShape(24.dp),
        forceFallback = forceFallback,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            Text(title, color = palette.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = palette.ink.copy(alpha = 0.72f), fontSize = 12.sp)
        }
    }
}

/**
 * 调色板切换用 M3E 效果弹簧（临界阻尼，不回弹）平滑过渡；减少动效时 150ms tween。
 */
@Composable
fun animatedGlassPalette(target: GlassPalette): GlassPalette {
    val motion = LocalGlassMotionEnabled.current
    val spec: AnimationSpec<Color> = if (motion) GlassMotion.expressiveDefaultEffects() else tween(150)
    val tint by animateColorAsState(target.tint, spec, label = "paletteTint")
    val deep by animateColorAsState(target.tintDeep, spec, label = "paletteDeep")
    val rim by animateColorAsState(target.rim, spec, label = "paletteRim")
    val ink by animateColorAsState(target.ink, spec, label = "paletteInk")
    return remember(tint, deep, rim, ink) { GlassPalette(tint, deep, rim, ink) }
}

fun Color.hexArgb(): String = "#%08X".format(toArgb())
