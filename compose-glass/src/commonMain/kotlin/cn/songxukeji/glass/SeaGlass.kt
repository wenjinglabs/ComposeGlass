package cn.songxukeji.glass

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.dp
import cn.songxukeji.glass.internal.SeaGlassDrawCache
import cn.songxukeji.glass.internal.TumbledShape
import cn.songxukeji.glass.internal.drawFallbackSurface
import cn.songxukeji.glass.internal.drawSeaGlassSurface
import cn.songxukeji.glass.internal.rememberSeaGlassSurfaceShader
import cn.songxukeji.glass.internal.supportsBackdropLens
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.shadow.Shadow

/**
 * 海盐玻璃材质修饰符：采样 [backdrop] 背后的内容并施加模糊、色控、边缘折射/色散，
 * 再叠一层体积染色 + 沙蚀颗粒 + 粉笔感边缘亮光。
 *
 * 非圆角矩形 [shape] 会自动跳过折射；[forceFallback] 为 true 时强制使用渐变+描边退化外观（预览/调试用）。
 */
@Composable
fun Modifier.seaGlass(
    backdrop: GlassBackdrop,
    style: GlassStyle = GlassTheme.style,
    palette: GlassPalette = GlassTheme.palette,
    shape: Shape = RoundedCornerShape(style.cornerRadius),
    forceFallback: Boolean = false,
): Modifier {
    // 小控件不采样背景、不叠模糊/折射/阴影时，直接画轻量渐变+亮边即可：
    // 省掉每块玻璃一个离屏层 + RuntimeShader，避免一屏几十个控件时拖垮帧率。
    val lightweight = !forceFallback &&
        style.frostRadius.value <= 0f &&
        style.refractionHeight.value <= 0f &&
        style.refractionAmount.value <= 0f &&
        style.shadowAlpha <= 0f
    val shader = if (lightweight) null else rememberSeaGlassSurfaceShader()
    val drawCache = remember { SeaGlassDrawCache() }
    val effectModifier = remember(backdrop, style, palette, shape, forceFallback, shader, drawCache, lightweight) {
        val lensSupported = !forceFallback && style.tumble <= 0f && shape.supportsBackdropLens()
        val effectiveShape =
            if (style.tumble > 0f && shape.supportsBackdropLens()) {
                TumbledShape(shape, style.tumble, style.seed)
            } else {
                shape
            }
        val shadowAlpha = style.shadowAlpha.coerceIn(0f, 1f)
        if (lightweight) {
            Modifier.drawBehind {
                drawFallbackSurface(style = style, palette = palette, shape = effectiveShape, cache = drawCache)
            }
        } else {
            Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { effectiveShape },
                effects = {
                    val frost = style.frostRadius.toPx().coerceAtLeast(0f)
                    if (frost > 0f) {
                        blur(frost, TileMode.Clamp)
                    }
                    val saturation = style.saturation.coerceAtLeast(0f)
                    if (style.brightness != 0f || saturation != 1f) {
                        colorControls(
                            brightness = style.brightness,
                            contrast = 1f,
                            saturation = saturation,
                        )
                    }
                    if (lensSupported) {
                        val refractionHeight = style.refractionHeight.toPx().coerceAtLeast(0f)
                        val refractionAmount = style.refractionAmount.toPx().coerceAtLeast(0f)
                        if (refractionHeight > 0f && refractionAmount > 0f) {
                            lens(
                                refractionHeight = refractionHeight,
                                refractionAmount = refractionAmount,
                                depthEffect = false,
                                chromaticAberration = style.chromaticAberration,
                            )
                        }
                    }
                },
                highlight = null,
                shadow = if (shadowAlpha > 0f && style.shadowRadius > 0.dp) {
                    {
                        Shadow(
                            radius = style.shadowRadius,
                            color = Color.Black.copy(alpha = shadowAlpha),
                        )
                    }
                } else {
                    null
                },
                onDrawSurface = {
                    if (forceFallback || shader == null) {
                        drawFallbackSurface(
                            style = style,
                            palette = palette,
                            shape = effectiveShape,
                            cache = drawCache,
                        )
                    } else {
                        drawSeaGlassSurface(
                            shader = shader,
                            style = style,
                            palette = palette,
                            shape = effectiveShape,
                            cache = drawCache,
                        )
                    }
                },
            )
        }
    }
    return this.then(effectModifier)
}
