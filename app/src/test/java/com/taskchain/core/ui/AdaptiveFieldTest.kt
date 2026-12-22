package com.taskchain.core.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Verifies breakpoint rules for stacking adaptive form and settings rows. */
class AdaptiveFieldTest {
    @Test
    fun defaultRowStaysHorizontalWhenWideAndNormalFont() {
        assertFalse(shouldStackAdaptiveRow(maxWidth = 360.dp, fontScale = 1.0f))
        assertFalse(shouldStackAdaptiveRow(maxWidth = 412.dp, fontScale = 1.15f))
    }

    @Test
    fun defaultRowStacksWhenNarrowOrLargeFont() {
        assertTrue(shouldStackAdaptiveRow(maxWidth = 359.dp, fontScale = 1.0f))
        assertTrue(shouldStackAdaptiveRow(maxWidth = 412.dp, fontScale = 1.2f))
        assertTrue(shouldStackAdaptiveRow(maxWidth = 320.dp, fontScale = 1.5f))
    }

    @Test
    fun customSwitchThresholdsAllowTighterWidthsBeforeStacking() {
        assertFalse(
            shouldStackAdaptiveRow(
                maxWidth = 320.dp,
                fontScale = 1.3f,
                minWideWidth = ADAPTIVE_SWITCH_MIN_WIDTH,
                maxRowFontScale = ADAPTIVE_SWITCH_MAX_FONT_SCALE,
            ),
        )
        assertTrue(
            shouldStackAdaptiveRow(
                maxWidth = 299.dp,
                fontScale = 1.0f,
                minWideWidth = ADAPTIVE_SWITCH_MIN_WIDTH,
                maxRowFontScale = ADAPTIVE_SWITCH_MAX_FONT_SCALE,
            ),
        )
        assertTrue(
            shouldStackAdaptiveRow(
                maxWidth = 412.dp,
                fontScale = 1.4f,
                minWideWidth = ADAPTIVE_SWITCH_MIN_WIDTH,
                maxRowFontScale = ADAPTIVE_SWITCH_MAX_FONT_SCALE,
            ),
        )
    }
}
