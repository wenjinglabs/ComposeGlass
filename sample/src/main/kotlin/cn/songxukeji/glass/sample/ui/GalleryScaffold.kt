package cn.songxukeji.glass.sample.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.songxukeji.glass.GlassBackdrop
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import cn.songxukeji.glass.GlassTheme
import cn.songxukeji.glass.glassBackdrop
import cn.songxukeji.glass.rememberGlassBackdrop
import cn.songxukeji.glass.sample.ui.pages.HomePage
import cn.songxukeji.glass.sample.ui.pages.PalettePage
import cn.songxukeji.glass.sample.ui.pages.PlaygroundPage
import cn.songxukeji.glass.sample.ui.pages.UsagePage
import cn.songxukeji.glass.seaGlass

enum class GalleryPage(val title: String, val glyph: Glyph) {
    Home("Home", Glyph.Home),
    Palettes("Palettes", Glyph.Palettes),
    Playground("Playground", Glyph.Playground),
    Usage("Usage", Glyph.Usage),
}

@Composable
fun GalleryApp() {
    val backdrop = rememberGlassBackdrop()
    var page by remember { mutableStateOf(GalleryPage.Home) }
    var paletteIndex by remember { mutableIntStateOf(0) }
    var style by remember { mutableStateOf(GlassStyle.Regular) }
    var forceFallback by remember { mutableStateOf(false) }
    val palette = PaletteEntries[paletteIndex].palette

    GlassTheme(palette = palette, style = style) {
        Box(Modifier.fillMaxSize()) {
            GalleryBackground(
                modifier = Modifier
                    .fillMaxSize()
                    .glassBackdrop(backdrop),
            )

            when (page) {
                GalleryPage.Home -> HomePage(
                    backdrop = backdrop,
                    forceFallback = forceFallback,
                    onOpenPalettes = { page = GalleryPage.Palettes },
                    onOpenPlayground = { page = GalleryPage.Playground },
                )

                GalleryPage.Palettes -> PalettePage(
                    backdrop = backdrop,
                    forceFallback = forceFallback,
                    selectedIndex = paletteIndex,
                    onSelect = { paletteIndex = it },
                )

                GalleryPage.Playground -> PlaygroundPage(
                    backdrop = backdrop,
                    palette = palette,
                    style = style,
                    forceFallback = forceFallback,
                    onStyleChange = { style = it },
                    onPaletteSelected = { paletteIndex = it },
                    onFallbackChange = { forceFallback = it },
                )

                GalleryPage.Usage -> UsagePage(
                    backdrop = backdrop,
                    forceFallback = forceFallback,
                )
            }

            GalleryBottomBar(
                backdrop = backdrop,
                palette = palette,
                current = page,
                forceFallback = forceFallback,
                onSelect = { page = it },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun GalleryBottomBar(
    backdrop: GlassBackdrop,
    palette: GlassPalette,
    current: GalleryPage,
    forceFallback: Boolean,
    onSelect: (GalleryPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barStyle = GlassStyle.Regular.copy(
        cornerRadius = 30.dp,
        shadowRadius = 18.dp,
        shadowAlpha = 0.2f,
        tintDensity = 0.5f,
    )
    val shape = RoundedCornerShape(30.dp)
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .seaGlass(
                backdrop = backdrop,
                style = barStyle,
                palette = palette,
                shape = shape,
                forceFallback = forceFallback,
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GalleryPage.entries.forEach { candidate ->
            val selected = candidate == current
            val ink = palette.ink
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (selected) ink.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable { onSelect(candidate) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                GlyphIcon(
                    glyph = candidate.glyph,
                    color = ink.copy(alpha = if (selected) 1f else 0.72f),
                    size = 20.dp,
                )
                Text(
                    text = candidate.title,
                    color = ink.copy(alpha = if (selected) 1f else 0.72f),
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}
