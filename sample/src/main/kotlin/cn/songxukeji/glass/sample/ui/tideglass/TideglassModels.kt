package cn.songxukeji.glass.sample.ui.tideglass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle

enum class TideglassScene(val label: String) {
    Fitness("Fitness · Tern"),
    Messages("Messages · Shoal"),
    SmartHome("Smart home · Hearth"),
}

enum class TideglassPattern { Contour, Fish, Warm }

/**
 * 品牌色直接取自 Tideglass Standard 的 kit/tideglass-presets.css（MIT）：
 * kelly / lavender / amber。
 */
@Immutable
data class TideglassBrand(
    val tint: Color,
    val deep: Color,
    val ink: Color,
    val rimA: Color,
    val rimB: Color,
    val rimC: Color,
) {
    val ground: Color get() = lerp(Color(0xFFF5F7F7), tint, 0.10f)
    val deepTile: Color get() = lerp(deep, tint, 0.22f)
    val inkSoft: Color get() = ink.copy(alpha = 0.72f)
    val inkFaint: Color get() = ink.copy(alpha = 0.56f)
    val separator: Color get() = ink.copy(alpha = 0.10f)

    val cardPalette: GlassPalette
        get() = GlassPalette(tint = tint, tintDeep = deep, rim = Color.White, ink = ink)

    val deepPalette: GlassPalette
        get() = GlassPalette(tint = deepTile, tintDeep = deep, rim = rimA, ink = Color.White)

    companion object {
        val Kelly = TideglassBrand(
            tint = Color(0xFF6EC28F),
            deep = Color(0xFF1C6A3E),
            ink = Color(0xFF10291B),
            rimA = Color(0xFFCDF2DA),
            rimB = Color(0xFFFFE2A8),
            rimC = Color(0xFFC6E3FF),
        )

        val Lavender = TideglassBrand(
            tint = Color(0xFFA894D8),
            deep = Color(0xFF5A3F9C),
            ink = Color(0xFF221A38),
            rimA = Color(0xFFD9CCFF),
            rimB = Color(0xFFF7C2E2),
            rimC = Color(0xFFCDEBFF),
        )

        val Amber = TideglassBrand(
            tint = Color(0xFFE2A35E),
            deep = Color(0xFF8A4A12),
            ink = Color(0xFF2E1D0E),
            rimA = Color(0xFFFFE0B3),
            rimB = Color(0xFFF7C1C1),
            rimC = Color(0xFFD7EEDB),
        )
    }
}

/** Sea glass 阅读卡材质（哑光、低染色、静止亮边，不走折射）。 */
fun tideCardStyle(
    cornerRadius: Dp = 26.dp,
    tintDensity: Float = 0.18f,
    shadowRadius: Dp = 16.dp,
    shadowAlpha: Float = 0.10f,
    coarseness: Float = 0.20f,
): GlassStyle = GlassStyle(
    cornerRadius = cornerRadius,
    frostRadius = 22.dp,
    refractionHeight = 0.dp,
    refractionAmount = 0.dp,
    chromaticAberration = false,
    tintDensity = tintDensity,
    coarseness = coarseness,
    rimGlow = 0.55f,
    saturation = 1.04f,
    brightness = 0f,
    shadowRadius = shadowRadius,
    shadowAlpha = shadowAlpha,
    tumble = 0f,
    thickness = 5.dp,
    bulge = 0.55f,
    transmission = 0.42f,
    lightDegrees = 315f,
    seed = 42,
)

/** 选中/强调态（jelly / deep）材质：高染色，用品牌深色承载白色内容。 */
fun tideDeepStyle(
    cornerRadius: Dp = 30.dp,
    shadowRadius: Dp = 12.dp,
    shadowAlpha: Float = 0.18f,
): GlassStyle = tideCardStyle(
    cornerRadius = cornerRadius,
    tintDensity = 0.90f,
    shadowRadius = shadowRadius,
    shadowAlpha = shadowAlpha,
    coarseness = 0.16f,
).copy(thickness = 8.dp, rimGlow = 0.42f, transmission = 0.32f)
