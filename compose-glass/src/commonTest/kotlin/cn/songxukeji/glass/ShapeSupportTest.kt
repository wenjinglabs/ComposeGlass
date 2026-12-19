package cn.songxukeji.glass

import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import cn.songxukeji.glass.internal.cornerRadiiFor
import cn.songxukeji.glass.internal.supportsBackdropLens
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ShapeSupportTest {

    @Test
    fun roundedShapesSupportBackdropLens() {
        assertTrue(RoundedCornerShape(12.dp).supportsBackdropLens())
        assertTrue(AbsoluteRoundedCornerShape(12.dp).supportsBackdropLens())
        assertTrue(CircleShape.supportsBackdropLens())
    }

    @Test
    fun cutCornerShapeSkipsBackdropLens() {
        assertFalse(CutCornerShape(12.dp).supportsBackdropLens())
    }

    @Test
    fun cornerRadiiAreOrderedTopLeftTopRightBottomRightBottomLeft() {
        val shape = RoundedCornerShape(topStart = 8.dp, bottomEnd = 16.dp)
        val radii = cornerRadiiFor(shape, Size(200f, 100f), LayoutDirection.Ltr, Density(1f))
        assertContentEquals(floatArrayOf(8f, 0f, 16f, 0f), radii)
    }

    @Test
    fun cornerRadiiAreClampedToHalfMinDimension() {
        val radii = cornerRadiiFor(CircleShape, Size(100f, 40f), LayoutDirection.Ltr, Density(1f))
        for (radius in radii) {
            assertTrue(radius <= 20f + 1e-3f, "radius $radius should be clamped to 20")
        }
    }
}
