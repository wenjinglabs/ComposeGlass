package cn.songxukeji.glass

import kotlin.test.Test
import kotlin.test.assertEquals

class GlassMotionTest {

    @Test
    fun expressiveSpringsMatchM3eTokens() {
        assertEquals(0.6f, GlassMotion.ExpressiveFastSpatial.dampingRatio, 1e-6f)
        assertEquals(800f, GlassMotion.ExpressiveFastSpatial.stiffness, 1e-6f)
        assertEquals(0.8f, GlassMotion.ExpressiveDefaultSpatial.dampingRatio, 1e-6f)
        assertEquals(380f, GlassMotion.ExpressiveDefaultSpatial.stiffness, 1e-6f)
        assertEquals(0.8f, GlassMotion.ExpressiveSlowSpatial.dampingRatio, 1e-6f)
        assertEquals(200f, GlassMotion.ExpressiveSlowSpatial.stiffness, 1e-6f)
    }

    @Test
    fun standardAndEffectsSpringsMatchM3eTokens() {
        assertEquals(0.9f, GlassMotion.StandardFastSpatial.dampingRatio, 1e-6f)
        assertEquals(1400f, GlassMotion.StandardFastSpatial.stiffness, 1e-6f)
        assertEquals(0.9f, GlassMotion.StandardDefaultSpatial.dampingRatio, 1e-6f)
        assertEquals(700f, GlassMotion.StandardDefaultSpatial.stiffness, 1e-6f)
        assertEquals(0.9f, GlassMotion.StandardSlowSpatial.dampingRatio, 1e-6f)
        assertEquals(300f, GlassMotion.StandardSlowSpatial.stiffness, 1e-6f)
        assertEquals(1f, GlassMotion.ExpressiveFastEffects.dampingRatio, 1e-6f)
        assertEquals(3800f, GlassMotion.ExpressiveFastEffects.stiffness, 1e-6f)
        assertEquals(1f, GlassMotion.ExpressiveDefaultEffects.dampingRatio, 1e-6f)
        assertEquals(1600f, GlassMotion.ExpressiveDefaultEffects.stiffness, 1e-6f)
        assertEquals(1f, GlassMotion.ExpressiveSlowEffects.dampingRatio, 1e-6f)
        assertEquals(800f, GlassMotion.ExpressiveSlowEffects.stiffness, 1e-6f)
    }
}
