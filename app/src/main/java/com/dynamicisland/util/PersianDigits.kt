/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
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
