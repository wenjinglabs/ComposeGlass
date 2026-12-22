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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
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

/** 小控件（按钮 / 芯片 / 输入 / 列表项）默认不叠 backdrop 模糊与折射，避免一屏多层离屏特效把帧时间拉爆。 */
private fun GlassStyle.compactSurface(): GlassStyle = copy(
    frostRadius = 0.dp,
    refractionHeight = 0.dp,
    refractionAmount = 0.dp,
    chromaticAberration = false,
    saturation = 1f,
    brightness = 0f,
    shadowAlpha = 0f,
    shadowRadius = 0.dp,
)

fun GlassStyle.deepButton(): GlassStyle = compactSurface().copy(
    tintDensity = 0.86f,
    coarseness = 0.16f,
    rimGlow = 0.40f,
    thickness = 8.dp,
    transmission = 0.32f,
)

fun GlassStyle.tonalButton(): GlassStyle = compactSurface().copy(
    tintDensity = 0.55f,
    coarseness = 0.22f,
    rimGlow = 0.5f,
    thickness = 6.dp,
)

fun GlassStyle.cardSurface(): GlassStyle = copy(
    // 大面板保留背景模糊与染色，但组件卡默认跳过折射/色散，控制离屏特效开销
    refractionHeight = 0.dp,
    refractionAmount = 0.dp,
    chromaticAberration = false,
    frostRadius = 12.dp,
    tintDensity = 0.28f,
    coarseness = 0.24f,
    rimGlow = 0.55f,
    thickness = 5.dp,
    shadowAlpha = maxOf(shadowAlpha, 0.14f),
)

fun GlassStyle.subtleSurface(): GlassStyle = compactSurface().copy(
    tintDensity = 0.16f,
    coarseness = 0.20f,
    rimGlow = 0.5f,
    thickness = 4.dp,
)

internal fun Modifier.glassEnabled(enabled: Boolean): Modifier = this.alpha(if (enabled) 1f else 0.45f)

private fun Modifier.withGlassSemantics(
    role: Role?,
    description: String?,
    custom: Modifier,
): Modifier {
    val base = this.then(custom)
    return if (role == null && description == null) {
        base
    } else {
        base.semantics {
            if (role != null) this.role = role
            if (description != null) this.contentDescription = description
        }
    }
}

@Composable
internal fun GlassSurface(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    visualModifier: Modifier = Modifier,
    style: GlassStyle = GlassTheme.style.cardSurface(),
    palette: GlassPalette = GlassTheme.palette,
    shape: Shape = RoundedCornerShape(style.cornerRadius),
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    jelly: Boolean = true,
    role: Role? = null,
    contentDescription: String? = null,
    semanticsModifier: Modifier = Modifier,
    expandTouchTarget: Boolean = true,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val interactive = onClick != null && enabled
    val semanticsPart = Modifier.withGlassSemantics(role, contentDescription, semanticsModifier)
    if (!interactive) {
        Box(
            modifier = modifier
                .then(visualModifier)
                .glassEnabled(enabled)
                .then(semanticsPart)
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
        return
    }
    // 触控热区与视觉绘制拆成两层：外层透明 Box 只负责最小热区 / 点击 / 语义，
    // 内层 Box 保留调用方的视觉尺寸与海盐玻璃绘制，避免 48dp 热区把胶囊撑高。
    val touchTargetModifier = if (expandTouchTarget) Modifier.minimumInteractiveComponentSize() else Modifier
    Box(
        modifier = touchTargetModifier
            .then(modifier)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = role,
                onClick = onClick!!,
            )
            .then(semanticsPart),
        propagateMinConstraints = true,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = visualModifier
                .glassEnabled(enabled)
                .then(
                    if (jelly) {
                        Modifier.glassJellyPress(interaction, pressedTint = palette.tint, shape = shape)
                    } else {
                        Modifier.glassPress(interaction)
                    }
                )
                .clip(shape)
                .seaGlass(
                    backdrop = backdrop,
                    style = style,
                    palette = palette,
                    shape = shape,
                ),
            contentAlignment = contentAlignment,
            content = content,
        )
    }
}

/** 文字按钮类：无背景材质（Text 变体 / 图标按钮透明态）。 */
@Composable
internal fun GlassPlainPress(
    modifier: Modifier = Modifier,
    visualModifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    role: Role? = null,
    contentDescription: String? = null,
    semanticsModifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val semanticsPart = Modifier.withGlassSemantics(role, contentDescription, semanticsModifier)
    if (!enabled) {
        Box(
            modifier = modifier
                .then(visualModifier)
                .glassEnabled(false)
                .then(semanticsPart),
            contentAlignment = contentAlignment,
            content = content,
        )
        return
    }
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .then(modifier)
            .clickable(interactionSource = interaction, indication = null, role = role, onClick = onClick)
            .then(semanticsPart),
        propagateMinConstraints = true,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = visualModifier
                .glassEnabled(true)
                .glassJellyPress(interaction)
                .clip(RoundedCornerShape(50)),
            contentAlignment = contentAlignment,
            content = content,
        )
    }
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
