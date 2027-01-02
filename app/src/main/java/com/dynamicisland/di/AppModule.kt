/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.di

import android.content.Context
import com.dynamicisland.data.INotificationHistoryRepository
import com.dynamicisland.data.INotificationRepository
import com.dynamicisland.data.NotificationHistoryRepository
import com.dynamicisland.data.SmartIslandNotificationRepository
import com.dynamicisland.data.SmartIslandSettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSettingsRepository(
        @ApplicationContext context: Context
    ): SmartIslandSettingsRepository = SmartIslandSettingsRepository(context)

    @Provides
    @Singleton
    fun provideNotificationRepository(): INotificationRepository =
        SmartIslandNotificationRepository()

    @Provides
    @Singleton
    fun provideNotificationHistoryRepository(
        @ApplicationContext context: Context
    ): INotificationHistoryRepository = NotificationHistoryRepository(context)
}
