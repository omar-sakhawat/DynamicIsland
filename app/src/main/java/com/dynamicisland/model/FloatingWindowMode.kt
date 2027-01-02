/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.model

/**
 * Engine that opens the floating window. [System]: Android's own freeform windowing (needs ROM / developer-options
 * support). [Lmo]: LMO Freeform (`com.libremobileos.freeform`) via its exported START_FREEFORM broadcast
 */
enum class FloatingWindowMode(override val id: String) : StableId {
    System("system"),
    Lmo("lmo");

    companion object {
        const val ID_SYSTEM = "system"
        const val ID_LMO = "lmo"
        val VALID_IDS: Set<String> = entries.map { it.id }.toSet()

        fun fromId(id: String?): FloatingWindowMode = enumById(id, System)
    }
}

enum class FloatingWindowRoute { Off, System, Lmo }

fun floatingWindowRoute(enabled: Boolean, modeId: String?): FloatingWindowRoute = when {
    !enabled -> FloatingWindowRoute.Off
    FloatingWindowMode.fromId(modeId) == FloatingWindowMode.Lmo -> FloatingWindowRoute.Lmo
    else -> FloatingWindowRoute.System
}
