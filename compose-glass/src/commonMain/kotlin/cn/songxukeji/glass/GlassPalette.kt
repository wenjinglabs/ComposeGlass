package cn.songxukeji.glass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * 一套海盐玻璃调色板。
 *
 * @property tint 主体粉彩色（薄处透出的颜色）
 * @property tintDeep 厚部/边缘的深色（体积吸收后的颜色）
 * @property rim 粉笔感边缘亮光颜色
 * @property ink 推荐的内容文字颜色
 */
@Immutable
data class GlassPalette(
    val tint: Color,
    val tintDeep: Color,
    val rim: Color,
    val ink: Color,
) {
    companion object {
        val SeafoamMint = GlassPalette(
            tint = Color(0xFF6EE7C8),
            tintDeep = Color(0xFF1FA98A),
            rim = Color(0xFFEFFFF9),
            ink = Color(0xFF06382D),
        )

        val CobaltTide = GlassPalette(
            tint = Color(0xFF6898FF),
            tintDeep = Color(0xFF2B4FC7),
            rim = Color(0xFFEBF1FF),
            ink = Color(0xFF0B1E55),
        )

        val BeachAmber = GlassPalette(
            tint = Color(0xFFFFB86B),
            tintDeep = Color(0xFFC97A22),
            rim = Color(0xFFFFF3E2),
            ink = Color(0xFF4A2800),
        )

        val SeaLavender = GlassPalette(
            tint = Color(0xFFC59BFF),
            tintDeep = Color(0xFF7E4CC9),
            rim = Color(0xFFF6EEFF),
            ink = Color(0xFF2E1259),
        )

        val RoseQuartz = GlassPalette(
            tint = Color(0xFFFF96B8),
            tintDeep = Color(0xFFC94B78),
            rim = Color(0xFFFFF0F5),
            ink = Color(0xFF55132E),
        )

        val KelpForest = GlassPalette(
            tint = Color(0xFF58C991),
            tintDeep = Color(0xFF1F8A58),
            rim = Color(0xFFECFFF5),
            ink = Color(0xFF0A3A22),
        )

        val MilkGlass = GlassPalette(
            tint = Color(0xFFECF4F8),
            tintDeep = Color(0xFFB8CBD8),
            rim = Color(0xFFFFFFFF),
            ink = Color(0xFF24323C),
        )

        val ObsidianTide = GlassPalette(
            tint = Color(0xFF22344A),
            tintDeep = Color(0xFF0E1826),
            rim = Color(0xFFA9C8EE),
            ink = Color(0xFFEAF3FF),
        )
    }
}
