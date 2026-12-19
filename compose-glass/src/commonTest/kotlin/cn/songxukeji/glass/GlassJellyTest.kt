package cn.songxukeji.glass

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GlassJellyTest {

    @Test
    fun tierPosesMatchTideglassTouchSpec() {
        // S: dent 1.035 / 0.93 / sink 1px; peel 0.985 / 1.05 / lift -1.5px; settle 1.008 / 0.992
        assertEquals(1.035f, GlassJellyTier.S.dentScaleX, 1e-6f)
        assertEquals(0.93f, GlassJellyTier.S.dentScaleY, 1e-6f)
        assertEquals(1f, GlassJellyTier.S.dentSinkDp, 1e-6f)
        assertEquals(0.985f, GlassJellyTier.S.peelScaleX, 1e-6f)
        assertEquals(1.05f, GlassJellyTier.S.peelScaleY, 1e-6f)
        assertEquals(-1.5f, GlassJellyTier.S.peelLiftDp, 1e-6f)
        assertEquals(1.008f, GlassJellyTier.S.settleScaleX, 1e-6f)
        assertEquals(0.992f, GlassJellyTier.S.settleScaleY, 1e-6f)

        // M: dent 1.02 / 0.955 / sink 0.5px; peel 0.992 / 1.03 / lift -1px; settle 1.004 / 0.996
        assertEquals(1.02f, GlassJellyTier.M.dentScaleX, 1e-6f)
        assertEquals(0.955f, GlassJellyTier.M.dentScaleY, 1e-6f)
        assertEquals(0.5f, GlassJellyTier.M.dentSinkDp, 1e-6f)
        assertEquals(0.992f, GlassJellyTier.M.peelScaleX, 1e-6f)
        assertEquals(1.03f, GlassJellyTier.M.peelScaleY, 1e-6f)
        assertEquals(-1f, GlassJellyTier.M.peelLiftDp, 1e-6f)
        assertEquals(1.004f, GlassJellyTier.M.settleScaleX, 1e-6f)
        assertEquals(0.996f, GlassJellyTier.M.settleScaleY, 1e-6f)

        // L: 0.985 even; peel 1.004 even; no settle
        assertEquals(0.985f, GlassJellyTier.L.dentScaleX, 1e-6f)
        assertEquals(0.985f, GlassJellyTier.L.dentScaleY, 1e-6f)
        assertEquals(1.004f, GlassJellyTier.L.peelScaleX, 1e-6f)
        assertEquals(1.004f, GlassJellyTier.L.peelScaleY, 1e-6f)

        // Firm / Lift
        assertEquals(0.97f, GlassJellyTier.Firm.dentScaleX, 1e-6f)
        assertEquals(0.97f, GlassJellyTier.Firm.dentScaleY, 1e-6f)
        assertEquals(1.15f, GlassJellyTier.Lift.dentScaleX, 1e-6f)
        assertEquals(1.15f, GlassJellyTier.Lift.dentScaleY, 1e-6f)
        assertEquals(-4f, GlassJellyTier.Lift.dentSinkDp, 1e-6f)
    }

    @Test
    fun tierSelectionFollowsWidthThresholds() {
        assertEquals(GlassJellyTier.S, GlassJellyTier.forWidth(40f))
        assertEquals(GlassJellyTier.S, GlassJellyTier.forWidth(56f))
        assertEquals(GlassJellyTier.M, GlassJellyTier.forWidth(57f))
        assertEquals(GlassJellyTier.M, GlassJellyTier.forWidth(160f))
        assertEquals(GlassJellyTier.L, GlassJellyTier.forWidth(161f))
    }

    @Test
    fun springTokensMatchTideglassMotionSpec() {
        // Glide: response 0.40s, damping 0.75 → stiffness 247
        assertEquals(0.75f, GlassJelly.Glide.dampingRatio, 1e-6f)
        assertEquals(247f, GlassJelly.Glide.stiffness, 1e-6f)
        // Firm: response 0.30s, damping 1.0 → stiffness 439
        assertEquals(1f, GlassJelly.Firm.dampingRatio, 1e-6f)
        assertEquals(439f, GlassJelly.Firm.stiffness, 1e-6f)
        // Peel fallback: response 0.34s, damping 0.45 → stiffness 342
        assertEquals(0.45f, GlassJelly.Peel.dampingRatio, 1e-6f)
        assertEquals(342f, GlassJelly.Peel.stiffness, 1e-6f)
    }

    @Test
    fun peelTimelineMatchesCssKeyframes() {
        assertEquals(120, GlassJelly.DentDurationMillis)
        assertEquals(440, GlassJelly.PeelDurationMillis)
        // CSS: 38% and 70% of 440ms
        assertEquals(167, GlassJelly.PeelPoseAtMillis)
        assertEquals(308, GlassJelly.SettlePoseAtMillis)
        assertEquals(440, GlassJelly.RestAtMillis)
        assertEquals(90, GlassJelly.MinDentMillis)

        // 分段时长 167 / 141 / 132
        val lift = GlassJelly.SettlePoseAtMillis - GlassJelly.PeelPoseAtMillis
        val settle = GlassJelly.RestAtMillis - GlassJelly.SettlePoseAtMillis
        assertEquals(141, lift)
        assertEquals(132, settle)
        assertEquals(GlassJelly.PeelDurationMillis, GlassJelly.PeelPoseAtMillis + lift + settle)
    }

    @Test
    fun springyTiersAreOnlySML() {
        assertTrue(GlassJellyTier.S.springy)
        assertTrue(GlassJellyTier.M.springy)
        assertTrue(GlassJellyTier.L.springy)
        assertFalse(GlassJellyTier.Firm.springy)
        assertFalse(GlassJellyTier.Lift.springy)
    }
}
