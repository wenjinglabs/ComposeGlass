package cn.songxukeji.glass

import cn.songxukeji.glass.internal.fallbackTint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FallbackSurfaceTest {

    @Test
    fun tintIsDerivedFromDensity() {
        val low = fallbackTint(GlassStyle(tintDensity = 0f))
        assertEquals(0.22f, low.alpha, 0.0001f)
        assertEquals(0.25f, low.deepMix, 0.0001f)

        val high = fallbackTint(GlassStyle(tintDensity = 1f))
        assertEquals(0.74f, high.alpha, 0.0001f)
        assertEquals(0.85f, high.deepMix, 0.0001f)
    }

    @Test
    fun outOfRangeDensityIsClamped() {
        val below = fallbackTint(GlassStyle(tintDensity = -1f))
        assertEquals(fallbackTint(GlassStyle(tintDensity = 0f)), below)

        val above = fallbackTint(GlassStyle(tintDensity = 2f))
        assertEquals(fallbackTint(GlassStyle(tintDensity = 1f)), above)
    }

    @Test
    fun alphaAndDeepMixIncreaseWithDensity() {
        val mid = fallbackTint(GlassStyle(tintDensity = 0.45f))
        assertTrue(mid.alpha > 0.22f && mid.alpha < 0.74f)
        assertTrue(mid.deepMix > 0.25f && mid.deepMix < 0.85f)
    }
}
