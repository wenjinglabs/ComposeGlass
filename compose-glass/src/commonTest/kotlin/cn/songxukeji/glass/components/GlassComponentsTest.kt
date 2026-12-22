package cn.songxukeji.glass.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import cn.songxukeji.glass.GlassPalette
import cn.songxukeji.glass.GlassStyle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GlassComponentsTest {

    @Test
    fun daysInMonthHandlesLeapYears() {
        assertEquals(31, glassDaysInMonth(2026, 12))
        assertEquals(30, glassDaysInMonth(2026, 11))
        assertEquals(28, glassDaysInMonth(2026, 2))
        assertEquals(29, glassDaysInMonth(2024, 2))
        assertEquals(29, glassDaysInMonth(2000, 2))
        assertEquals(28, glassDaysInMonth(1900, 2))
    }

    @Test
    fun weekdayMondayBasedMatchesKnownDates() {
        // 2026-12-01 周二、2026-12-19 周六、2026-01-01 周四
        assertEquals(1, glassFirstWeekdayMonday(2026, 12))
        assertEquals(5, (glassFirstWeekdayMonday(2026, 12) + 18) % 7)
        assertEquals(3, glassFirstWeekdayMonday(2026, 1))
        // 2024-02-01 周四、2000-01-01 周六（闰年 2 月与世纪闰年）
        assertEquals(3, glassFirstWeekdayMonday(2024, 2))
        assertEquals(5, glassFirstWeekdayMonday(2000, 1))
    }

    @Test
    fun componentSizesFollowThreeTierScale() {
        assertEquals(34.dp, GlassComponentSize.Small.buttonHeight())
        assertEquals(42.dp, GlassComponentSize.Medium.buttonHeight())
        assertEquals(50.dp, GlassComponentSize.Large.buttonHeight())

        assertEquals(34.dp, GlassComponentSize.Small.iconButtonSize())
        assertEquals(42.dp, GlassComponentSize.Medium.iconButtonSize())
        assertEquals(50.dp, GlassComponentSize.Large.iconButtonSize())

        assertEquals(40.dp, GlassComponentSize.Small.fabSize())
        assertEquals(56.dp, GlassComponentSize.Medium.fabSize())
        assertEquals(82.dp, GlassComponentSize.Large.fabSize())

        assertEquals(44.dp, GlassComponentSize.Small.extendedFabHeight())
        assertEquals(56.dp, GlassComponentSize.Medium.extendedFabHeight())
        assertEquals(68.dp, GlassComponentSize.Large.extendedFabHeight())

        assertEquals(13, GlassComponentSize.Small.buttonFont())
        assertEquals(14, GlassComponentSize.Medium.buttonFont())
        assertEquals(15, GlassComponentSize.Large.buttonFont())
    }

    @Test
    fun deepPaletteUsesDeepTintAndContrastingInk() {
        listOf(GlassPalette.SeafoamMint, GlassPalette.ObsidianTide).forEach { palette ->
            val deep = palette.deepPalette()
            assertEquals(palette.tintDeep, deep.tint)
            assertEquals(palette.tintDeep, deep.tintDeep)
            assertEquals(palette.rim, deep.rim)
            assertEquals(palette.onDeepInk(), deep.ink)
        }
        // 深色底取白字，浅黄底取深字
        val dark = GlassPalette.SeafoamMint.copy(tintDeep = Color(0xFF102030))
        val light = GlassPalette.SeafoamMint.copy(tintDeep = Color(0xFFFFE8A0))
        assertTrue(dark.onDeepInk().luminance() > 0.8f)
        assertTrue(light.onDeepInk().luminance() < 0.1f)
    }

    @Test
    fun defaultDatePickerLabelsAreEnglishAndZeroPadded() {
        assertEquals(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), glassDefaultWeekdays)
        assertEquals("2026-12", glassDefaultMonthTitle(2026, 12))
        assertEquals("2026-01", glassDefaultMonthTitle(2026, 1))
        assertEquals("Selected: 2026-12-19", glassDefaultSelectedLabel(2026, 12, 19))
        assertEquals("Selected: 2024-02-29", glassDefaultSelectedLabel(2024, 2, 29))
    }

    @Test
    fun compactControlStylesAvoidHeavyBackdropEffects() {
        val base = GlassStyle.Regular.copy(
            frostRadius = 10.dp,
            refractionHeight = 8.dp,
            refractionAmount = 12.dp,
            chromaticAberration = true,
            shadowRadius = 20.dp,
            shadowAlpha = 0.4f,
        )
        listOf(base.deepButton(), base.tonalButton(), base.subtleSurface()).forEach { compact ->
            assertEquals(0.dp, compact.frostRadius)
            assertEquals(0.dp, compact.refractionHeight)
            assertEquals(0.dp, compact.refractionAmount)
            assertTrue(!compact.chromaticAberration)
            assertEquals(0f, compact.shadowAlpha)
            assertEquals(1f, compact.saturation)
            assertEquals(0f, compact.brightness)
        }
        val card = base.cardSurface()
        assertEquals(12.dp, card.frostRadius)
        assertEquals(0.dp, card.refractionHeight)
        assertEquals(0.dp, card.refractionAmount)
        assertTrue(!card.chromaticAberration)
    }
}
