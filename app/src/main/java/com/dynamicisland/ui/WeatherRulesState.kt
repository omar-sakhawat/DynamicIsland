/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import java.util.Calendar

private const val LOCAL_HOUR_POLL_MS = 60_000L

private fun currentLocalHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

@Composable
internal fun rememberLocalHour(track: Boolean): State<Int> =
    produceState(initialValue = currentLocalHour(), track) {
        value = currentLocalHour()
        if (!track) return@produceState
        while (true) {
            delay(LOCAL_HOUR_POLL_MS)
            value = currentLocalHour()
        }
    }
