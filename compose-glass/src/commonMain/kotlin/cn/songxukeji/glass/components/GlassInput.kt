package cn.songxukeji.glass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.glassMotionSpec
import cn.songxukeji.glass.seaGlass

/** 玻璃下拉菜单：支持嵌套子菜单（children 展开/收起），M3E 形变入场（scale .92→1 + fade）。 */
@Composable
fun GlassDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<GlassMenuItem>,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(glassMotionSpec(GlassMotion.expressiveDefaultEffects())) +
            scaleIn(glassMotionSpec(GlassMotion.expressiveDefaultSpatial()), initialScale = 0.92f),
        exit = fadeOut(glassMotionSpec(GlassMotion.expressiveFastEffects())) + scaleOut(targetScale = 0.96f),
        modifier = modifier,
    ) {
        GlassSurface(
            backdrop = backdrop,
            style = style.cardSurface().copy(cornerRadius = 18.dp, shadowRadius = 20.dp, shadowAlpha = 0.2f, tintDensity = 0.42f),
            palette = palette,
            shape = RoundedCornerShape(18.dp),
            contentAlignment = Alignment.TopStart,
        ) {
            Column(Modifier.padding(vertical = 6.dp).width(210.dp)) {
                items.forEach { item ->
                    MenuItemRow(item, backdrop, palette, style, onDismissRequest)
                }
            }
        }
    }
}

@Composable
private fun MenuItemRow(
    item: GlassMenuItem,
    backdrop: GlassBackdrop,
    palette: GlassPalette,
    style: GlassStyle,
    onDismissRequest: () -> Unit,
) {
    var childrenExpanded by remember { mutableStateOf(false) }
    val ink = palette.ink
    val interaction = remember { MutableInteractionSource() }
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = item.enabled,
                ) {
                    if (item.children.isNotEmpty()) {
                        childrenExpanded = !childrenExpanded
                    } else {
                        item.onClick()
                        onDismissRequest()
                    }
                }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item.leadingIcon?.invoke()
            GlassLabel(
                text = item.text,
                color = ink.copy(alpha = if (item.enabled) 1f else 0.42f),
                fontSize = 14,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            if (item.children.isNotEmpty()) {
                ChevronGlyph(ink.copy(alpha = 0.7f), up = childrenExpanded)
            } else {
                item.trailingIcon?.invoke()
            }
        }
        AnimatedVisibility(visible = childrenExpanded) {
            Column(Modifier.padding(start = 18.dp)) {
                item.children.forEach { child ->
                    MenuItemRow(child, backdrop, palette, style, onDismissRequest)
                }
            }
        }
    }
}

/** 玻璃文本输入框：标签 + 占位 + 前后图标插槽，使用 BasicTextField。 */
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val ink = palette.ink
    val shape = RoundedCornerShape(18.dp)
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier.fillMaxWidth(),
        style = style.subtleSurface().copy(cornerRadius = 18.dp, tintDensity = 0.2f),
        palette = palette,
        shape = shape,
        enabled = enabled,
        contentAlignment = Alignment.CenterStart,
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
            if (label != null) {
                GlassLabel(label, ink.copy(alpha = 0.66f), fontSize = 12, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                leadingIcon?.invoke(ink.copy(alpha = 0.75f))
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = singleLine,
                    textStyle = TextStyle(color = ink, fontSize = 15.sp, fontWeight = FontWeight.Medium),
                    cursorBrush = SolidColor(ink),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty() && placeholder != null) {
                                GlassLabel(placeholder, ink.copy(alpha = 0.45f), fontSize = 15, fontWeight = FontWeight.Normal)
                            }
                            inner()
                        }
                    },
                )
                trailingIcon?.invoke(ink.copy(alpha = 0.75f))
            }
        }
    }
}

/** 玻璃搜索栏：收起态胶囊，点击展开建议列表；再次点击或选中后收起。 */
@Composable
fun GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {},
    suggestions: List<String> = emptyList(),
    onSuggestionClick: (String) -> Unit = {},
    placeholder: String = "Search",
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    val ink = palette.ink
    val shape = RoundedCornerShape(28.dp)
    Column(modifier.fillMaxWidth()) {
        GlassSurface(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            style = style.subtleSurface().copy(cornerRadius = 28.dp, tintDensity = 0.22f),
            palette = palette,
            shape = shape,
            onClick = { onExpandedChange(!expanded) },
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SearchGlyph(ink.copy(alpha = 0.8f))
                if (expanded) {
                    Box(Modifier.weight(1f)) {
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = TextStyle(color = ink, fontSize = 15.sp),
                            cursorBrush = SolidColor(ink),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (query.isEmpty()) {
                                        GlassLabel(placeholder, ink.copy(alpha = 0.45f), fontSize = 15, fontWeight = FontWeight.Normal)
                                    }
                                    inner()
                                }
                            },
                        )
                    }
                    if (query.isNotEmpty()) {
                        GlassPlainPress(
                            modifier = Modifier.size(26.dp),
                            onClick = { onQueryChange("") },
                            role = androidx.compose.ui.semantics.Role.Button,
                            contentDescription = "Clear search",
                        ) {
                            CloseGlyph(ink)
                        }
                    }
                } else {
                    GlassLabel(placeholder, ink.copy(alpha = 0.5f), fontSize = 15, fontWeight = FontWeight.Normal, modifier = Modifier.weight(1f))
                }
            }
        }
        AnimatedVisibility(visible = expanded && suggestions.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            GlassSurface(
                backdrop = backdrop,
                modifier = Modifier.fillMaxWidth(),
                style = style.cardSurface().copy(cornerRadius = 18.dp, tintDensity = 0.36f),
                palette = palette,
                shape = RoundedCornerShape(18.dp),
                contentAlignment = Alignment.TopStart,
            ) {
                Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    suggestions.filter { query.isEmpty() || it.contains(query, ignoreCase = true) }.forEach { suggestion ->
                        val interaction = remember(suggestion) { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(interactionSource = interaction, indication = null) {
                                    onQueryChange(suggestion)
                                    onSuggestionClick(suggestion)
                                    onExpandedChange(false)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SearchGlyph(ink.copy(alpha = 0.6f), size = 16.dp)
                            GlassLabel(suggestion, ink, fontSize = 14, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

/** 滚轮选择字段：玻璃胶囊显示当前项 + 下拉菜单列出选项。 */
@Composable
fun GlassScrollField(
    options: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    label: String? = null,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
) {
    var expanded by remember { mutableStateOf(false) }
    val ink = palette.ink
    Box(modifier) {
        GlassSurface(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            style = style.subtleSurface().copy(cornerRadius = 18.dp, tintDensity = 0.2f),
            palette = palette,
            shape = RoundedCornerShape(18.dp),
            onClick = { expanded = true },
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    if (label != null) {
                        GlassLabel(label, ink.copy(alpha = 0.62f), fontSize = 11, fontWeight = FontWeight.SemiBold)
                    }
                    GlassLabel(options.getOrElse(selectedIndex) { "" }, ink, fontSize = 15, fontWeight = FontWeight.Medium)
                }
                ChevronGlyph(ink.copy(alpha = 0.75f), up = expanded)
            }
        }
        GlassDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = options.mapIndexed { index, option ->
                GlassMenuItem(
                    text = option,
                    trailingIcon = if (index == selectedIndex) ({ CheckGlyph(palette.tintDeep) }) else null,
                    onClick = { onSelectedChange(index) },
                )
            },
            backdrop = backdrop,
            palette = palette,
            style = style,
            modifier = Modifier.padding(top = 56.dp),
        )
    }
}

@Composable
internal fun SearchGlyph(color: Color, size: androidx.compose.ui.unit.Dp = 18.dp) {
    Canvas(Modifier.size(size)) {
        val s = this.size.minDimension
        val stroke = Stroke(width = s * 0.1f, cap = StrokeCap.Round)
        drawCircle(color, radius = s * 0.29f, center = Offset(s * 0.43f, s * 0.43f), style = stroke)
        drawLine(color, Offset(s * 0.64f, s * 0.64f), Offset(s * 0.88f, s * 0.88f), strokeWidth = s * 0.11f, cap = StrokeCap.Round)
    }
}

@Composable
internal fun CloseGlyph(color: Color, size: androidx.compose.ui.unit.Dp = 18.dp) {
    Canvas(Modifier.size(size)) {
        val s = this.size.minDimension
        val stroke = s * 0.11f
        drawLine(color, Offset(s * 0.22f, s * 0.22f), Offset(s * 0.78f, s * 0.78f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(s * 0.78f, s * 0.22f), Offset(s * 0.22f, s * 0.78f), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}
