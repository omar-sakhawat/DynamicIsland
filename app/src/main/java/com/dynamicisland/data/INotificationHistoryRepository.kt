/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.data

import kotlinx.coroutines.flow.StateFlow

interface INotificationHistoryRepository {
    val history: StateFlow<List<NotificationHistoryEntry>>
    suspend fun saveEntry(entry: NotificationHistoryEntry)
    suspend fun markAsOpened(notificationKey: String)
    suspend fun deleteEntry(id: Long)
    suspend fun deleteByPackage(packageName: String): Int
    suspend fun clearAll()
    suspend fun search(query: String): List<NotificationHistoryEntry>
    suspend fun cleanupOldEntries(retentionHours: Int)
    suspend fun reload()
}
