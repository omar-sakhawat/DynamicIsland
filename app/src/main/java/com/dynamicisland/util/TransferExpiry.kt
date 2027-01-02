/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

import com.dynamicisland.model.IslandMode
import com.dynamicisland.model.IslandNotification

/** Expires download cards when the source app's notification disappears without a callback. */
object TransferExpiry {
    fun keysToExpire(
        cards: List<IslandNotification>,
        nowMs: Long,
        expiryMinutes: Int
    ): List<String> {
        if (expiryMinutes <= 0) return emptyList()
        val limitMs = expiryMinutes * 60_000L
        return cards.filter {
            it.mode == IslandMode.DownloadUpload &&
                !it.isEstimatedTransfer &&
                it.key.isNotEmpty() &&
                !DemoEvents.isDemoKey(it.key) &&
                it.lastPostedMs > 0L &&
                nowMs - it.lastPostedMs >= limitMs
        }.map { it.key }
    }
}
