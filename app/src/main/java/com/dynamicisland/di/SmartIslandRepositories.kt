/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.di

import android.content.Context
import com.dynamicisland.data.INotificationHistoryRepository
import com.dynamicisland.data.INotificationRepository
import com.dynamicisland.data.SmartIslandSettingsRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SmartIslandRepositoriesEntryPoint {
    fun settingsRepository(): SmartIslandSettingsRepository
    fun notificationRepository(): INotificationRepository
    fun notificationHistoryRepository(): INotificationHistoryRepository
}

object SmartIslandRepositories {
    fun settingsRepository(context: Context): SmartIslandSettingsRepository =
        entryPoint(context).settingsRepository()

    fun notificationRepository(context: Context): INotificationRepository =
        entryPoint(context).notificationRepository()

    fun historyRepository(context: Context): INotificationHistoryRepository =
        entryPoint(context).notificationHistoryRepository()

    private fun entryPoint(context: Context): SmartIslandRepositoriesEntryPoint =
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            SmartIslandRepositoriesEntryPoint::class.java
        )
}
