package cn.songxukeji.glass

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class GlassCatalogTest {

    private val palettes = listOf(
        "SeafoamMint" to GlassPalette.SeafoamMint,
        "CobaltTide" to GlassPalette.CobaltTide,
        "BeachAmber" to GlassPalette.BeachAmber,
        "SeaLavender" to GlassPalette.SeaLavender,
        "RoseQuartz" to GlassPalette.RoseQuartz,
        "KelpForest" to GlassPalette.KelpForest,
        "MilkGlass" to GlassPalette.MilkGlass,
        "ObsidianTide" to GlassPalette.ObsidianTide,
    )

    @Test
    fun palettesAreCompleteAndDistinct() {
        assertEquals(8, palettes.size)
        for ((name, palette) in palettes) {
            assertNotEquals(palette.tint, palette.tintDeep, "$name tint/tintDeep")
            assertTrue(palette.rim.red > 0f && palette.rim.alpha > 0f, "$name rim")
            assertTrue(palette.ink.alpha == 1f, "$name ink alpha")
        }
        assertEquals(8, palettes.map { it.second }.toSet().size)
    }

    @Test
    fun regularStyleMatchesDefaults() {
        assertEquals(GlassStyle(), GlassStyle.Regular)
        assertEquals(GlassStyle.Regular, GlassStyle())
    }

    @Test
    fun stylePresetsAreInRange() {
        val styles = listOf(GlassStyle.Thin, GlassStyle.Regular, GlassStyle.Thick, GlassStyle.Clear)
        for (style in styles) {
            assertTrue(style.tintDensity in 0f..1f, "tintDensity ${style.tintDensity}")
            assertTrue(style.coarseness in 0f..1f, "coarseness ${style.coarseness}")
            assertTrue(style.rimGlow in 0f..1f, "rimGlow ${style.rimGlow}")
            assertTrue(style.shadowAlpha in 0f..1f, "shadowAlpha ${style.shadowAlpha}")
            assertTrue(style.frostRadius.value >= 0f)
            assertTrue(style.refractionHeight.value >= 0f)
            assertTrue(style.refractionAmount.value >= 0f)
        }
    }

    @Test
    fun presetOrderingIsIntuitive() {
        assertTrue(GlassStyle.Thin.tintDensity < GlassStyle.Regular.tintDensity)
        assertTrue(GlassStyle.Regular.tintDensity < GlassStyle.Thick.tintDensity)
        assertTrue(GlassStyle.Clear.tintDensity < GlassStyle.Thin.tintDensity)
        assertTrue(GlassStyle.Clear.chromaticAberration)
        assertTrue(GlassStyle.Thin.frostRadius > GlassStyle.Thick.frostRadius)
    }
}
