package cn.songxukeji.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 海盐玻璃材质参数。0..1 的 Float 参数在绘制时会做 coerceIn 兜底。
 *
 * [tumble]、[thickness]、[bulge]、[transmission]、[lightDegrees]、[seed] 的名称、范围与语义
 * 参照 mttmcknn/sea-glass（Apache-2.0）验证过的海玻璃配方；[tumble] > 0 时使用 seeded 磨圆轮廓，
 * 此时跳过 Backdrop 的边缘折射（折射只支持规整圆角矩形），保留模糊、色控、染色、颗粒与亮边。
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
    /** 轮廓磨圆程度：短边比例，范围 0..0.065；0 表示规整圆角矩形。 */
    val tumble: Float = 0f,
    /** 光学厚度（0..14.dp），放大体积染色吸收。 */
    val thickness: Dp = 6.dp,
    /** 体部鼓胀/弧度（0..1），越大中心越饱满。 */
    val bulge: Float = 0.65f,
    /** 底部透射光（0..1），在玻璃下缘叠一层透出的亮光。 */
    val transmission: Float = 0.58f,
    /** 受光方位角（度）：0 在上方，90 在右侧，默认 315 表示左上受光。 */
    val lightDegrees: Float = 315f,
    /** 每块玻璃的稳定身份，用于 [tumble] 轮廓与颗粒的确定性变化。 */
    val seed: Int = 42,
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

        /** 默认（规整圆角矩形，走完整折射管线）。 */
        val Regular = GlassStyle()

        /** 小模糊、高染色、强颗粒与亮边。 */
        val Thick = GlassStyle(
            frostRadius = 10.dp,
            refractionHeight = 10.dp,
            refractionAmount = 16.dp,
            tintDensity = 0.64f,
            coarseness = 0.62f,
            rimGlow = 0.78f,
            shadowRadius = 14.dp,
            shadowAlpha = 0.18f,
            thickness = 9.dp,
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
            thickness = 4.dp,
        )

        /** 参考配方：映射自 mttmcknn/sea-glass 的 Reference 预设（带磨圆轮廓，跳过折射）。 */
        val Reference = GlassStyle(
            frostRadius = 18.dp,
            refractionHeight = 0.dp,
            refractionAmount = 0.dp,
            tintDensity = 0.55f,
            coarseness = 0.48f,
            rimGlow = 0.55f,
            shadowRadius = 12.dp,
            shadowAlpha = 0.14f,
            tumble = 0.025f,
            thickness = 6.dp,
            bulge = 0.65f,
            transmission = 0.58f,
            lightDegrees = 315f,
            seed = 42,
        )

        /** 强磨圆配方：映射自 mttmcknn/sea-glass 的 Tumbled 预设。 */
        val Tumbled = GlassStyle(
            frostRadius = 20.dp,
            refractionHeight = 0.dp,
            refractionAmount = 0.dp,
            tintDensity = 0.72f,
            coarseness = 0.68f,
            rimGlow = 0.62f,
            shadowRadius = 14.dp,
            shadowAlpha = 0.18f,
            tumble = 0.055f,
            thickness = 9.dp,
            bulge = 0.80f,
            transmission = 0.48f,
            lightDegrees = 315f,
            seed = 42,
        )

        /** 安静配方：映射自 mttmcknn/sea-glass 的 Quiet 预设。 */
        val Quiet = GlassStyle(
            frostRadius = 14.dp,
            refractionHeight = 0.dp,
            refractionAmount = 0.dp,
            tintDensity = 0.38f,
            coarseness = 0.23f,
            rimGlow = 0.40f,
            shadowRadius = 8.dp,
            shadowAlpha = 0.10f,
            tumble = 0.012f,
            thickness = 3.dp,
            bulge = 0.38f,
            transmission = 0.66f,
            lightDegrees = 315f,
            seed = 42,
        )
    }
}
