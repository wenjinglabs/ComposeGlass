package cn.songxukeji.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 海盐玻璃材质参数。0..1 的 Float 参数在绘制时会做 coerceIn 兜底。
 */
@Immutable
data class GlassStyle(
    val cornerRadius: Dp = 24.dp,
    val frostRadius: Dp = 18.dp,
    val refractionHeight: Dp = 12.dp,
    val refractionAmount: Dp = 20.dp,
    val chromaticAberration: Boolean = false,
    val tintDensity: Float = 0.45f,
    val coarseness: Float = 0.35f,
    val rimGlow: Float = 0.5f,
    val saturation: Float = 1.05f,
    val brightness: Float = 0f,
    val shadowRadius: Dp = 16.dp,
    val shadowAlpha: Float = 0.12f,
) {
    companion object {
        /** 大模糊、低染色、小折射。 */
        val Thin = GlassStyle(
            frostRadius = 26.dp,
            refractionHeight = 8.dp,
            refractionAmount = 12.dp,
            tintDensity = 0.28f,
            coarseness = 0.22f,
            rimGlow = 0.38f,
            shadowRadius = 20.dp,
            shadowAlpha = 0.08f,
        )

        /** 默认。 */
        val Regular = GlassStyle()

        /** 小模糊、高染色、强颗粒与亮边。 */
        val Thick = GlassStyle(
            frostRadius = 10.dp,
            refractionHeight = 10.dp,
            refractionAmount = 16.dp,
            tintDensity = 0.64f,
            coarseness = 0.62f,
            rimGlow = 0.78f,
            shadowRadius = 12.dp,
            shadowAlpha = 0.18f,
        )

        /** 极低染色、高折射、开色散。 */
        val Clear = GlassStyle(
            frostRadius = 4.dp,
            refractionHeight = 18.dp,
            refractionAmount = 30.dp,
            chromaticAberration = true,
            tintDensity = 0.14f,
            coarseness = 0.12f,
            rimGlow = 0.6f,
            shadowRadius = 18.dp,
            shadowAlpha = 0.1f,
        )
    }
}
