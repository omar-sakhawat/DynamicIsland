/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

/**
 * Latin → Persian digit conversion for numeric readouts (battery percent, timers).
 * Persian is used only when the user turns the toggle on; everything else stays Latin.
 */
object PersianDigits {
    private const val LATIN = "0123456789"
    private const val PERSIAN = "۰۱۲۳۴۵۶۷۸۹"

    fun convert(text: String): String {
        if (text.none { it in LATIN }) return text
        val sb = StringBuilder(text.length)
        for (c in text) {
            val index = LATIN.indexOf(c)
            sb.append(if (index >= 0) PERSIAN[index] else c)
        }
        return sb.toString()
    }
}
