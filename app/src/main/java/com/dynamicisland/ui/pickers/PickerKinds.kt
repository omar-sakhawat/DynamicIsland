/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui.pickers

import com.dynamicisland.util.PickerRequest

/** No Android types, so it is plain-JVM testable. */
internal object PickerKinds {
    const val APPS = "apps"
    const val UTILITY = "utility"

    private val supported = setOf(APPS, UTILITY)

    /** Null for a picker this window cannot host (it closes instead of showing nothing). */
    fun resolve(raw: String?): String? = raw?.takeIf { it in supported }

    /** Null for an unknown request */
    fun forRequest(picker: String?): String? = when (picker) {
        PickerRequest.APPS -> APPS
        PickerRequest.UTILITY -> UTILITY
        else -> null
    }
}
