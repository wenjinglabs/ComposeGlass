package cn.songxukeji.glass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.glassMotionSpec
import cn.songxukeji.glass.seaGlass
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

internal fun GlassComponentSize.buttonHeight(): Dp = when (this) {
    GlassComponentSize.Small -> 34.dp
    GlassComponentSize.Medium -> 42.dp
    GlassComponentSize.Large -> 50.dp
}

internal fun GlassComponentSize.buttonFont(): Int = when (this) {
    GlassComponentSize.Small -> 13
    GlassComponentSize.Medium -> 14
    GlassComponentSize.Large -> 15
}

internal fun GlassComponentSize.iconButtonSize(): Dp = when (this) {
    GlassComponentSize.Small -> 34.dp
    GlassComponentSize.Medium -> 42.dp
    GlassComponentSize.Large -> 50.dp
}

internal fun GlassComponentSize.fabSize(): Dp = when (this) {
    GlassComponentSize.Small -> 40.dp
    GlassComponentSize.Medium -> 56.dp
    GlassComponentSize.Large -> 82.dp
}

internal fun GlassComponentSize.extendedFabHeight(): Dp = when (this) {
    GlassComponentSize.Small -> 44.dp
    GlassComponentSize.Medium -> 56.dp
    GlassComponentSize.Large -> 68.dp
}

/** 玻璃按钮：Filled / Tonal / Elevated / Outlined / Text 五种变体 × 三档尺寸，果冻按压。 */
@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    variant: GlassButtonVariant = GlassButtonVariant.Filled,
    size: GlassComponentSize = GlassComponentSize.Medium,
    enabled: Boolean = true,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val height = size.buttonHeight()
    val shape = RoundedCornerShape(50)
    val deep = palette.deepPalette()
    val isFilled = variant == GlassButtonVariant.Filled || variant == GlassButtonVariant.Elevated
    val contentColor = when (variant) {
        GlassButtonVariant.Filled, GlassButtonVariant.Elevated -> deep.ink
        else -> palette.ink
    }
    val surfacePalette = if (isFilled) deep else palette
    val surfaceStyle = when (variant) {
        GlassButtonVariant.Filled -> style.deepButton()
        GlassButtonVariant.Elevated -> style.deepButton().copy(shadowRadius = 20.dp, shadowAlpha = 0.24f)
        GlassButtonVariant.Tonal -> style.tonalButton()
        GlassButtonVariant.Outlined -> style.subtleSurface().copy(rimGlow = 0.9f)
        GlassButtonVariant.Text -> style.subtleSurface()
    }
    val padding = PaddingValues(horizontal = if (size == GlassComponentSize.Small) 14.dp else 20.dp)
    if (variant == GlassButtonVariant.Text) {
        GlassPlainPress(
            modifier = modifier,
            visualModifier = Modifier.height(height),
            enabled = enabled,
            onClick = onClick,
            role = Role.Button,
        ) {
            ButtonContent(text, contentColor, size, leadingIcon, trailingIcon, Modifier.padding(padding))
        }
    } else {
        GlassSurface(
            backdrop = backdrop,
            modifier = modifier,
            visualModifier = Modifier.height(height),
            style = surfaceStyle,
            palette = surfacePalette,
            shape = shape,
            enabled = enabled,
            onClick = onClick,
            jelly = true,
            role = Role.Button,
        ) {
            ButtonContent(text, contentColor, size, leadingIcon, trailingIcon, Modifier.padding(padding))
        }
    }
}

@Composable
private fun ButtonContent(
    text: String,
    color: Color,
    size: GlassComponentSize,
    leadingIcon: (@Composable (Color) -> Unit)?,
    trailingIcon: (@Composable (Color) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leadingIcon != null) {
            leadingIcon(color)
            Spacer(Modifier.width(8.dp))
        }
        GlassLabel(text, color, fontSize = size.buttonFont())
        if (trailingIcon != null) {
            Spacer(Modifier.width(8.dp))
            trailingIcon(color)
        }
    }
}

/** M3E 切换按钮：选中态切换为深色玻璃（形状圆角随选中变化），果冻按压。 */
@Composable
fun GlassToggleButton(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    size: GlassComponentSize = GlassComponentSize.Medium,
    enabled: Boolean = true,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val height = size.buttonHeight()
    val corner by animateFloatAsState(
        targetValue = if (checked) 6f else height.value / 2f,
        animationSpec = glassMotionSpec(GlassMotion.expressiveFastSpatial()),
        label = "toggleButtonCorner",
    )
    val shape = RoundedCornerShape(corner.dp)
    val deep = palette.deepPalette()
    val surfacePalette = if (checked) deep else palette
    val surfaceStyle = if (checked) style.deepButton() else style.subtleSurface()
    val contentColor = if (checked) deep.ink else palette.ink
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        visualModifier = Modifier.height(height),
        style = surfaceStyle,
        palette = surfacePalette,
        shape = shape,
        enabled = enabled,
        onClick = { onCheckedChange(!checked) },
        role = Role.Checkbox,
        semanticsModifier = Modifier.semantics {
            this.selected = checked
            this.toggleableState = ToggleableState(checked)
        },
    ) {
        ButtonContent(text, contentColor, size, leadingIcon, null, Modifier.padding(horizontal = 18.dp))
    }
}

/** 玻璃图标按钮：Filled / Tonal / Plain 三态 + toggle 选中态；icon 收到内容色。 */
@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    icon: @Composable (Color) -> Unit,
    size: GlassComponentSize = GlassComponentSize.Medium,
    variant: GlassButtonVariant = GlassButtonVariant.Tonal,
    selected: Boolean = false,
    enabled: Boolean = true,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    contentDescription: String? = null,
) {
    val boxSize = size.iconButtonSize()
    val deep = palette.deepPalette()
    val filled = variant == GlassButtonVariant.Filled || variant == GlassButtonVariant.Elevated || selected
    val contentColor = if (filled) deep.ink else palette.ink
    if (variant == GlassButtonVariant.Text && !selected) {
        GlassPlainPress(
            modifier = modifier,
            visualModifier = Modifier.size(boxSize),
            enabled = enabled,
            onClick = onClick,
            role = Role.Button,
            contentDescription = contentDescription,
        ) {
            icon(contentColor)
        }
    } else {
        GlassSurface(
            backdrop = backdrop,
            modifier = modifier,
            visualModifier = Modifier.size(boxSize),
            style = if (filled) style.deepButton().copy(cornerRadius = boxSize / 2) else style.subtleSurface().copy(cornerRadius = boxSize / 2),
            palette = if (filled) deep else palette,
            shape = CircleShape,
            enabled = enabled,
            onClick = onClick,
            role = Role.Button,
            contentDescription = contentDescription,
        ) {
            icon(contentColor)
        }
    }
}

/** 分裂按钮：主操作 + 下拉菜单触发器（2dp 间隔，M3E 规格）。 */
@Composable
fun GlassSplitButton(
    label: String,
    onClick: () -> Unit,
    menuItems: List<GlassMenuItem>,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    size: GlassComponentSize = GlassComponentSize.Medium,
    enabled: Boolean = true,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    menuContentDescription: String = "More options",
) {
    var expanded by remember { mutableStateOf(false) }
    val height = size.buttonHeight()
    val deep = palette.deepPalette()
    Box(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlassSurface(
                backdrop = backdrop,
                visualModifier = Modifier.height(height),
                style = style.deepButton(),
                palette = deep,
                shape = RoundedCornerShape(topStart = height / 2, bottomStart = height / 2, topEnd = 8.dp, bottomEnd = 8.dp),
                enabled = enabled,
                onClick = onClick,
                role = Role.Button,
            ) {
                ButtonContent(label, deep.ink, size, leadingIcon, null, Modifier.padding(start = 18.dp, end = 14.dp))
            }
            Spacer(Modifier.width(2.dp))
            GlassSurface(
                backdrop = backdrop,
                visualModifier = Modifier.height(height).width(height),
                style = style.deepButton(),
                palette = deep,
                shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = height / 2, bottomEnd = height / 2),
                enabled = enabled,
                onClick = { expanded = true },
                role = Role.Button,
                contentDescription = menuContentDescription,
            ) {
                ChevronGlyph(deep.ink, up = expanded)
            }
        }
        GlassDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = menuItems,
            backdrop = backdrop,
            palette = palette,
            modifier = Modifier.padding(top = height + 6.dp),
        )
    }
}

/** 按钮组：standard（带间隔）或 connected（相连共享胶囊），支持单选 / 多选。 */
@Composable
fun GlassButtonGroup(
    options: List<String>,
    selectedIndices: Set<Int>,
    onSelectedChange: (Set<Int>) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    connected: Boolean = true,
    multiSelect: Boolean = false,
    size: GlassComponentSize = GlassComponentSize.Medium,
    enabled: Boolean = true,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val height = size.buttonHeight()
    val deep = palette.deepPalette()
    fun toggle(index: Int) {
        val next = when {
            multiSelect -> if (index in selectedIndices) selectedIndices - index else selectedIndices + index
            index in selectedIndices -> emptySet()
            else -> setOf(index)
        }
        onSelectedChange(next)
    }
    val horizontalPadding = when (size) {
        GlassComponentSize.Small -> 14.dp
        GlassComponentSize.Medium -> 18.dp
        GlassComponentSize.Large -> 22.dp
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (connected) 2.dp else 12.dp),
    ) {
        val itemRole = if (multiSelect) Role.Checkbox else Role.RadioButton
        options.forEachIndexed { index, label ->
            val isSelected = index in selectedIndices
            // 对齐 M3E：connected 组间距 2dp、内角 8dp（cornerValueSmall）；
            // 选中项变为全圆角胶囊（connectedButtonCheckedShape = cornerFull）。
            val shape = if (!connected) {
                RoundedCornerShape(50)
            } else if (isSelected) {
                RoundedCornerShape(50)
            } else {
                val start = if (index == 0) height / 2 else 8.dp
                val end = if (index == options.lastIndex) height / 2 else 8.dp
                RoundedCornerShape(topStart = start, bottomStart = start, topEnd = end, bottomEnd = end)
            }
            GlassSurface(
                backdrop = backdrop,
                visualModifier = Modifier.height(height),
                style = if (isSelected) style.deepButton() else style.subtleSurface(),
                palette = if (isSelected) deep else palette,
                shape = shape,
                enabled = enabled,
                onClick = { toggle(index) },
                role = itemRole,
                semanticsModifier = Modifier.semantics {
                    this.selected = isSelected
                    if (multiSelect) this.toggleableState = ToggleableState(isSelected)
                },
                expandTouchTarget = !connected,
            ) {
                GlassLabel(
                    label,
                    if (isSelected) deep.ink else palette.ink,
                    fontSize = size.buttonFont(),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = horizontalPadding),
                )
            }
        }
    }
}

/** M3E 分段按钮（连接式单选按钮组）。 */
@Composable
fun GlassSegmentedButtons(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    GlassButtonGroup(
        options = options,
        selectedIndices = setOf(selectedIndex),
        onSelectedChange = { set -> set.firstOrNull()?.let(onSelect) },
        backdrop = backdrop,
        modifier = modifier,
        connected = true,
        multiSelect = false,
        enabled = enabled,
        palette = palette,
        style = style,
    )
}

/** 玻璃 FAB：默认 56dp，Small 40dp / Large 82dp，超过 96dp 可直接用 size 参数。 */
@Composable
fun GlassFab(
    onClick: () -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    size: GlassComponentSize = GlassComponentSize.Medium,
    enabled: Boolean = true,
    icon: @Composable (Color) -> Unit,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    contentDescription: String? = null,
) {
    val boxSize = size.fabSize()
    val deep = palette.deepPalette()
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        visualModifier = Modifier.size(boxSize),
        style = style.deepButton().copy(cornerRadius = boxSize / 2, shadowRadius = 16.dp, shadowAlpha = 0.22f),
        palette = deep,
        shape = CircleShape,
        enabled = enabled,
        onClick = onClick,
        role = Role.Button,
        contentDescription = contentDescription,
    ) {
        icon(deep.ink)
    }
}

/** 玻璃扩展 FAB：图标 + 文字，M3E 三档高度 56 / 64 / 80（此处 Small/Medium/Large 为 44/56/68 紧凑档）。 */
@Composable
fun GlassExtendedFab(
    text: String,
    onClick: () -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    size: GlassComponentSize = GlassComponentSize.Medium,
    enabled: Boolean = true,
    icon: (@Composable (Color) -> Unit)? = null,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val height = size.extendedFabHeight()
    val deep = palette.deepPalette()
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        visualModifier = Modifier.height(height),
        style = style.deepButton().copy(cornerRadius = height / 2, shadowRadius = 16.dp, shadowAlpha = 0.22f),
        palette = deep,
        shape = RoundedCornerShape(50),
        enabled = enabled,
        onClick = onClick,
        role = Role.Button,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                icon(deep.ink)
                Spacer(Modifier.width(10.dp))
            }
            GlassLabel(text, deep.ink, fontSize = size.buttonFont())
        }
    }
}

data class GlassFabMenuItem(
    val label: String,
    val icon: @Composable (Color) -> Unit,
    val onClick: () -> Unit,
)

/** M3E FAB 菜单：触发器（+ 旋转成 ×）向上展开 2–6 个带标签的圆钮动作。 */
@Composable
fun GlassFabMenu(
    backdrop: GlassBackdrop,
    items: List<GlassFabMenuItem>,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {},
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    toggleContentDescription: String = "Menu",
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = glassMotionSpec(GlassMotion.expressiveFastSpatial()),
        label = "fabMenuRotation",
    )
    val deep = palette.deepPalette()
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom),
    ) {
        items.forEach { item ->
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(glassMotionSpec(GlassMotion.expressiveDefaultEffects())) +
                    expandVertically(glassMotionSpec(GlassMotion.expressiveFastSpatial())),
                exit = fadeOut(glassMotionSpec(GlassMotion.expressiveFastEffects())) +
                    shrinkVertically(glassMotionSpec(GlassMotion.expressiveFastSpatial())),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GlassSurface(
                        backdrop = backdrop,
                        style = style.subtleSurface(),
                        palette = palette,
                        shape = RoundedCornerShape(50),
                        onClick = {
                            item.onClick()
                            onExpandedChange(false)
                        },
                        role = Role.Button,
                    ) {
                        GlassLabel(item.label, palette.ink, fontSize = 13, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                    }
                    GlassSurface(
                        backdrop = backdrop,
                        visualModifier = Modifier.size(46.dp),
                        style = style.deepButton().copy(cornerRadius = 23.dp),
                        palette = deep,
                        shape = CircleShape,
                        onClick = {
                            item.onClick()
                            onExpandedChange(false)
                        },
                        role = Role.Button,
                        contentDescription = item.label,
                    ) {
                        item.icon(deep.ink)
                    }
                }
            }
        }
        GlassSurface(
            backdrop = backdrop,
            visualModifier = Modifier.size(56.dp),
            style = style.deepButton().copy(cornerRadius = 28.dp, shadowRadius = 18.dp, shadowAlpha = 0.24f),
            palette = deep,
            shape = CircleShape,
            onClick = { onExpandedChange(!expanded) },
            role = Role.Button,
            contentDescription = toggleContentDescription,
        ) {
            Box(Modifier.graphicsLayer { rotationZ = rotation }) {
                PlusGlyph(deep.ink)
            }
        }
    }
}

/** 悬浮工具栏：横向胶囊玻璃条，直接放 GlassToolbarItem 列表（可带文字），选中态用深色玻璃。 */
@Composable
fun GlassFloatingToolbar(
    backdrop: GlassBackdrop,
    items: List<GlassToolbarItem>,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        style = style.tonalButton().copy(cornerRadius = 32.dp, shadowRadius = 18.dp, shadowAlpha = 0.18f, tintDensity = 0.24f),
        palette = palette,
        shape = RoundedCornerShape(32.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items.forEach { item -> ToolbarItemContent(item, backdrop, palette, style) }
        }
    }
}

/** 纵向悬浮工具栏（M3E VerticalFloatingToolbar）。 */
@Composable
fun GlassVerticalFloatingToolbar(
    backdrop: GlassBackdrop,
    items: List<GlassToolbarItem>,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        style = style.tonalButton().copy(cornerRadius = 32.dp, shadowRadius = 18.dp, shadowAlpha = 0.18f, tintDensity = 0.24f),
        palette = palette,
        shape = RoundedCornerShape(32.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items.forEach { item -> ToolbarItemContent(item, backdrop, palette, style) }
        }
    }
}

@Composable
private fun ToolbarItemContent(
    item: GlassToolbarItem,
    backdrop: GlassBackdrop,
    palette: GlassPalette,
    style: GlassStyle,
) {
    val deep = palette.deepPalette()
    val contentColor = if (item.selected) deep.ink else palette.ink.copy(alpha = if (item.enabled) 1f else 0.45f)
    GlassSurface(
        backdrop = backdrop,
        visualModifier = Modifier.height(40.dp),
        style = if (item.selected) style.deepButton().copy(cornerRadius = 20.dp) else style.subtleSurface().copy(cornerRadius = 20.dp, tintDensity = 0.08f, shadowAlpha = 0.05f),
        palette = if (item.selected) deep else palette,
        shape = RoundedCornerShape(20.dp),
        enabled = item.enabled,
        onClick = item.onClick,
        role = Role.Button,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (item.label != null) 14.dp else 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) { item.icon(item.selected) }
            if (item.label != null) {
                Spacer(Modifier.width(6.dp))
                GlassLabel(item.label, contentColor, fontSize = 13, fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Medium)
            }
        }
    }
}

@Composable
internal fun PlusGlyph(color: Color) {
    Canvas(Modifier.size(20.dp)) {
        val s = size.minDimension
        val stroke = s * 0.11f
        drawLine(color, Offset(s * 0.5f, s * 0.16f), Offset(s * 0.5f, s * 0.84f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(s * 0.16f, s * 0.5f), Offset(s * 0.84f, s * 0.5f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

@Composable
internal fun ChevronGlyph(color: Color, up: Boolean = false) {
    Canvas(Modifier.size(18.dp)) {
        val s = size.minDimension
        val stroke = s * 0.11f
        if (up) {
            drawLine(color, Offset(s * 0.2f, s * 0.62f), Offset(s * 0.5f, s * 0.34f), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.5f, s * 0.34f), Offset(s * 0.8f, s * 0.62f), strokeWidth = stroke, cap = StrokeCap.Round)
        } else {
            drawLine(color, Offset(s * 0.2f, s * 0.38f), Offset(s * 0.5f, s * 0.66f), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.5f, s * 0.66f), Offset(s * 0.8f, s * 0.38f), strokeWidth = stroke, cap = StrokeCap.Round)
        }
    }
}

@Composable
internal fun CheckGlyph(color: Color, strokeWidthFactor: Float = 0.12f) {
    val path = remember { Path() }
    Canvas(Modifier.size(18.dp)) {
        val s = size.minDimension
        path.reset()
        path.moveTo(s * 0.2f, s * 0.52f)
        path.lineTo(s * 0.42f, s * 0.74f)
        path.lineTo(s * 0.82f, s * 0.28f)
        drawPath(path, color, style = Stroke(width = s * strokeWidthFactor, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
