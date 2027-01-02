/*
 * Dynamic Island (2026-2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

/**
 * 1.0.24: central BiDi helper. Persian UI mixes RTL text with Latin brand names,
 * parentheticals and percentages; wrapping those fragments in Unicode directional
 * isolates (FSI \u2068 ... PDI \u2069, LRM \u200E) keeps them from reordering numbers
 * or punctuation. Persian digits are applied through [PersianDigits].
 */
object BiDiText {
    private const val FSI = "\u2068"
    private const val PDI = "\u2069"
    private const val LRM = "\u200E"

    /** Isolate a mixed-direction fragment inside RTL copy, e.g. "(Face ID)" or "100%". */
    fun isolate(text: String): String = FSI + text + PDI

    /** LRM guard for Latin trailing punctuation/numbers in RTL strings. */
    fun lrm(text: String): String = LRM + text

    /** Isolate + optional Persian digit conversion for readouts. */
    fun format(text: String, persianDigits: Boolean = isPersianLocale()): String =
        isolate(if (persianDigits) PersianDigits.convert(text) else text)

    /** Locale-aware: only Persian copy gets Persian digits. */
    fun isPersianLocale(): Boolean = java.util.Locale.getDefault().language == "fa"

    /** LTR guard on both sides of a percentage so U+066A never flips the digits. */
    fun percent(text: String): String = LRM + text + LRM

    /** Apply isolates to known Latin parentheticals in a Persian sentence. */
    fun parentheticals(text: String): String {
        var out = text
        for (token in listOf("(iOS)", "(One UI)", "(Face ID)", "(Overlay)", "(Debug Mode)", "(Tap)", "(Long Press)", "(Swipe Left)", "(Swipe Right)")) {
            if (out.contains(token)) out = out.replace(token, isolate(token))
        }
        return out
    }
}
