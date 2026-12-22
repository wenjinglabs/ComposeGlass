package cn.songxukeji.glass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.glassMotionSpec

internal val glassDefaultWeekdays: List<String> =
    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

internal fun glassDefaultMonthTitle(year: Int, month: Int): String =
    "$year-${month.toString().padStart(2, '0')}"

internal fun glassDefaultSelectedLabel(year: Int, month: Int, day: Int): String =
    "Selected: $year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"

internal fun glassDaysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    else -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
}

/** 周一 = 0 …… 周日 = 6 的当月 1 号星期。 */
internal fun glassFirstWeekdayMonday(year: Int, month: Int): Int {
    var y = year
    var m = month
    if (m < 3) {
        m += 12
        y -= 1
    }
    val k = y % 100
    val j = y / 100
    // Zeller：h=0 周六, 1 周日, 2 周一 ... 6 周五
    val h = (1 + 13 * (m + 1) / 5 + k + k / 4 + j / 4 + 5 * j) % 7
    val mondayBased = (h + 5) % 7
    return mondayBased
}

/** 玻璃日期选择器：月份切换 + 一~日日历网格，选中日深色玻璃圆点。 */
@Composable
fun GlassDatePicker(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    initialYear: Int = 2026,
    initialMonth: Int = 12,
    initialDay: Int = 19,
    onDateSelected: (year: Int, month: Int, day: Int) -> Unit = { _, _, _ -> },
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    weekdays: List<String> = glassDefaultWeekdays,
    monthTitle: (year: Int, month: Int) -> String = { y, m -> glassDefaultMonthTitle(y, m) },
    selectedLabel: (year: Int, month: Int, day: Int) -> String = { y, m, d -> glassDefaultSelectedLabel(y, m, d) },
    previousMonthContentDescription: String = "Previous month",
    nextMonthContentDescription: String = "Next month",
) {
    var year by remember { mutableIntStateOf(initialYear) }
    var month by remember { mutableIntStateOf(initialMonth) }
    var day by remember { mutableIntStateOf(initialDay) }
    val ink = palette.ink
    val deep = palette.deepPalette()

    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        style = style.cardSurface().copy(cornerRadius = 24.dp, tintDensity = 0.26f),
        palette = palette,
        shape = RoundedCornerShape(24.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MonthNavButton(
                    glyph = "‹",
                    contentDescription = previousMonthContentDescription,
                    enabled = true,
                    palette = palette,
                    style = style,
                    onClick = {
                        if (month == 1) {
                            month = 12
                            year -= 1
                        } else month -= 1
                    },
                    backdrop = backdrop,
                )
                GlassLabel(monthTitle(year, month), ink, fontSize = 15, fontWeight = FontWeight.Bold)
                MonthNavButton(
                    glyph = "›",
                    contentDescription = nextMonthContentDescription,
                    enabled = true,
                    palette = palette,
                    style = style,
                    onClick = {
                        if (month == 12) {
                            month = 1
                            year += 1
                        } else month += 1
                    },
                    backdrop = backdrop,
                )
            }
            Row(Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val label = weekdays.getOrNull(col).orEmpty()
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        GlassLabel(label, ink.copy(alpha = 0.6f), fontSize = 11, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            val days = glassDaysInMonth(year, month)
            val first = glassFirstWeekdayMonday(year, month)
            val totalCells = ((first + days + 6) / 7) * 7
            for (row in 0 until totalCells / 7) {
                Row(Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val cell = row * 7 + col
                        val d = cell - first + 1
                        Box(Modifier.weight(1f).height(36.dp), contentAlignment = Alignment.Center) {
                            if (d in 1..days) {
                                val selected = d == day
                                val isSelected = selected
                                val interaction = remember { MutableInteractionSource() }
                                val labelColor = if (selected) deep.ink else ink
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .then(
                                            if (selected) {
                                                Modifier.clip(CircleShape).background(deep.tint)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource = interaction,
                                            indication = null,
                                            role = Role.Button,
                                        ) {
                                            day = d
                                            onDateSelected(year, month, d)
                                        }
                                        .semantics {
                                            this.selected = isSelected
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    GlassLabel(d.toString(), labelColor, fontSize = 13, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
            GlassLabel(
                selectedLabel(year, month, day),
                ink.copy(alpha = 0.62f),
                fontSize = 11,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun MonthNavButton(
    glyph: String,
    contentDescription: String,
    enabled: Boolean,
    palette: GlassPalette,
    style: GlassStyle,
    backdrop: GlassBackdrop,
    onClick: () -> Unit,
) {
    GlassSurface(
        backdrop = backdrop,
        modifier = Modifier.size(34.dp),
        style = style.subtleSurface().copy(cornerRadius = 17.dp, tintDensity = 0.14f),
        palette = palette,
        shape = CircleShape,
        enabled = enabled,
        onClick = onClick,
        role = Role.Button,
        contentDescription = contentDescription,
    ) {
        androidx.compose.material3.Text(
            glyph,
            color = palette.ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

/** 玻璃时间选择器：24 小时制，小时/分钟步进按钮 + 数字显示。 */
@Composable
fun GlassTimePicker(
    hour: Int,
    minute: Int,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    palette: GlassPalette = GlassTheme.palette,
    style: GlassStyle = GlassTheme.style,
    hourIncreaseContentDescription: String = "Increase hour",
    hourDecreaseContentDescription: String = "Decrease hour",
    minuteIncreaseContentDescription: String = "Increase minute",
    minuteDecreaseContentDescription: String = "Decrease minute",
) {
    val ink = palette.ink
    val h = ((hour % 24) + 24) % 24
    val m = ((minute % 60) + 60) % 60
    GlassSurface(
        backdrop = backdrop,
        modifier = modifier,
        style = style.cardSurface().copy(cornerRadius = 24.dp, tintDensity = 0.26f),
        palette = palette,
        shape = RoundedCornerShape(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TimeColumn(
                value = h.toString().padStart(2, '0'),
                onUp = { onTimeChange((h + 1) % 24, m) },
                onDown = { onTimeChange((h + 23) % 24, m) },
                backdrop = backdrop,
                palette = palette,
                style = style,
                upContentDescription = hourIncreaseContentDescription,
                downContentDescription = hourDecreaseContentDescription,
            )
            androidx.compose.material3.Text(":", color = ink, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            TimeColumn(
                value = m.toString().padStart(2, '0'),
                onUp = { onTimeChange(h, (m + 1) % 60) },
                onDown = { onTimeChange(h, (m + 59) % 60) },
                backdrop = backdrop,
                palette = palette,
                style = style,
                upContentDescription = minuteIncreaseContentDescription,
                downContentDescription = minuteDecreaseContentDescription,
            )
        }
    }
}

@Composable
private fun TimeColumn(
    value: String,
    onUp: () -> Unit,
    onDown: () -> Unit,
    backdrop: GlassBackdrop,
    palette: GlassPalette,
    style: GlassStyle,
    upContentDescription: String,
    downContentDescription: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StepButton("+", backdrop, palette, style, onUp, upContentDescription)
        androidx.compose.material3.Text(
            text = value,
            color = palette.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(52.dp),
        )
        StepButton("−", backdrop, palette, style, onDown, downContentDescription)
    }
}

@Composable
private fun StepButton(
    glyph: String,
    backdrop: GlassBackdrop,
    palette: GlassPalette,
    style: GlassStyle,
    onClick: () -> Unit,
    contentDescription: String,
) {
    GlassSurface(
        backdrop = backdrop,
        modifier = Modifier.size(34.dp),
        style = style.subtleSurface().copy(cornerRadius = 17.dp, tintDensity = 0.14f),
        palette = palette,
        shape = CircleShape,
        onClick = onClick,
        role = Role.Button,
        contentDescription = contentDescription,
    ) {
        androidx.compose.material3.Text(
            glyph,
            color = palette.ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}
