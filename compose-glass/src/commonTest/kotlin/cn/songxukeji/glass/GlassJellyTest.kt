package cn.songxukeji.glass

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GlassJellyTest {

    @Test
    fun dentValuesFollowTideglassTouchSpec() {
        assertTrue(GlassJelly.PressedScaleX > 1f, "jelly widens on press")
        assertTrue(GlassJelly.PressedScaleY < 1f, "jelly squashes on press")
        assertEquals(1.035f, GlassJelly.PressedScaleX, 1e-6f)
        assertEquals(0.93f, GlassJelly.PressedScaleY, 1e-6f)
        assertEquals(120, GlassJelly.DentDurationMillis)
        assertEquals(0.45f, GlassJelly.PeelDampingRatio, 1e-6f)
        assertEquals(340f, GlassJelly.PeelStiffness, 1e-6f)
    }
}
