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
        val styles = listOf(
            "Thin" to GlassStyle.Thin,
            "Regular" to GlassStyle.Regular,
            "Thick" to GlassStyle.Thick,
            "Clear" to GlassStyle.Clear,
            "Reference" to GlassStyle.Reference,
            "Tumbled" to GlassStyle.Tumbled,
            "Quiet" to GlassStyle.Quiet,
        )
        for ((name, style) in styles) {
            assertTrue(style.tintDensity in 0f..1f, "$name tintDensity ${style.tintDensity}")
            assertTrue(style.coarseness in 0f..1f, "$name coarseness ${style.coarseness}")
            assertTrue(style.rimGlow in 0f..1f, "$name rimGlow ${style.rimGlow}")
            assertTrue(style.shadowAlpha in 0f..1f, "$name shadowAlpha ${style.shadowAlpha}")
            assertTrue(style.frostRadius.value >= 0f, "$name frostRadius")
            assertTrue(style.refractionHeight.value >= 0f, "$name refractionHeight")
            assertTrue(style.refractionAmount.value >= 0f, "$name refractionAmount")
            assertTrue(style.tumble in 0f..0.065f, "$name tumble ${style.tumble}")
            assertTrue(style.thickness.value in 0f..14f, "$name thickness ${style.thickness}")
            assertTrue(style.bulge in 0f..1f, "$name bulge ${style.bulge}")
            assertTrue(style.transmission in 0f..1f, "$name transmission ${style.transmission}")
            assertTrue(style.lightDegrees.isFinite(), "$name lightDegrees")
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

    @Test
    fun referencePresetsMatchSampledRanges() {
        listOf(GlassStyle.Reference, GlassStyle.Tumbled, GlassStyle.Quiet).forEach { style ->
            assertTrue(style.tumble > 0f, "reference presets use tumbled contour")
            assertEquals(0f, style.refractionHeight.value, "tumbled contour skips lens")
            assertEquals(0f, style.refractionAmount.value, "tumbled contour skips lens")
            assertEquals(42, style.seed)
        }
        assertEquals(0.025f, GlassStyle.Reference.tumble)
        assertEquals(0.055f, GlassStyle.Tumbled.tumble)
        assertEquals(0.012f, GlassStyle.Quiet.tumble)
        assertEquals(9f, GlassStyle.Tumbled.thickness.value)
        assertTrue(GlassStyle.Tumbled.coarseness > GlassStyle.Reference.coarseness)
        assertTrue(GlassStyle.Quiet.coarseness < GlassStyle.Reference.coarseness)
        assertTrue(GlassStyle.Reference.thickness == GlassStyle.Regular.thickness)
        assertEquals(0f, GlassStyle.Regular.tumble)
    }
}
