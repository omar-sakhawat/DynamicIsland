/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.model

data class NextEvent(val title: String, val beginMs: Long, val endMs: Long)

object CalendarRules {
    const val LOOK_AHEAD_MS = 24L * 60L * 60L * 1000L

    const val ISLAND_EVENT_HEIGHT_DP = 96f

    fun islandShows(beginMs: Long, nowMs: Long): Boolean = beginMs > nowMs && beginMs - nowMs <= LOOK_AHEAD_MS

    fun pickNext(events: List<NextEvent>, nowMs: Long): NextEvent? = events.filter { it.beginMs > nowMs }
            .minByOrNull { it.beginMs }

    fun shortTitle(title: String, max: Int): String {
        val clean = title.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) return "Event"
        return if (clean.length <= max) clean else clean.take((max - 1).coerceAtLeast(1)).trimEnd() + "\u2026"
    }
}
