package cn.songxukeji.glass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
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
import kotlin.math.roundToInt

/** 玻璃复选框：勾选路径按 M3E 空间弹簧描出。 */
@Composable
fun GlassCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val deep = palette.deepPalette()
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = glassMotionSpec(GlassMotion.expressiveFastSpatial()),
        label = "checkboxProgress",
    )
    val tint by animateColorAsState(
        targetValue = if (checked) deep.tint else palette.tint.copy(alpha = 0.2f),
        animationSpec = glassMotionSpec(GlassMotion.expressiveDefaultEffects()),
        label = "checkboxTint",
    )
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier.size(26.dp),
        style = style.subtleSurface().copy(cornerRadius = 8.dp, tintDensity = if (checked) 0.85f else 0.14f, rimGlow = 0.7f),
        palette = if (checked) deep else palette,
        shape = RoundedCornerShape(8.dp),
        enabled = enabled,
        onClick = { onCheckedChange(!checked) },
        role = Role.Checkbox,
        semanticsModifier = Modifier.semantics {
            this.toggleableState = ToggleableState(checked)
        },
    ) {
        Canvas(Modifier.size(18.dp)) {
            val s = size.minDimension
            val p0 = Offset(s * 0.18f, s * 0.52f)
            val p1 = Offset(s * 0.42f, s * 0.76f)
            val p2 = Offset(s * 0.84f, s * 0.26f)
            val stroke = s * 0.15f
            val color = deep.ink
            if (progress > 0f) {
                val first = (progress / 0.4f).coerceIn(0f, 1f)
                drawLine(color, p0, Offset(p0.x + (p1.x - p0.x) * first, p0.y + (p1.y - p0.y) * first), strokeWidth = stroke, cap = StrokeCap.Round)
            }
            if (progress > 0.4f) {
                val second = ((progress - 0.4f) / 0.6f).coerceIn(0f, 1f)
                drawLine(color, p1, Offset(p1.x + (p2.x - p1.x) * second, p1.y + (p2.y - p1.y) * second), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }
    }
}

/** 玻璃单选按钮：外圈玻璃 + 内点弹簧缩放。 */
@Composable
fun GlassRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val deep = palette.deepPalette()
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = glassMotionSpec(GlassMotion.expressiveFastSpatial()),
        label = "radioDot",
    )
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier.size(26.dp),
        style = style.subtleSurface().copy(cornerRadius = 13.dp, tintDensity = 0.14f, rimGlow = 0.8f),
        palette = palette,
        shape = CircleShape,
        enabled = enabled,
        onClick = onClick,
        role = Role.RadioButton,
        semanticsModifier = Modifier.semantics {
            this.selected = selected
        },
    ) {
        Box(
            Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(deep.tint.copy(alpha = dotScale))
                .then(Modifier),
        )
    }
}

/** 玻璃开关：轨道玻璃 + 滑块 14% 拉伸位移，颜色用效果弹簧。 */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val deep = palette.deepPalette()
    val density = LocalDensity.current
    val travelPx = with(density) { 22.dp.toPx() }
    val fraction by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = glassMotionSpec(GlassMotion.expressiveFastSpatial()),
        label = "switchFraction",
    )
    val trackTint by animateColorAsState(
        targetValue = if (checked) deep.tint.copy(alpha = 0.85f) else palette.ink.copy(alpha = 0.18f),
        animationSpec = glassMotionSpec(GlassMotion.expressiveDefaultEffects()),
        label = "switchTrack",
    )
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier.width(54.dp).height(32.dp),
        style = style.subtleSurface().copy(cornerRadius = 16.dp, tintDensity = 0.12f, rimGlow = 0.8f),
        palette = palette,
        shape = RoundedCornerShape(16.dp),
        enabled = enabled,
        onClick = { onCheckedChange(!checked) },
        role = Role.Switch,
        semanticsModifier = Modifier.semantics {
            this.toggleableState = ToggleableState(checked)
        },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.fillMaxWidth().height(32.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .background(trackTint),
            )
            val thumbColor = if (checked) deep.ink else palette.rim
            Box(
                modifier = Modifier
                    .offset { IntOffset((travelPx * fraction).roundToInt(), 0) }
                    .padding(4.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(thumbColor),
            )
        }
    }
}

/** 玻璃滑块：胶囊玻璃轨道 + 渐变活性段 + M3E 竖条滑块。 */
@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val density = LocalDensity.current
    var widthPx by remember { mutableIntStateOf(0) }
    var dragValue by remember { mutableFloatStateOf(value) }
    val range = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value.coerceIn(valueRange.start, valueRange.endInclusive) - valueRange.start) / range).coerceIn(0f, 1f)

    fun updateFromPosition(x: Float) {
        val f = (x / widthPx.coerceAtLeast(1)).coerceIn(0f, 1f)
        var newValue = valueRange.start + f * range
        if (steps > 0) {
            val stepSize = range / (steps + 1)
            newValue = valueRange.start + ((newValue - valueRange.start) / stepSize).roundToInt() * stepSize
            newValue = newValue.coerceIn(valueRange.start, valueRange.endInclusive)
        }
        dragValue = newValue
        onValueChange(newValue)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .onSizeChanged { widthPx = it.width }
            .pointerInput(enabled, widthPx) {
                if (!enabled) return@pointerInput
                detectTapGestures { updateFromPosition(it.x) }
            }
            .pointerInput(enabled, widthPx) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    updateFromPosition(change.position.x)
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        // track
        Box(
            Modifier
                .fillMaxWidth()
                .height(20.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.ink.copy(alpha = 0.16f)),
        ) {
            Row(Modifier.fillMaxHeight()) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.horizontalGradient(listOf(palette.tintDeep, palette.tint))),
                )
            }
        }
        // thumb（M3E 竖条手柄）
        val thumbWidth = 6.dp
        val thumbHeight = 30.dp
        val travel = with(density) { (widthPx - thumbWidth.toPx()).coerceAtLeast(0f) }
        Box(
            Modifier
                .offset { IntOffset((travel * fraction).roundToInt(), 0) }
                .width(thumbWidth)
                .height(thumbHeight)
                .clip(RoundedCornerShape(50))
                .background(palette.rim)
                .then(Modifier),
        )
    }
}

enum class GlassChipVariant { Assist, Filter, Input, Suggestion }

/** 玻璃芯片：Assist / Filter / Input / Suggestion 四种类型，Filter 选中态深色玻璃。 */
@Composable
fun GlassChip(
    text: String,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    variant: GlassChipVariant = GlassChipVariant.Assist,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingClose: Boolean = false,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val isSelected = variant == GlassChipVariant.Filter && selected
    val deep = palette.deepPalette()
    val contentColor = if (isSelected) deep.ink else palette.ink
    val tint by animateFloatAsState(
        targetValue = if (isSelected) 0.82f else if (variant == GlassChipVariant.Suggestion) 0.10f else 0.18f,
        animationSpec = glassMotionSpec(GlassMotion.expressiveFastEffects()),
        label = "chipTint",
    )
    val shape = RoundedCornerShape(if (isSelected) 10.dp else 50.dp)
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier.height(36.dp),
        style = (if (isSelected) style.deepButton() else style.subtleSurface()).copy(cornerRadius = 18.dp, tintDensity = tint),
        palette = if (isSelected) deep else palette,
        shape = shape,
        enabled = enabled,
        onClick = onClick,
        jelly = true,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingIcon != null) leadingIcon(contentColor)
            if (isSelected && leadingIcon == null) CheckGlyph(contentColor)
            GlassLabel(text, contentColor, fontSize = 13, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
            if (trailingClose || variant == GlassChipVariant.Input) {
                Spacer(Modifier.width(2.dp))
                CloseGlyph(contentColor.copy(alpha = 0.8f), size = 14.dp)
            }
        }
    }
}
