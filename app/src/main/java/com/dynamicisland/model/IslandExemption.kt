/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.model

enum class ExemptMode {
    None,

    Off,

    Static
}

/**
 * Apps that change the island while in the foreground (Settings > Exempt apps), per orientation. Portrait can also use
 * [ExemptMode.Static], landscape only [ExemptMode.Off]
 */
object IslandExemption {
    fun modeFor(
        foregroundPackage: String?,
        portraitOffApps: Set<String>,
        portraitStaticApps: Set<String>,
        landscapeOffApps: Set<String>,
        isLandscape: Boolean
    ): ExemptMode {
        if (foregroundPackage.isNullOrEmpty()) return ExemptMode.None
        if (isLandscape) {
            return if (foregroundPackage in landscapeOffApps) ExemptMode.Off else ExemptMode.None
        }
        return when {
            foregroundPackage in portraitOffApps -> ExemptMode.Off
            foregroundPackage in portraitStaticApps -> ExemptMode.Static
            else -> ExemptMode.None
        }
    }

    fun isOff(
        foregroundPackage: String?,
        portraitApps: Set<String>,
        landscapeApps: Set<String>,
        isLandscape: Boolean
    ): Boolean = modeFor(foregroundPackage, portraitApps, emptySet(), landscapeApps, isLandscape) == ExemptMode.Off
}
