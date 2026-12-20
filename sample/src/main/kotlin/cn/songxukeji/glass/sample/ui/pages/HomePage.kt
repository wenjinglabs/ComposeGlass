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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.sample.ui.GlassPanel
import cn.songxukeji.glass.sample.ui.GlassPill
import cn.songxukeji.glass.sample.ui.Glyph
import cn.songxukeji.glass.sample.ui.GlyphIcon
import cn.songxukeji.glass.sample.ui.PaletteEntries
import cn.songxukeji.glass.sample.ui.hexArgb
import cn.songxukeji.glass.sample.ui.tideglass.TideglassScene
import cn.songxukeji.glass.seaGlass

private const val QuickStartCode = """val backdrop = rememberGlassBackdrop()

Box(Modifier.glassBackdrop(backdrop)) {
    VividBackground()
}

Column(
    Modifier.seaGlass(
        backdrop = backdrop
    )
) {
    Text("Sea Glass")
}"""

@Composable
fun HomePage(
    backdrop: GlassBackdrop,
    forceFallback: Boolean,
    onOpenPalettes: () -> Unit,
    onOpenPlayground: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenTideglass: (TideglassScene) -> Unit,
) {
    val palette = GlassTheme.palette
    val style = GlassTheme.style

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 150.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .seaGlass(
                    backdrop = backdrop,
                    style = style.copy(cornerRadius = 24.dp, shadowRadius = 14.dp),
                    palette = palette,
                    shape = RoundedCornerShape(24.dp),
                    forceFallback = forceFallback,
                )
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Compose Glass", color = palette.ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(
                    "海盐玻璃 · Compose 材质库",
                    color = palette.ink.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                )
            }
            GlyphIcon(Glyph.Sparkle, palette.ink, size = 22.dp)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .seaGlass(
                    backdrop = backdrop,
                    style = style.copy(cornerRadius = 32.dp, shadowRadius = 22.dp, shadowAlpha = 0.16f),
                    palette = palette,
                    shape = RoundedCornerShape(32.dp),
                    forceFallback = forceFallback,
                )
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("海盐玻璃", color = palette.ink, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Text(
                "粉彩磨砂、圆润透光边缘与细沙蚀刻的哑光质感，同时真实采样并折射玻璃背后的内容。",
                color = palette.ink.copy(alpha = 0.84f),
                fontSize = 14.sp,
                lineHeight = 21.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassPill(backdrop, "v1.0.0", palette = palette, forceFallback = forceFallback)
                GlassPill(
                    backdrop,
                    if (forceFallback) "退化预览" else "背景采样驱动",
                    palette = palette,
                    forceFallback = forceFallback,
                )
            }
        }

        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(cornerRadius = 26.dp),
            palette = palette,
            shape = RoundedCornerShape(26.dp),
            forceFallback = forceFallback,
        ) {
            Text("M3E 玻璃组件库", color = palette.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "对照 Compose Material 3 Catalog 的 41 类组件：按钮、输入、导航、反馈与过渡",
                color = palette.ink.copy(alpha = 0.72f),
                fontSize = 11.sp,
            )
            Spacer(Modifier.height(10.dp))
            GlassPill(
                backdrop = backdrop,
                text = "打开组件目录（41）",
                palette = palette,
                forceFallback = forceFallback,
                onClick = onOpenCatalog,
            )
        }

        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(cornerRadius = 26.dp),
            palette = palette,
            shape = RoundedCornerShape(26.dp),
            forceFallback = forceFallback,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "8 种海盐调色板",
                    color = palette.ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "查看全部 ›",
                    color = palette.ink.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenPalettes)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            PaletteEntries.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { entry ->
                        val p = entry.palette
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .seaGlass(
                                    backdrop = backdrop,
                                    style = style.copy(
                                        cornerRadius = 16.dp,
                                        frostRadius = 0.dp,
                                        shadowRadius = 8.dp,
                                        shadowAlpha = 0.08f,
                                    ),
                                    palette = p,
                                    shape = RoundedCornerShape(16.dp),
                                    forceFallback = forceFallback,
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Brush.horizontalGradient(listOf(p.tint, p.tintDeep))),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(entry.name, color = p.ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                entry.hexNote,
                                color = p.ink.copy(alpha = 0.68f),
                                fontSize = 9.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(cornerRadius = 26.dp),
            palette = palette,
            shape = RoundedCornerShape(26.dp),
            forceFallback = forceFallback,
        ) {
            Text("Tideglass 场景复刻", color = palette.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "按 Tideglass Standard 素材图复刻：运动 / 群聊 / 智能家居",
                color = palette.ink.copy(alpha = 0.72f),
                fontSize = 11.sp,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TideglassScene.entries.forEach { scene ->
                    GlassPill(
                        backdrop = backdrop,
                        text = scene.label,
                        palette = palette,
                        forceFallback = forceFallback,
                        onClick = { onOpenTideglass(scene) },
                    )
                }
            }
        }

        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(cornerRadius = 26.dp),
            palette = palette,
            shape = RoundedCornerShape(26.dp),
            forceFallback = forceFallback,
        ) {
            Text("三步接入", color = palette.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                QuickStartCode,
                color = palette.ink.copy(alpha = 0.9f),
                fontSize = 11.sp,
                lineHeight = 17.sp,
                fontFamily = FontFamily.Monospace,
            )
            Spacer(Modifier.height(10.dp))
            GlassPill(
                backdrop = backdrop,
                text = "去调参台",
                palette = palette,
                forceFallback = forceFallback,
                onClick = onOpenPlayground,
            )
        }

        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(cornerRadius = 26.dp),
            palette = GlassPalette.ObsidianTide,
            shape = RoundedCornerShape(26.dp),
            forceFallback = forceFallback,
        ) {
            val p = GlassPalette.ObsidianTide
            Text("黑曜潮汐 · 深色预演", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "深色海盐调色板演示 · ${p.tint.hexArgb()} / ${p.rim.hexArgb()}",
                color = p.ink.copy(alpha = 0.72f),
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
internal fun SwatchDot(color: androidx.compose.ui.graphics.Color) {
    Box(
        Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.55f), CircleShape),
    )
}
