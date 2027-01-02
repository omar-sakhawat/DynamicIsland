/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui

import android.content.Context
import androidx.compose.runtime.Composable
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.data.SmartIslandSettingsRepository
import com.dynamicisland.ui.sections.AboutSection
import com.dynamicisland.ui.sections.AppShortcutsSection
import com.dynamicisland.ui.sections.AppsSection
import com.dynamicisland.ui.sections.BackupRestoreSection
import com.dynamicisland.ui.sections.CalendarSettingsCard
import com.dynamicisland.ui.sections.CustomizationsSection
import com.dynamicisland.ui.sections.DeveloperOptionsSection
import com.dynamicisland.ui.sections.DemoSection
import com.dynamicisland.ui.sections.FaceIdSettingsSection
import com.dynamicisland.ui.sections.GesturesSection
import com.dynamicisland.ui.sections.HelpSection
import com.dynamicisland.ui.sections.IdleWidgetsSection
import com.dynamicisland.ui.sections.NetSpeedSettingsCard
import com.dynamicisland.ui.sections.NotificationHistorySection
import com.dynamicisland.ui.sections.NotificationsAndPrivacySection
import com.dynamicisland.ui.sections.StatusBarHideSection
import com.dynamicisland.ui.sections.SupportSection
import com.dynamicisland.ui.sections.TimingSection
import com.dynamicisland.ui.sections.UpdatesAndDownloadsSection
import com.dynamicisland.ui.sections.WeatherSettingsCard

/**
 * 1.0.16: every settings screen as a composable scene, shared by the English and the
 * Persian visual tours, so each screen is captured in both languages in CI.
 * Base names are prefixed with the capture index and suffixed with the language.
 */
internal fun tourScreenScenes(
    settings: SmartIslandSettings,
    repository: SmartIslandSettingsRepository
): List<Pair<String, @Composable () -> Unit>> = listOf(
    "settings" to {
        SettingsOverviewSection(
            settings = settings,
            searchQuery = "",
            onSearchQueryChange = {},
            searchResults = emptyList(),
            onSearchPick = {},
            overlayGranted = true,
            notificationGranted = true,
            batteryIgnored = true,
            onThemeModeChange = {},
            onLiquidGlassChange = {},
            onMaterialYouChange = {},
            onAccentChange = {},
            onIslandFontChange = {},
            onFontMixChange = { _, _, _, _ -> },
            onNavigateTo = {}
        )
    },
    "colorstudio" to { CustomizationsSection(settings = settings, repository = repository) },
    "notif_rules" to { NotificationsAndPrivacySection(settings = settings, repository = repository) },
    "apps" to { AppsSection(settings = settings, repository = repository) },
    "history" to { NotificationHistorySection() },
    "gestures" to { GesturesSection() },
    "timing" to { TimingSection(settings = settings, repository = repository) },
    "idle" to { IdleWidgetsSection(settings = settings, repository = repository) },
    "shortcuts" to { AppShortcutsSection(settings = settings, repository = repository) },
    "statusbar" to { StatusBarHideSection(settings = settings, repository = repository) },
    "backup" to { BackupRestoreSection(settings = settings, repository = repository) },
    "updates" to { UpdatesAndDownloadsSection() },
    "dev" to { DeveloperOptionsSection(settings = settings, repository = repository) },
    "faceid" to { FaceIdSettingsSection(settings = settings, repository = repository) },
    "about" to { AboutSection() },
    "support" to { SupportSection() },
    "help" to { HelpSection(onOpenGestures = {}, onOpenPermissions = {}) },
    "demo" to { DemoSection(settings = settings, notificationRepository = null) },
    "weather" to { WeatherSettingsCard(settings = settings, repository = repository) },
    "netspeed" to { NetSpeedSettingsCard(settings = settings, repository = repository) },
    "calendar" to { CalendarSettingsCard() }
)

/** A throwaway repository safe to use inside one Robolectric test method. */
internal fun tourRepository(context: Context): SmartIslandSettingsRepository =
    SmartIslandSettingsRepository(context)
