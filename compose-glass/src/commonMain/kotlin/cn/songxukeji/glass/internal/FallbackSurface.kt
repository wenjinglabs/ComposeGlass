package cn.songxukeji.glass.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle

internal data class FallbackTint(val alpha: Float, val deepMix: Float)

internal fun fallbackTint(style: GlassStyle): FallbackTint {
    val density = style.tintDensity.coerceIn(0f, 1f)
    return FallbackTint(
        alpha = (0.22f + density * 0.52f).coerceIn(0f, 1f),
        deepMix = (0.25f + density * 0.6f).coerceIn(0f, 1f),
    )
}

/**
 * 无 RuntimeShader（或显式强调退化路径）时的海盐材质：Oklab 渐变染色 + 内描边亮边。
 */
internal fun DrawScope.drawFallbackSurface(
    style: GlassStyle,
    palette: GlassPalette,
    shape: Shape,
) {
    val tint = fallbackTint(style)
    val path = Path().also { it.addOutline(shape.createOutline(size, layoutDirection, this)) }
    val deepColor = OklabMath.mixInOklab(palette.tint, palette.tintDeep, tint.deepMix)

    clipPath(path) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    palette.tint.copy(alpha = tint.alpha),
                    deepColor.copy(alpha = tint.alpha),
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
        )
    }

    val rimGlow = style.rimGlow.coerceIn(0f, 1f)
    if (rimGlow > 0f) {
        val coarseness = style.coarseness.coerceIn(0f, 1f)
        drawPath(
            path = path,
            color = palette.rim.copy(alpha = 0.85f * rimGlow),
            style = Stroke(width = 1.5f * (1f + 0.5f * coarseness) * density),
        )
    }
}
