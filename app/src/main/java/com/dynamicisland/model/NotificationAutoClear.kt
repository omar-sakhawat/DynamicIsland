/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.model

/**
 * Pure deadline and expiry rules for automatically clearing standard notifications from SmartIsland and the collapsed
 * pill after a user-selected duration.
 */
object NotificationAutoClear {
    fun isClearable(notification: IslandNotification): Boolean =
        notification.mode == IslandMode.Notification && notification.key.isNotEmpty()

    fun expiredKeys(
        notifications: List<IslandNotification>,
        nowMs: Long,
        timeoutSeconds: Int,
        activeExpandedKey: String? = null
    ): List<String> {
        if (timeoutSeconds <= 0) return emptyList()
        val timeoutMs = timeoutSeconds * 1000L
        return notifications
            .filter {
                isClearable(it) &&
                    it.key != activeExpandedKey &&
                    it.lastPostedMs > 0L &&
                    nowMs - it.lastPostedMs >= timeoutMs
            }
            .map { it.key }
    }

    fun nextDeadlineMs(
        notifications: List<IslandNotification>,
        timeoutSeconds: Int,
        activeExpandedKey: String? = null
    ): Long? {
        if (timeoutSeconds <= 0) return null
        val timeoutMs = timeoutSeconds * 1000L
        return notifications
            .asSequence()
            .filter { isClearable(it) && it.key != activeExpandedKey && it.lastPostedMs > 0L }
            .map { it.lastPostedMs + timeoutMs }
            .minOrNull()
    }
}
