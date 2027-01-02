/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.model

enum class MergeStyle(override val id: String, val baseDurationMs: Int) : StableId {
    SLIDE("slide", 420),
    BUBBLE("bubble", 900);

    companion object {
        const val ID_SLIDE = "slide"
        const val ID_BUBBLE = "bubble"

        val VALID_IDS: Set<String> = entries.map { it.id }.toSet()

        fun fromId(id: String?): MergeStyle = enumById(id, SLIDE)
    }
}
