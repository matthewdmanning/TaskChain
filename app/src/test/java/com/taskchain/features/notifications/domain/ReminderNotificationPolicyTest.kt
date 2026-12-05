package com.taskchain.features.notifications.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards reminder deduplication so repeated deliveries for an active notification do not re-trigger banners. */
class ReminderNotificationPolicyTest {
    /** Verifies a reminder posts when the shade has no matching active notification ID. */
    @Test
    fun postsWhenShadeHasNoMatchingId() {
        val active = listOf(ActiveNotificationSnapshot(id = 10, title = "Evening"))

        assertTrue(ReminderNotificationPolicy.shouldNotify(emptyList(), requestCode = 42, displayTitle = "Morning"))
        assertTrue(ReminderNotificationPolicy.shouldNotify(active, requestCode = 42, displayTitle = "Morning"))
    }

    /** Verifies a repeated delivery with the same notification ID and title does not re-post. */
    @Test
    fun suppressesDuplicateWhenIdAndTitleAlreadyActive() {
        val active = listOf(
            ActiveNotificationSnapshot(id = 10, title = "Evening"),
            ActiveNotificationSnapshot(id = 42, title = "Morning"),
        )

        assertFalse(ReminderNotificationPolicy.shouldNotify(active, requestCode = 42, displayTitle = "Morning"))
    }

    /** Verifies a title update on an active notification ID is allowed through so the shade stays current. */
    @Test
    fun postsWhenActiveNotificationHasDifferentTitle() {
        val active = listOf(ActiveNotificationSnapshot(id = 42, title = "Old title"))

        assertTrue(ReminderNotificationPolicy.shouldNotify(active, requestCode = 42, displayTitle = "Updated title"))
        assertTrue(
            ReminderNotificationPolicy.shouldNotify(
                listOf(ActiveNotificationSnapshot(id = 42, title = null)),
                requestCode = 42,
                displayTitle = "Morning",
            ),
        )
    }
}
