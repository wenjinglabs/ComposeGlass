package cn.songxukeji.glass.sample.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.sample.ui.GlassPanel
import cn.songxukeji.glass.sample.ui.PageHeader
import cn.songxukeji.glass.sample.ui.PaletteEntries
import cn.songxukeji.glass.sample.ui.hexArgb

@Composable
fun PalettePage(
    backdrop: GlassBackdrop,
    forceFallback: Boolean,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val style = GlassTheme.style
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        PageHeader(
            backdrop = backdrop,
            title = "Palettes",
            subtitle = "8 套海盐调色板 · 点击切换全局主题",
            forceFallback = forceFallback,
        )

        PaletteEntries.forEachIndexed { index, entry ->
            val p = entry.palette
            val selected = index == selectedIndex
            GlassPanel(
                backdrop = backdrop,
                modifier = Modifier.fillMaxWidth(),
                style = style.copy(cornerRadius = 26.dp),
                palette = p,
                shape = RoundedCornerShape(26.dp),
                forceFallback = forceFallback,
                onClick = { onSelect(index) },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(entry.name, color = p.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(entry.hexNote, color = p.ink.copy(alpha = 0.68f), fontSize = 11.sp)
                    }
                    if (selected) {
                        Text(
                            text = "当前",
                            color = p.ink,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(p.ink.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SwatchDot(p.tint)
                    SwatchDot(p.tintDeep)
                    SwatchDot(p.rim)
                    SwatchDot(p.ink)
                }
                Spacer(Modifier.height(10.dp))
                Text("海盐玻璃 Sea Glass 0123", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(
                    "tint ${p.tint.hexArgb()} · deep ${p.tintDeep.hexArgb()}",
                    color = p.ink.copy(alpha = 0.62f),
                    fontSize = 10.sp,
                )
            }
        }
    }
}
