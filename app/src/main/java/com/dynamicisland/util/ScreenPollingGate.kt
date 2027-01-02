/*
 * Dynamic Island (2026-2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

import java.util.concurrent.atomic.AtomicBoolean

/**
 * 1.0.24: screen-state polling gate. ACTION_SCREEN_OFF pauses every periodic
 * watcher; ACTION_SCREEN_ON resumes it. Avoids wake-ups while the panel is off.
 */
object ScreenPollingGate {
    private val screenOff = AtomicBoolean(false)

    val isPaused: Boolean get() = screenOff.get()
    val isInteractive: Boolean get() = !screenOff.get()

    fun pauseForScreenOff() { screenOff.set(true) }
    fun resumeForScreenOn() { screenOff.set(false) }
}
