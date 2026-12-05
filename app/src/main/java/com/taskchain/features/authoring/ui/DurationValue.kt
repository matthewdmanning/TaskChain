package com.taskchain.features.authoring.ui

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.taskchain.core.ui.SECONDS_PER_MINUTE
import java.util.Locale

/**
 * State holder and domain math engine for authored durations.
 * Encapsulates all increment, decrement, preset, and validation logic away from UI components.
 *
 * @property minutes Selected minutes, clamped to [0, TASK_TIMER_MAX_MINUTES].
 * @property seconds Selected seconds, in [0, 59].
 * @property isTimed True if the task has an active countdown timer; false if untimed (manual advance).
 */
data class DurationValue(
    val minutes: Int = 0,
    val seconds: Int = 0,
    val isTimed: Boolean = true,
) {
    /**
     * Converts to total seconds for persistence, returning null when untimed or duration is zero.
     */
    val totalSeconds: Long?
        get() = if (isTimed) taskTimerFromPicker(minutes, seconds) else null

    /**
     * Digital formatted time string (e.g. "05:00").
     */
    val formattedDuration: String
        get() = String.format(Locale.ROOT, "%02d:%02d", minutes, seconds)

    /**
     * Human-readable unit summary (e.g. "5m 30s", "5 min", "30 sec").
     */
    val summaryText: String
        get() = when {
            minutes > 0 && seconds > 0 -> "${minutes}m ${seconds}s"
            minutes > 0 -> "$minutes min"
            else -> "$seconds sec"
        }

    /**
     * Returns a new DurationValue with minutes adjusted by [deltaMinutes], clamped between 0 and [TASK_TIMER_MAX_MINUTES].
     */
    fun withDeltaMinutes(deltaMinutes: Int): DurationValue {
        val next = (minutes + deltaMinutes).coerceIn(0, TASK_TIMER_MAX_MINUTES)
        return copy(minutes = next, isTimed = true)
    }

    /**
     * Returns a new DurationValue with seconds adjusted by [deltaSeconds], correctly rolling over/under minutes.
     */
    fun withDeltaSeconds(deltaSeconds: Int): DurationValue {
        val totalSec = (minutes.toLong() * SECONDS_PER_MINUTE + seconds + deltaSeconds)
            .coerceIn(0L, TASK_TIMER_MAX_MINUTES * SECONDS_PER_MINUTE + (SECONDS_PER_MINUTE - 1))
        return copy(
            minutes = (totalSec / SECONDS_PER_MINUTE).toInt(),
            seconds = (totalSec % SECONDS_PER_MINUTE).toInt(),
            isTimed = true,
        )
    }

    /**
     * Returns a new DurationValue set to [presetMinutes] with 0 seconds.
     */
    fun withPresetMinutes(presetMinutes: Int): DurationValue = copy(
        minutes = presetMinutes.coerceIn(0, TASK_TIMER_MAX_MINUTES),
        seconds = 0,
        isTimed = true,
    )

    /**
     * Toggles whether this task is timed or manual.
     */
    fun toggleTimed(): DurationValue = copy(isTimed = !isTimed)

    companion object {
        val Saver: Saver<DurationValue, Any> = listSaver(
            save = { listOf(it.minutes, it.seconds, it.isTimed) },
            restore = {
                DurationValue(
                    minutes = it[0] as Int,
                    seconds = it[1] as Int,
                    isTimed = it[2] as Boolean,
                )
            },
        )

        /**
         * Decodes an authored task duration into a [DurationValue].
         * When [timerSeconds] is null or non-positive, defaults the time digits to [DEFAULT_TASK_TIMER_SECONDS]
         * while setting [isTimed] to false.
         */
        fun fromSeconds(timerSeconds: Long?): DurationValue {
            if (timerSeconds == null || timerSeconds <= 0L) {
                val defaultSec = DEFAULT_TASK_TIMER_SECONDS
                return DurationValue(
                    minutes = (defaultSec / SECONDS_PER_MINUTE).toInt(),
                    seconds = (defaultSec % SECONDS_PER_MINUTE).toInt(),
                    isTimed = false,
                )
            }
            val safe = timerSeconds.coerceIn(1L, TASK_TIMER_MAX_MINUTES * SECONDS_PER_MINUTE + (SECONDS_PER_MINUTE - 1))
            return DurationValue(
                minutes = (safe / SECONDS_PER_MINUTE).toInt(),
                seconds = (safe % SECONDS_PER_MINUTE).toInt(),
                isTimed = true,
            )
        }
    }
}
