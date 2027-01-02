/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.service

import android.content.pm.PackageManager
import java.util.concurrent.ConcurrentHashMap

internal class AppLabelCache(private val packageManager: PackageManager) {
    private val labels = ConcurrentHashMap<String, String>()

    fun labelOf(pkg: String): String = labels.getOrPut(pkg) {
        try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            pkg
        }
    }
}
