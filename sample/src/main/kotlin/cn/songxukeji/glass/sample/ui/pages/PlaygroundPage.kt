package cn.songxukeji.glass.sample.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.sample.ui.GlassPanel
import cn.songxukeji.glass.sample.ui.GlassPill
import cn.songxukeji.glass.sample.ui.PageHeader
import cn.songxukeji.glass.sample.ui.PaletteEntries
import cn.songxukeji.glass.sample.ui.PresetEntries
import cn.songxukeji.glass.seaGlass
import java.util.Locale

@Composable
fun PlaygroundPage(
    backdrop: GlassBackdrop,
    palette: GlassPalette,
    dynamicColor: Boolean,
    m3Role: cn.songxukeji.glass.GlassColorRole,
    reducedMotion: Boolean,
    onReducedMotionChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onM3RoleChange: (cn.songxukeji.glass.GlassColorRole) -> Unit,
    onPaletteSelected: (Int) -> Unit,
) {
    // 预设/滑杆状态只留在 Playground 内：拖动滑杆只重组本页与预览卡，
    // 不再让整个 GalleryApp 跟着重组。
    var style by remember { mutableStateOf(GlassStyle.Regular) }
    var forceFallback by remember { mutableStateOf(false) }
    val ink = palette.ink
    val baseStyle = cn.songxukeji.glass.GlassTheme.style
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        PageHeader(
            backdrop = backdrop,
            title = "调参台",
            subtitle = "实时调参 · 预设 / 调色板 / 光学参数 / 动态取色",
        )

        // Live preview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .seaGlass(
                    backdrop = backdrop,
                    style = style.copy(
                        cornerRadius = 30.dp,
                        shadowRadius = maxOf(style.shadowRadius, 18.dp),
                    ),
                    palette = palette,
                    shape = RoundedCornerShape(30.dp),
                    forceFallback = forceFallback,
                )
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("实时预览", color = ink, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text(
                String.format(
                    Locale.US,
                    "磨砂 %.0fdp · 折射 %.0f/%.0fdp",
                    style.frostRadius.value,
                    style.refractionHeight.value,
                    style.refractionAmount.value,
                ),
                color = ink.copy(alpha = 0.76f),
                fontSize = 12.sp,
            )
            Text(
                String.format(
                    Locale.US,
                    "染色 %.2f · 颗粒 %.2f · 亮边 %.2f · 饱和 %.2f",
                    style.tintDensity,
                    style.coarseness,
                    style.rimGlow,
                    style.saturation,
                ),
                color = ink.copy(alpha = 0.76f),
                fontSize = 12.sp,
            )
            Text(
                if (forceFallback) "当前：退化外观（渐变 + 描边）" else "当前：完整管线（Backdrop + 海盐 shader）",
                color = ink.copy(alpha = 0.64f),
                fontSize = 11.sp,
            )
        }

        // Presets + palettes
        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = baseStyle.copy(cornerRadius = 26.dp),
            palette = palette,
            shape = RoundedCornerShape(26.dp),
        ) {
            Text("预设", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PresetEntries.forEach { entry ->
                    GlassPill(
                        backdrop = backdrop,
                        text = entry.name,
                        palette = palette,
                        style = GlassStyle.Regular,
                        selected = entry.style == style,
                        onClick = { style = entry.style },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("调色板", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaletteEntries.forEachIndexed { index, entry ->
                    val p = entry.palette
                    val selected = !dynamicColor && p == palette
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(p.tint, p.tintDeep)))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) ink else Color.White.copy(alpha = 0.6f),
                                shape = CircleShape,
                            )
                            .clickable { onPaletteSelected(index) },
                    )
                }
            }
        }

        // Material You dynamic color
        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = baseStyle.copy(cornerRadius = 26.dp),
            palette = palette,
            shape = RoundedCornerShape(26.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Material You 动态取色", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Android 12+ 读取系统动态取色，低版本回退到本库品牌色",
                        color = ink.copy(alpha = 0.66f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
                Switch(
                    checked = dynamicColor,
                    onCheckedChange = onDynamicColorChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = palette.tint,
                        checkedTrackColor = palette.ink,
                        uncheckedThumbColor = palette.rim,
                        uncheckedTrackColor = palette.ink.copy(alpha = 0.25f),
                        uncheckedBorderColor = palette.ink.copy(alpha = 0.4f),
                    ),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                cn.songxukeji.glass.GlassColorRole.entries.forEach { role ->
                    val selected = dynamicColor && m3Role == role
                    val roleLabel = when (role) {
                        cn.songxukeji.glass.GlassColorRole.Primary -> "主色"
                        cn.songxukeji.glass.GlassColorRole.Secondary -> "次色"
                        cn.songxukeji.glass.GlassColorRole.Tertiary -> "第三色"
                        cn.songxukeji.glass.GlassColorRole.SurfaceContainer -> "表面容器"
                    }
                    GlassPill(
                        backdrop = backdrop,
                        text = roleLabel,
                        palette = palette,
                        style = GlassStyle.Regular,
                        selected = selected,
                        onClick = {
                            onM3RoleChange(role)
                            onDynamicColorChange(true)
                        },
                    )
                }
            }
        }

        // Sliders and toggles
        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = baseStyle.copy(cornerRadius = 26.dp),
            palette = palette,
            shape = RoundedCornerShape(26.dp),
        ) {
            Text("光学参数", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            ParamSlider("磨砂半径", style.frostRadius.value, 0f..40f, "%.0f dp") {
                style = style.copy(frostRadius = it.dp)
            }
            ParamSlider("折射宽度", style.refractionHeight.value, 0f..28f, "%.0f dp") {
                style = style.copy(refractionHeight = it.dp)
            }
            ParamSlider("折射强度", style.refractionAmount.value, 0f..40f, "%.0f dp") {
                style = style.copy(refractionAmount = it.dp)
            }
            ParamSlider("染色浓度", style.tintDensity, 0f..1f, "%.2f") {
                style = style.copy(tintDensity = it)
            }
            ParamSlider("颗粒粗细", style.coarseness, 0f..1f, "%.2f") {
                style = style.copy(coarseness = it)
            }
            ParamSlider("边缘亮光", style.rimGlow, 0f..1f, "%.2f") {
                style = style.copy(rimGlow = it)
            }
            ParamSlider("饱和度", style.saturation, 0.5f..1.6f, "%.2f") {
                style = style.copy(saturation = it)
            }
            Spacer(Modifier.height(6.dp))
            ToggleRow(
                label = "色散",
                checked = style.chromaticAberration,
                palette = palette,
                onCheckedChange = { style = style.copy(chromaticAberration = it) },
            )
            ToggleRow(
                label = "模拟退化（无折射/颗粒）",
                checked = forceFallback,
                palette = palette,
                onCheckedChange = { forceFallback = it },
            )
            ToggleRow(
                label = "减少动效（150ms 无回弹）",
                checked = reducedMotion,
                palette = palette,
                onCheckedChange = onReducedMotionChange,
            )
            Spacer(Modifier.height(10.dp))
            GlassPill(
                backdrop = backdrop,
                text = "重置为默认",
                palette = palette,
                onClick = {
                    style = GlassStyle.Regular
                    forceFallback = false
                },
            )
        }
    }
}

@Composable
private fun ParamSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    format: String,
    onValueChange: (Float) -> Unit,
) {
    val ink = cn.songxukeji.glass.GlassTheme.palette.ink
    val palette = cn.songxukeji.glass.GlassTheme.palette
    Column(Modifier.padding(top = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text(String.format(Locale.US, format, value), color = ink.copy(alpha = 0.72f), fontSize = 11.sp)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = ink,
                activeTrackColor = palette.tintDeep,
                inactiveTrackColor = ink.copy(alpha = 0.2f),
            ),
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    palette: GlassPalette,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.tint,
                checkedTrackColor = palette.ink,
                uncheckedThumbColor = palette.rim,
                uncheckedTrackColor = palette.ink.copy(alpha = 0.25f),
                uncheckedBorderColor = palette.ink.copy(alpha = 0.4f),
            ),
        )
    }
}
