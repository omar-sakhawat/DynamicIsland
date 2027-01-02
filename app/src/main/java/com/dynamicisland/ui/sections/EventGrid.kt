/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui.sections

internal const val WIDE_GRID_MIN_WIDTH_DP = 600

internal fun eventGridColumns(screenWidthDp: Int): Int =
    if (screenWidthDp >= WIDE_GRID_MIN_WIDTH_DP) 3 else 2

internal fun <T> gridRows(items: List<T>, columns: Int): List<List<T>> =
    if (items.isEmpty()) emptyList() else items.chunked(columns.coerceAtLeast(1))
