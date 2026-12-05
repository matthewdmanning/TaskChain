package com.taskchain.features.authoring.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests 12/24-hour conversions and boundary conditions for [ScheduleTimeConverter]. */
class ScheduleTimePickerTest {

    @Test
    fun to12Hour_midnightConvertsTo12Am() {
        val (hour12, isPm) = ScheduleTimeConverter.to12Hour(0)
        assertEquals(12, hour12)
        assertFalse(isPm)
    }

    @Test
    fun to12Hour_morningHoursAreAm() {
        val (hour12, isPm) = ScheduleTimeConverter.to12Hour(9)
        assertEquals(9, hour12)
        assertFalse(isPm)
    }

    @Test
    fun to12Hour_noonConvertsTo12Pm() {
        val (hour12, isPm) = ScheduleTimeConverter.to12Hour(12)
        assertEquals(12, hour12)
        assertTrue(isPm)
    }

    @Test
    fun to12Hour_afternoonHoursArePm() {
        val (hour12, isPm) = ScheduleTimeConverter.to12Hour(15)
        assertEquals(3, hour12)
        assertTrue(isPm)
    }

    @Test
    fun to12Hour_lateNightHoursArePm() {
        val (hour12, isPm) = ScheduleTimeConverter.to12Hour(23)
        assertEquals(11, hour12)
        assertTrue(isPm)
    }

    @Test
    fun to24Hour_12AmConvertsTo0() {
        assertEquals(0, ScheduleTimeConverter.to24Hour(12, isPm = false))
    }

    @Test
    fun to24Hour_morningAmPreservesHour() {
        assertEquals(9, ScheduleTimeConverter.to24Hour(9, isPm = false))
    }

    @Test
    fun to24Hour_12PmConvertsTo12() {
        assertEquals(12, ScheduleTimeConverter.to24Hour(12, isPm = true))
    }

    @Test
    fun to24Hour_afternoonPmAdds12() {
        assertEquals(15, ScheduleTimeConverter.to24Hour(3, isPm = true))
        assertEquals(23, ScheduleTimeConverter.to24Hour(11, isPm = true))
    }

    @Test
    fun roundtrip_allHoursArePreserved() {
        for (h24 in 0..23) {
            val (h12, isPm) = ScheduleTimeConverter.to12Hour(h24)
            val convertedBack = ScheduleTimeConverter.to24Hour(h12, isPm)
            assertEquals("Hour $h24 failed roundtrip", h24, convertedBack)
        }
    }
}
