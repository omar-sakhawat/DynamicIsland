/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.util

import android.content.ComponentName
import android.content.Context
import android.provider.Settings

/** Whether the overlay accessibility service is switched on in the system settings. */
internal fun Context.isOverlayAccessibilityServiceEnabled(): Boolean {
    val expected = ComponentName(packageName, AppComponents.OVERLAY_SERVICE)
    val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        ?: return false
    return enabled.split(':').any { ComponentName.unflattenFromString(it) == expected }
}
