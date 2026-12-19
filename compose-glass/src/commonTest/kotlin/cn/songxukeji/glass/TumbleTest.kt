package cn.songxukeji.glass

import cn.songxukeji.glass.internal.buildTumblePoints
import cn.songxukeji.glass.internal.tumbleSegments
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class TumbleTest {

    @Test
    fun sameSeedProducesSameContour() {
        val a = buildTumblePoints(240.0, 120.0, 24.0, 0.03, 7)
        val b = buildTumblePoints(240.0, 120.0, 24.0, 0.03, 7)
        assertEquals(a, b)
    }

    @Test
    fun differentSeedChangesContour() {
        val a = buildTumblePoints(240.0, 120.0, 24.0, 0.03, 7)
        val b = buildTumblePoints(240.0, 120.0, 24.0, 0.03, 8)
        assertNotEquals(a, b)
    }

    @Test
    fun contourFitsLogicalBounds() {
        val points = buildTumblePoints(240.0, 120.0, 24.0, 0.065, 42)
        assertTrue(points.size >= 64)
        for (point in points) {
            assertTrue(point.x in -0.001..240.001, "x out of bounds: ${point.x}")
            assertTrue(point.y in -0.001..120.001, "y out of bounds: ${point.y}")
        }
    }

    @Test
    fun zeroTumbleKeepsRoundedCornerAwayFromSharpCorner() {
        val points = buildTumblePoints(200.0, 100.0, 20.0, 0.0, 1)
        assertTrue(points.none { it.x < 1.0 && it.y < 1.0 })
        assertTrue(points.any { it.x < 1.0 }, "left edge should be reached")
        assertTrue(points.any { it.y < 1.0 }, "top edge should be reached")
    }

    @Test
    fun segmentsFormClosedSpline() {
        val points = buildTumblePoints(100.0, 100.0, 20.0, 0.02, 3)
        val segments = tumbleSegments(points)
        assertEquals(points.size, segments.size)
        assertEquals(segments.first().start, segments.last().end)
    }
}
