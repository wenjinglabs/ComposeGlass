package cn.songxukeji.glass.internal

import androidx.compose.ui.graphics.Color
import kotlin.math.cbrt
import kotlin.math.exp
import kotlin.math.pow

/** 感知均匀的 Oklab 颜色坐标。 */
internal data class Oklab(val l: Float, val a: Float, val b: Float)

/** sRGB <-> Oklab 转换，以及海盐体积染色用的 Beer-Lambert 透射率。 */
internal object OklabMath {

    fun rgbToOklab(color: Color): Oklab {
        val r = srgbToLinear(color.red.toDouble())
        val g = srgbToLinear(color.green.toDouble())
        val b = srgbToLinear(color.blue.toDouble())

        val l = 0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b
        val m = 0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b
        val s = 0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b

        val l_ = cbrt(l)
        val m_ = cbrt(m)
        val s_ = cbrt(s)

        return Oklab(
            l = (0.2104542553 * l_ + 0.7936177850 * m_ - 0.0040720468 * s_).toFloat(),
            a = (1.9779984951 * l_ - 2.4285922050 * m_ + 0.4505937099 * s_).toFloat(),
            b = (0.0259040371 * l_ + 0.7827717662 * m_ - 0.8086757660 * s_).toFloat(),
        )
    }

    fun oklabToColor(lab: Oklab, alpha: Float = 1f): Color {
        val l = lab.l.toDouble()
        val a = lab.a.toDouble()
        val b = lab.b.toDouble()

        val l_ = l + 0.3963377774 * a + 0.2158037573 * b
        val m_ = l - 0.1055613458 * a - 0.0638541728 * b
        val s_ = l - 0.0894841775 * a - 1.2914855480 * b

        val l3 = l_ * l_ * l_
        val m3 = m_ * m_ * m_
        val s3 = s_ * s_ * s_

        val r = 4.0767416621 * l3 - 3.3077115913 * m3 + 0.2309699292 * s3
        val g = -1.2684380046 * l3 + 2.6097574011 * m3 - 0.3413193965 * s3
        val bl = -0.0041960863 * l3 - 0.7034186147 * m3 + 1.7076147010 * s3

        return Color(
            red = linearToSrgb(r).toFloat().coerceIn(0f, 1f),
            green = linearToSrgb(g).toFloat().coerceIn(0f, 1f),
            blue = linearToSrgb(bl).toFloat().coerceIn(0f, 1f),
            alpha = alpha.coerceIn(0f, 1f),
        )
    }

    fun mixInOklab(start: Color, stop: Color, fraction: Float): Color {
        val t = fraction.coerceIn(0f, 1f)
        val from = rgbToOklab(start)
        val to = rgbToOklab(stop)
        return oklabToColor(
            Oklab(
                l = from.l + (to.l - from.l) * t,
                a = from.a + (to.a - from.a) * t,
                b = from.b + (to.b - from.b) * t,
            ),
            alpha = start.alpha + (stop.alpha - start.alpha) * t,
        )
    }

    /** Beer-Lambert 透射率 T = exp(-density * thickness)。 */
    fun transmittance(density: Float, thickness: Float): Float {
        val d = density.coerceAtLeast(0f)
        val t = thickness.coerceAtLeast(0f)
        return exp(-(d * t).toDouble()).toFloat()
    }

    private fun srgbToLinear(channel: Double): Double {
        return if (channel <= 0.04045) channel / 12.92
        else ((channel + 0.055) / 1.055).pow(2.4)
    }

    private fun linearToSrgb(channel: Double): Double {
        return if (channel <= 0.0031308) channel * 12.92
        else 1.055 * channel.coerceAtLeast(0.0).pow(1.0 / 2.4) - 0.055
    }
}
