/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

object ButtonPress {

    enum class Refusal {
        NoIntent,

        ViewGone
    }

    /** Null when the press may be sent. */
    fun refusal(hasIntent: Boolean, viaView: Boolean, liveLabels: List<String>, title: String): Refusal? = when {
        !hasIntent -> Refusal.NoIntent
        viaView && !hasLive(liveLabels, title) -> Refusal.ViewGone
        else -> null
    }

    fun hasLive(liveLabels: List<String>, title: String): Boolean {
        val wanted = title.trim()
        return liveLabels.any { it.trim().equals(wanted, ignoreCase = true) }
    }
}
