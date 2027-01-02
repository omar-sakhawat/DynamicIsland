/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

/**
 * Class names of the app's manifest components, so this layer can address them without importing the service,
 * receiver or activity classes. `AppComponentsTest` pins each name to its class
 */
object AppComponents {
    const val MAIN_ACTIVITY = "com.dynamicisland.MainActivity"
    const val OVERLAY_SERVICE = "com.dynamicisland.service.SmartIslandOverlayService"
    const val LISTENER_SERVICE = "com.dynamicisland.service.SmartIslandNotificationListenerService"
    const val TIMER_RECEIVER = "com.dynamicisland.receiver.TimerActionReceiver"
    const val STOPWATCH_RECEIVER = "com.dynamicisland.receiver.StopwatchActionReceiver"
}
