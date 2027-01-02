/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.model

import kotlin.enums.enumEntries

interface StableId {
    val id: String
}

inline fun <reified E> enumByIdOrNull(id: String?, ignoreCase: Boolean = false): E?
    where E : Enum<E>, E : StableId =
    if (id == null) null else enumEntries<E>().firstOrNull { it.id.equals(id, ignoreCase) }

inline fun <reified E> enumById(id: String?, default: E, ignoreCase: Boolean = false): E
    where E : Enum<E>, E : StableId =
    enumByIdOrNull<E>(id, ignoreCase) ?: default
