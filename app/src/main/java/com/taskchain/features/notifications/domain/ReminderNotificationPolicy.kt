package com.taskchain.features.notifications.domain

/** Snapshot of a reminder notification currently present in the Android shade. */
data class ActiveNotificationSnapshot(
    val id: Int,
    val title: String?,
)

/**
 * Decides whether a delivered routine reminder should post a notification or keep the active one in place.
 * Used by [com.taskchain.features.notifications.platform.ReminderNotification] so repeated deliveries for an
 * already-visible reminder update intent state without re-triggering a duplicate heads-up banner.
 */
object ReminderNotificationPolicy {
    /**
     * Use this function before calling `NotificationManagerCompat.notify` for a reminder delivery.
     * Inputs: `activeNotifications` — active shade entries; `requestCode` — notification ID; `displayTitle` — resolved title.
     * Returns true when no active entry already matches both ID and title.
     */
    fun shouldNotify(
        activeNotifications: List<ActiveNotificationSnapshot>,
        requestCode: Int,
        displayTitle: String,
    ): Boolean = activeNotifications.none { it.id == requestCode && it.title == displayTitle }
}
