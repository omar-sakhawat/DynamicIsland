/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

import android.content.Context

object OemAutostartUtil {

    /**
     * Opens the manufacturer's Autostart / background management screen so OEM power managers (MIUI Powerkeeper,
     * ColorOS, Samsung Care, Vivo) stop killing background accessibility services. Never throws
     */
    fun openAutostartSettings(context: Context, deviceType: String? = null): Boolean {
        return try {
            val device = OemDeviceRules.resolveEffectiveDevice(deviceType)
            val intents = OemDeviceRules.getAutostartIntents(context, device)

            for (intent in intents) {
                if (context.safeStartActivity(intent, errorMessage = null)) {
                    return true
                }
            }

            false
        } catch (t: Throwable) {
            AppLogRecorder.w("OemAutostartUtil", "opening autostart settings failed", t)
            false
        }
    }
}
