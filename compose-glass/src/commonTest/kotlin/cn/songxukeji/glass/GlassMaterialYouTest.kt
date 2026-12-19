package cn.songxukeji.glass

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class GlassMaterialYouTest {

    private val scheme = lightColorScheme(
        primary = Color(0xFF006B5A),
        primaryContainer = Color(0xFF9EF2DC),
        onPrimaryContainer = Color(0xFF00201A),
        secondary = Color(0xFF4A635D),
        secondaryContainer = Color(0xFFCCE8E0),
        onSecondaryContainer = Color(0xFF06201B),
        tertiary = Color(0xFF426277),
        tertiaryContainer = Color(0xFFC6E7FF),
        onTertiaryContainer = Color(0xFF001E2D),
    )

    @Test
    fun primaryRoleMapsSchemeColors() {
        val palette = GlassPalette.fromColorScheme(scheme, GlassColorRole.Primary)
        assertEquals(scheme.primaryContainer, palette.tint)
        assertEquals(scheme.primary, palette.tintDeep)
        assertEquals(scheme.onPrimaryContainer, palette.ink)
    }

    @Test
    fun secondaryAndTertiaryRolesMapTheirOwnContainers() {
        val secondary = GlassPalette.fromColorScheme(scheme, GlassColorRole.Secondary)
        assertEquals(scheme.secondaryContainer, secondary.tint)
        assertEquals(scheme.secondary, secondary.tintDeep)
        assertEquals(scheme.onSecondaryContainer, secondary.ink)

        val tertiary = GlassPalette.fromColorScheme(scheme, GlassColorRole.Tertiary)
        assertEquals(scheme.tertiaryContainer, tertiary.tint)
        assertEquals(scheme.tertiary, tertiary.tintDeep)
        assertEquals(scheme.onTertiaryContainer, tertiary.ink)
    }

    @Test
    fun surfacesRoleUsesSurfaceContainerHighAndOnSurface() {
        val palette = GlassPalette.fromColorScheme(scheme, GlassColorRole.SurfaceContainer)
        assertEquals(scheme.surfaceContainerHigh, palette.tint)
        assertEquals(scheme.onSurface, palette.ink)
    }
}
