package com.taskchain.features.authoring.ui

import androidx.compose.runtime.saveable.SaverScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests duration conversion, boundary logic, and state manipulation in [DurationValue]. */
class DurationPickerTest {

    @Test
    fun taskTimerFromPicker_zeroMinutesAndSecondsReturnsNull() {
        assertNull(taskTimerFromPicker(0, 0))
    }

    @Test
    fun taskTimerFromPicker_positiveValuesReturnTotalSeconds() {
        assertEquals(300L, taskTimerFromPicker(5, 0))
        assertEquals(90L, taskTimerFromPicker(1, 30))
        assertEquals(45L, taskTimerFromPicker(0, 45))
        assertEquals(3665L, taskTimerFromPicker(61, 5))
    }

    @Test
    fun taskTimerFromPicker_maxMinutesConvertsCorrectly() {
        val maxMinutes = TASK_TIMER_MAX_MINUTES
        val expected = maxMinutes * 60L + 59L
        assertEquals(expected, taskTimerFromPicker(maxMinutes, 59))
    }

    @Test
    fun routineDurationParts_formatsVariousDurations() {
        assertEquals(0L to 0L, routineDurationParts(0L))
        assertEquals(0L to 30L, routineDurationParts(30L))
        assertEquals(5L to 0L, routineDurationParts(300L))
        assertEquals(12L to 45L, routineDurationParts(765L))
        assertEquals(0L to 0L, routineDurationParts(-10L))
    }

    @Test
    fun durationValue_fromSeconds_initializesTimedAndUntimed() {
        val timed = DurationValue.fromSeconds(330L)
        assertTrue(timed.isTimed)
        assertEquals(5, timed.minutes)
        assertEquals(30, timed.seconds)
        assertEquals(330L, timed.totalSeconds)

        val untimed = DurationValue.fromSeconds(null)
        assertFalse(untimed.isTimed)
        assertEquals(5, untimed.minutes)
        assertEquals(0, untimed.seconds)
        assertNull(untimed.totalSeconds)
    }

    @Test
    fun durationValue_withDeltaMinutes_incrementsAndClamps() {
        val initial = DurationValue(minutes = 10, seconds = 0, isTimed = true)
        val incremented = initial.withDeltaMinutes(5)
        assertEquals(15, incremented.minutes)

        val decremented = initial.withDeltaMinutes(-20)
        assertEquals(0, decremented.minutes)

        val clampedMax = initial.withDeltaMinutes(TASK_TIMER_MAX_MINUTES * 2)
        assertEquals(TASK_TIMER_MAX_MINUTES, clampedMax.minutes)
    }

    @Test
    fun durationValue_withDeltaSeconds_rollsOverAndBorrowsFromMinutes() {
        val initial = DurationValue(minutes = 2, seconds = 45, isTimed = true)

        // Increment seconds causing minute roll-over
        val rolledOver = initial.withDeltaSeconds(30)
        assertEquals(3, rolledOver.minutes)
        assertEquals(15, rolledOver.seconds)

        // Decrement seconds causing borrow from minutes
        val borrowed = initial.withDeltaSeconds(-50)
        assertEquals(1, borrowed.minutes)
        assertEquals(55, borrowed.seconds)

        // Decrement below 0:00 clamps at 0:00
        val clampedZero = DurationValue(minutes = 0, seconds = 10, isTimed = true).withDeltaSeconds(-30)
        assertEquals(0, clampedZero.minutes)
        assertEquals(0, clampedZero.seconds)
    }

    @Test
    fun durationValue_withPresetMinutes_resetsSecondsAndArmsTimer() {
        val initial = DurationValue(minutes = 1, seconds = 45, isTimed = false)
        val preset = initial.withPresetMinutes(15)
        assertTrue(preset.isTimed)
        assertEquals(15, preset.minutes)
        assertEquals(0, preset.seconds)
        assertEquals(900L, preset.totalSeconds)
    }

    @Test
    fun durationValue_toggleTimed_flipsFlag() {
        val timed = DurationValue(minutes = 5, seconds = 0, isTimed = true)
        val untimed = timed.toggleTimed()
        assertFalse(untimed.isTimed)
        assertNull(untimed.totalSeconds)

        val reTimed = untimed.toggleTimed()
        assertTrue(reTimed.isTimed)
        assertEquals(300L, reTimed.totalSeconds)
    }

    @Test
    fun durationValue_saver_restoresStateCorrectly() {
        val original = DurationValue(minutes = 12, seconds = 45, isTimed = false)
        val scope = SaverScope { true }
        val saved = with(DurationValue.Saver) { scope.save(original) }
        val restored = DurationValue.Saver.restore(saved!!)

        assertEquals(original, restored)
    }
}
