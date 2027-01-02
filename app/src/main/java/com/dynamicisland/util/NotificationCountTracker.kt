/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

import com.dynamicisland.model.CountEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Notifications for the count idle widget, kept by the listener service and read by the widget. */
object NotificationCountTracker {
    private val state = MutableStateFlow<List<CountEntry>>(emptyList())
    val entries: StateFlow<List<CountEntry>> = state

    fun update(entries: List<CountEntry>) {
        if (state.value != entries) state.value = entries
    }

    fun clear() {
        state.value = emptyList()
    }
}
