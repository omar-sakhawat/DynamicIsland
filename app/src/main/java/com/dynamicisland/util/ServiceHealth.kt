/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.util

import android.os.SystemClock

/**
 * Heartbeat of the overlay service, for the Diagnostics health card.
 * The service beats every 30 seconds; a stale beat means an OEM task killer
 * (or a crash) took the island down. Non-composable, process-local.
 */
object ServiceHealth {
    @Volatile private var lastBeatElapsedMs: Long = -1L
    @Volatile var startedAtElapsedMs: Long = -1L
        private set

    /** Called by the overlay service on a slow timer. */
    fun beat() {
        startedAtElapsedMs = SystemClock.elapsedRealtime()
        lastBeatElapsedMs = startedAtElapsedMs
    }

    /** Seconds since the last beat; -1 when the service never beat in this process. */
    fun secondsSinceBeat(): Long {
        val last = lastBeatElapsedMs
        if (last < 0L) return -1L
        return (SystemClock.elapsedRealtime() - last) / 1000L
    }

    /** Seconds the service has been up in this process; -1 when unknown. */
    fun uptimeSeconds(): Long {
        val start = startedAtElapsedMs
        if (start < 0L) return -1L
        return (SystemClock.elapsedRealtime() - start) / 1000L
    }
}
