/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UnlockRecord(val type: UnlockType, val atMillis: Long)

object UnlockTypeTracker {
    private val _last = MutableStateFlow<UnlockRecord?>(null)
    val last: StateFlow<UnlockRecord?> = _last.asStateFlow()

    fun record(type: UnlockType, nowMillis: Long): Boolean {
        val prev = _last.value
        if (prev != null && prev.type == type
            && nowMillis - prev.atMillis in 0..FaceUnlockLog.SAME_UNLOCK_MS) return false
        _last.value = UnlockRecord(type, nowMillis)
        return true
    }
}
