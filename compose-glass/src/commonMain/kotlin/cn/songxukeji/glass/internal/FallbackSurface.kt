package cn.songxukeji.glass.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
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

/** 亮边 alpha 的共享规格：shader 大表面与轻量 fallback 小控件保持一致。 */
internal fun glassRimAlpha(rimGlow: Float): Float = 0.55f * rimGlow.coerceIn(0f, 1f)

/** 亮边线宽（px）的共享规格：随 coarseness 微调，并与屏幕 density 对齐。 */
internal fun glassRimStrokeWidth(coarseness: Float, density: Float): Float =
    (1.1f + 0.3f * coarseness.coerceIn(0f, 1f)) * density

/**
 * 无 RuntimeShader（或显式强调退化路径）时的海盐材质：Oklab 渐变染色 + 内描边亮边。
 * [cache] 复用轮廓 Path，避免轻量小控件每次 draw 都分配新的 Path。
 */
internal fun DrawScope.drawFallbackSurface(
    style: GlassStyle,
    palette: GlassPalette,
    shape: Shape,
    cache: SeaGlassDrawCache,
) {
    val tint = fallbackTint(style)
    val path = cache.pathFor(shape, size, layoutDirection, this)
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
        drawPath(
            path = path,
            color = palette.rim.copy(alpha = glassRimAlpha(rimGlow)),
            style = Stroke(width = glassRimStrokeWidth(style.coarseness, density)),
        )
    }
}
