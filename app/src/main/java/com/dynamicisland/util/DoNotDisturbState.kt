/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

import android.app.NotificationManager
import android.content.Context
import com.dynamicisland.model.DndModes

/** Whether Do Not Disturb or a mode is on, for system events posted without a context at hand. */
object DoNotDisturbState {
    @Volatile private var notificationManager: NotificationManager? = null

    fun init(context: Context) {
        notificationManager = context.applicationContext.getSystemService(NotificationManager::class.java)
    }

    fun isOn(): Boolean {
        val manager = notificationManager ?: return false
        val filter = quietly { manager.currentInterruptionFilter } ?: return false
        return DndModes.filterActive(filter)
    }
}
