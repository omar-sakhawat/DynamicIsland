/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.model

import kotlin.math.abs

object PagerSelection {
    fun pageGroups(cards: List<IslandNotification>, selectedIndex: Int): List<String> =
        appGroupPageIndices(cards, selectedIndex).mapNotNull { index -> cards.getOrNull(index)
            ?.let { appGroupKey(it) } }

    fun shapeChanged(previous: List<String>?, current: List<String>): Boolean = previous != null && previous != current

    /** Page the pager must jump to (no animation) after the pages changed shape. */
    fun jumpTarget(currentPage: Int, selectedPage: Int, pageCount: Int): Int? {
        if (pageCount <= 0) return null
        val target = selectedPage.coerceIn(0, pageCount - 1)
        return target.takeIf { it != currentPage }
    }

    fun jumpsToPage(snapRequested: Boolean, currentPage: Int, selectedPage: Int): Boolean =
        snapRequested || abs(selectedPage - currentPage) > 1

    fun mayWriteBack(draggedByFinger: Boolean, settledPage: Int, pageCount: Int): Boolean =
        draggedByFinger && settledPage in 0 until pageCount

    fun dragStillValid(shapeChangedDuringDrag: Boolean): Boolean = !shapeChangedDuringDrag
}
