package cn.songxukeji.glass.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.glassJellyPress
import cn.songxukeji.glass.glassPress
import cn.songxukeji.glass.seaGlass

/** 通用尺寸档（Small / Medium / Large），各组件按自身规格取用。 */
@Immutable
enum class GlassComponentSize { Small, Medium, Large }

/** M3E 按钮变体。 */
@Immutable
enum class GlassButtonVariant { Filled, Tonal, Elevated, Outlined, Text }

@Immutable
data class GlassNavItem(
    val label: String,
    val icon: @Composable (selected: Boolean) -> Unit,
    val badge: String? = null,
)

@Immutable
data class GlassMenuItem(
    val text: String,
    val leadingIcon: (@Composable () -> Unit)? = null,
    val trailingIcon: (@Composable () -> Unit)? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit = {},
    val children: List<GlassMenuItem> = emptyList(),
)

@Immutable
data class GlassToolbarItem(
    val key: String,
    val label: String? = null,
    val icon: @Composable (Boolean) -> Unit,
    val selected: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit = {},
)

/** 深色玻璃上的文字色：按深色底亮度自动选白/深色，保证对比。 */
fun GlassPalette.onDeepInk(): Color = if (tintDeep.luminance() > 0.52f) Color(0xFF1B1B1B) else Color.White

/** 高染色「深色」调色板，用于填充按钮 / FAB / 选中态。 */
fun GlassPalette.deepPalette(): GlassPalette = GlassPalette(
    tint = tintDeep,
    tintDeep = tintDeep,
    rim = rim,
    ink = onDeepInk(),
)

fun GlassStyle.deepButton(): GlassStyle = copy(
    frostRadius = 10.dp,
    tintDensity = 0.86f,
    coarseness = 0.16f,
    rimGlow = 0.40f,
    shadowRadius = maxOf(shadowRadius, 12.dp),
    shadowAlpha = 0.18f,
    thickness = 8.dp,
    transmission = 0.32f,
)

fun GlassStyle.tonalButton(): GlassStyle = copy(
    frostRadius = 10.dp,
    tintDensity = 0.55f,
    coarseness = 0.22f,
    rimGlow = 0.5f,
    shadowRadius = maxOf(shadowRadius, 10.dp),
    shadowAlpha = 0.12f,
    thickness = 6.dp,
)

fun GlassStyle.cardSurface(): GlassStyle = copy(
    frostRadius = 12.dp,
    tintDensity = 0.28f,
    coarseness = 0.24f,
    rimGlow = 0.55f,
    thickness = 5.dp,
    shadowAlpha = maxOf(shadowAlpha, 0.14f),
)

fun GlassStyle.subtleSurface(): GlassStyle = copy(
    frostRadius = 8.dp,
    tintDensity = 0.16f,
    coarseness = 0.20f,
    rimGlow = 0.5f,
    thickness = 4.dp,
)

internal fun Modifier.glassEnabled(enabled: Boolean): Modifier = this.alpha(if (enabled) 1f else 0.45f)

@Composable
internal fun GlassSurface(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    style: GlassStyle = GlassTheme.style.cardSurface(),
    palette: GlassPalette = GlassTheme.palette,
    shape: Shape = RoundedCornerShape(style.cornerRadius),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    jelly: Boolean = true,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val interactive = onClick != null && enabled
    val pressModifier = if (interactive) {
        Modifier
            .then(
                if (jelly) {
                    Modifier.glassJellyPress(interaction, pressedTint = palette.tint, shape = shape)
                } else {
                    Modifier.glassPress(interaction)
                }
            )
            .clip(shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick!!)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .glassEnabled(enabled)
            .then(pressModifier)
            .seaGlass(
                backdrop = backdrop,
                style = style,
                palette = palette,
                shape = shape,
            )
            .then(if (onClick != null && !enabled) Modifier.clip(shape) else Modifier),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/** 文字按钮类：无背景材质（Text 变体 / 图标按钮透明态）。 */
@Composable
internal fun GlassPlainPress(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .glassEnabled(enabled)
            .then(
                if (enabled) {
                    Modifier
                        .glassJellyPress(interaction)
                        .clip(RoundedCornerShape(50))
                        .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        contentAlignment = contentAlignment,
        content = content,
    )
}

@Composable
internal fun GlassLabel(
    text: String,
    color: Color,
    fontSize: Int = 14,
    fontWeight: FontWeight = FontWeight.SemiBold,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = color,
        fontSize = fontSize.sp,
        fontWeight = fontWeight,
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
internal fun GlassSpacerSize(width: Dp = 0.dp, height: Dp = 0.dp) {
    Box(Modifier.width(width).height(height))
}
