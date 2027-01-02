/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.data

data class NotificationHistoryEntry(
    val id: Long = 0L,
    val notificationKey: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val subText: String? = null,
    val postTimeMillis: Long,
    val category: String? = null,
    val channelId: String? = null,
    val mode: String = "Notification",
    val actionTitles: List<String> = emptyList(),
    val wasOpened: Boolean = false,
    val wasDismissed: Boolean = false
)
