package cn.songxukeji.glass

import androidx.compose.ui.graphics.Color
import cn.songxukeji.glass.internal.OklabMath
import kotlin.math.abs
import kotlin.math.exp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OklabTest {

    @Test
    fun roundTripIsAccurateForRepresentativeColors() {
        val colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFF000000),
            Color(0xFF6EE7C8),
            Color(0xFF6898FF),
            Color(0xFFFFB86B),
            Color(0xFFC59BFF),
            Color(0xFFFF96B8),
            Color(0xFF22344A),
        )
        for (color in colors) {
            val back = OklabMath.oklabToColor(OklabMath.rgbToOklab(color), color.alpha)
            assertClose(color.red, back.red, 0.004f, "red of $color")
            assertClose(color.green, back.green, 0.004f, "green of $color")
            assertClose(color.blue, back.blue, 0.004f, "blue of $color")
        }
    }

    @Test
    fun mixInOklabRespectsEndpoints() {
        val red = Color.Red
        val blue = Color.Blue
        val start = OklabMath.mixInOklab(red, blue, 0f)
        val end = OklabMath.mixInOklab(red, blue, 1f)
        assertClose(red.red, start.red, 0.004f)
        assertClose(red.green, start.green, 0.004f)
        assertClose(red.blue, start.blue, 0.004f)
        assertClose(blue.red, end.red, 0.004f)
        assertClose(blue.green, end.green, 0.004f)
        assertClose(blue.blue, end.blue, 0.004f)
    }

    @Test
    fun transmittanceAtZeroDensityIsOneAndMonotonic() {
        assertEquals(1f, OklabMath.transmittance(0f, 1f))
        val light = OklabMath.transmittance(0.2f, 1f)
        val dense = OklabMath.transmittance(0.5f, 1f)
        assertTrue(dense < light, "higher density must transmit less: $dense vs $light")
        assertTrue(OklabMath.transmittance(0.5f, 2f) < OklabMath.transmittance(0.5f, 1f))
    }

    @Test
    fun transmittanceMatchesBeerLambert() {
        val expected = exp(-2.0).toFloat()
        assertClose(expected, OklabMath.transmittance(1f, 2f), 1e-4f)
    }

    private fun assertClose(expected: Float, actual: Float, tolerance: Float, message: String = "") {
        assertTrue(abs(expected - actual) <= tolerance, "$message expected=$expected actual=$actual tolerance=$tolerance")
    }
}
