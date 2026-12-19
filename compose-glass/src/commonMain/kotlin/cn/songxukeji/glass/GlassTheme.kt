package cn.songxukeji.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalGlassPalette = staticCompositionLocalOf { GlassPalette.SeafoamMint }

val LocalGlassStyle = staticCompositionLocalOf { GlassStyle.Regular }

object GlassTheme {
    val palette: GlassPalette
        @Composable get() = LocalGlassPalette.current

    val style: GlassStyle
        @Composable get() = LocalGlassStyle.current
}

@Composable
fun GlassTheme(
    palette: GlassPalette = GlassPalette.SeafoamMint,
    style: GlassStyle = GlassStyle.Regular,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalGlassPalette provides palette,
        LocalGlassStyle provides style,
        content = content,
    )
}
