@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package cn.songxukeji.glass.sample.ui.pages

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassMotion
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.glassJellyPress
import cn.songxukeji.glass.sample.ui.GlassBox
import cn.songxukeji.glass.sample.ui.GlassPanel
import cn.songxukeji.glass.sample.ui.GlassPill
import cn.songxukeji.glass.sample.ui.Glyph
import cn.songxukeji.glass.sample.ui.GlyphIcon
import cn.songxukeji.glass.sample.ui.MaterialMorphShape
import cn.songxukeji.glass.sample.ui.PageHeader
import cn.songxukeji.glass.sample.ui.PaletteEntries
import cn.songxukeji.glass.sample.ui.SectionLabel
import cn.songxukeji.glass.seaGlass

@Composable
fun UsagePage(
    backdrop: GlassBackdrop,
    forceFallback: Boolean,
) {
    val palette = GlassTheme.palette
    val style = GlassTheme.style
    val ink = palette.ink
    val cardShape = RoundedCornerShape(26.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PageHeader(
            backdrop = backdrop,
            title = "Usage",
            subtitle = "用 Modifier.seaGlass 组合出的常见形态",
            forceFallback = forceFallback,
        )

        // 1. Cards
        SectionLabel("卡片 Cards")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassPanel(
                backdrop = backdrop,
                modifier = Modifier.weight(1f),
                style = style.copy(cornerRadius = 24.dp),
                palette = palette,
                shape = RoundedCornerShape(24.dp),
                forceFallback = forceFallback,
            ) {
                Text("Regular", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Modifier.seaGlass(...)", color = ink.copy(alpha = 0.72f), fontSize = 11.sp)
            }
            GlassPanel(
                backdrop = backdrop,
                modifier = Modifier.weight(1f),
                style = GlassStyle.Thick.copy(cornerRadius = 24.dp),
                palette = palette,
                shape = RoundedCornerShape(24.dp),
                forceFallback = forceFallback,
            ) {
                Text("Thick", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("高染色 · 强颗粒", color = ink.copy(alpha = 0.72f), fontSize = 11.sp)
            }
        }

        // 2. Pills & chips
        SectionLabel("胶囊与标签 Pills & Chips")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PaletteEntries.take(5).forEachIndexed { index, entry ->
                GlassPill(
                    backdrop = backdrop,
                    text = entry.name,
                    palette = entry.palette,
                    style = GlassStyle.Regular,
                    forceFallback = forceFallback,
                    selected = index == 0,
                )
            }
        }

        // 3. Buttons
        SectionLabel("按钮 Buttons")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassBox(
                backdrop = backdrop,
                style = style.copy(cornerRadius = 24.dp, tintDensity = 0.68f),
                palette = palette,
                shape = RoundedCornerShape(24.dp),
                forceFallback = forceFallback,
                onClick = {},
            ) {
                Text(
                    "Continue",
                    color = ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 26.dp, vertical = 13.dp),
                )
            }
            GlassBox(
                backdrop = backdrop,
                modifier = Modifier.size(52.dp),
                style = style.copy(cornerRadius = 26.dp, tintDensity = 0.6f),
                palette = palette,
                shape = RoundedCornerShape(50),
                forceFallback = forceFallback,
                onClick = {},
                contentAlignment = Alignment.Center,
            ) {
                GlyphIcon(Glyph.Add, ink, size = 22.dp)
            }
        }

        // 4. Search bar
        SectionLabel("搜索栏 Search bar")
        GlassBox(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(cornerRadius = 26.dp),
            palette = palette,
            shape = RoundedCornerShape(26.dp),
            forceFallback = forceFallback,
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlyphIcon(Glyph.Search, ink.copy(alpha = 0.8f), size = 18.dp)
                Text("Search sea glass…", color = ink.copy(alpha = 0.66f), fontSize = 14.sp)
            }
        }

        // 5. List items
        SectionLabel("列表项 List items")
        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(cornerRadius = 26.dp),
            palette = palette,
            shape = cardShape,
            forceFallback = forceFallback,
            padding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        ) {
            val items = listOf(
                Triple(PaletteEntries[0], "Seafoam Mint", "Regular · frost 18dp"),
                Triple(PaletteEntries[1], "Cobalt Tide", "Thick · frost 10dp"),
                Triple(PaletteEntries[5], "Kelp Forest", "Clear · dispersion on"),
            )
            items.forEachIndexed { index, (entry, title, subtitle) ->
                val p = entry.palette
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(p.tintDeep.copy(alpha = 0.85f)),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(title, color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(subtitle, color = ink.copy(alpha = 0.68f), fontSize = 11.sp)
                    }
                    Text("›", color = ink.copy(alpha = 0.7f), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                if (index < items.lastIndex) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(1.dp)
                            .background(ink.copy(alpha = 0.12f)),
                    )
                }
            }
        }

        // 6. Floating tab bar
        SectionLabel("悬浮 Tab 栏 Tab bar")
        GlassBox(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = GlassStyle.Regular.copy(cornerRadius = 30.dp, tintDensity = 0.5f),
            palette = palette,
            shape = RoundedCornerShape(30.dp),
            forceFallback = forceFallback,
        ) {
            Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("Tide" to Glyph.Home, "Shells" to Glyph.Palettes, "Optics" to Glyph.Playground)
                    .forEachIndexed { index, (label, glyph) ->
                        val selected = index == 0
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (selected) ink.copy(alpha = 0.14f) else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GlyphIcon(glyph, ink.copy(alpha = if (selected) 1f else 0.7f), size = 16.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                label,
                                color = ink.copy(alpha = if (selected) 1f else 0.7f),
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
            }
        }

        // 7. FABs
        SectionLabel("FAB")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassBox(
                backdrop = backdrop,
                modifier = Modifier.size(58.dp),
                style = style.copy(cornerRadius = 29.dp, tintDensity = 0.72f, shadowAlpha = 0.24f),
                palette = palette,
                shape = RoundedCornerShape(50),
                forceFallback = forceFallback,
                onClick = {},
                contentAlignment = Alignment.Center,
            ) {
                GlyphIcon(Glyph.Add, ink, size = 24.dp)
            }
            GlassBox(
                backdrop = backdrop,
                style = style.copy(cornerRadius = 29.dp, tintDensity = 0.72f, shadowAlpha = 0.24f),
                palette = palette,
                shape = RoundedCornerShape(50),
                forceFallback = forceFallback,
                onClick = {},
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GlyphIcon(Glyph.Sparkle, ink, size = 18.dp)
                    Text("New glass", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 8. M3E MaterialShapes morph
        SectionLabel("M3E 形状变形 MaterialShapes")
        val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided) }
        var morphed by remember { mutableStateOf(false) }
        val morphProgress by animateFloatAsState(
            targetValue = if (morphed) 1f else 0f,
            animationSpec = GlassMotion.expressiveDefaultSpatial(),
            label = "shapeMorph",
        )
        val morphShape = remember(morph, morphProgress) { MaterialMorphShape(morph, morphProgress) }
        val morphInteraction = remember { MutableInteractionSource() }
        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(cornerRadius = 26.dp),
            palette = palette,
            shape = cardShape,
            forceFallback = forceFallback,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .glassJellyPress(morphInteraction, intensity = 0.8f)
                        .seaGlass(
                            backdrop = backdrop,
                            style = style.copy(
                                cornerRadius = 36.dp,
                                tintDensity = 0.72f,
                                shadowRadius = 14.dp,
                                shadowAlpha = 0.2f,
                            ),
                            palette = palette,
                            shape = morphShape,
                            forceFallback = forceFallback,
                        )
                        .clickable(interactionSource = morphInteraction, indication = null) { morphed = !morphed },
                    contentAlignment = Alignment.Center,
                ) {
                    GlyphIcon(Glyph.Sparkle, ink, size = 26.dp)
                }
                Column(Modifier.weight(1f)) {
                    Text("MaterialShapes.Morph", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (morphed) "Circle → Cookie9Sided" else "Circle（点击变形）",
                        color = ink.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                    )
                    Text(
                        "M3E 默认空间弹簧驱动 morph，glassJellyPress 按压。",
                        color = ink.copy(alpha = 0.62f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
            }
        }

        // 8. Dialog-like panel
        SectionLabel("弹层卡片 Dialog-like")
        GlassPanel(
            backdrop = backdrop,
            modifier = Modifier.fillMaxWidth(),
            style = GlassStyle.Regular.copy(
                cornerRadius = 30.dp,
                tintDensity = 0.82f,
                shadowRadius = 26.dp,
                shadowAlpha = 0.24f,
            ),
            palette = palette,
            shape = RoundedCornerShape(30.dp),
            forceFallback = forceFallback,
        ) {
            Text("Enable sea glass?", color = ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "玻璃会实时采样背景内容并折射；在不支持 shader 的设备上自动退化为渐变染色。",
                color = ink.copy(alpha = 0.8f),
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                GlassPill(backdrop, "Cancel", palette = palette, forceFallback = forceFallback)
                GlassPill(backdrop, "Apply", palette = palette, forceFallback = forceFallback, selected = true, onClick = {})
            }
        }

        // 9. Shapes & fallback
        SectionLabel("形状 Shapes")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassBox(
                backdrop = backdrop,
                modifier = Modifier.size(84.dp),
                style = GlassStyle.Regular.copy(cornerRadius = 42.dp, tintDensity = 0.6f),
                palette = GlassPalette.SeaLavender,
                shape = CircleShape,
                forceFallback = forceFallback,
                contentAlignment = Alignment.Center,
            ) {
                GlyphIcon(Glyph.Sparkle, GlassPalette.SeaLavender.ink, size = 30.dp)
            }
            GlassPanel(
                backdrop = backdrop,
                modifier = Modifier.weight(1f),
                style = GlassStyle.Regular.copy(cornerRadius = 22.dp),
                palette = palette,
                shape = CutCornerShape(22.dp),
                forceFallback = forceFallback,
            ) {
                Text("CutCornerShape", color = ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text("非圆角矩形：跳过折射，保留模糊/染色/亮边。", color = ink.copy(alpha = 0.72f), fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
    }
}
