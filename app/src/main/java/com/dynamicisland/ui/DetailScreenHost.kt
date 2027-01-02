/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui

import android.annotation.SuppressLint
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.dynamicisland.ui.whatsnew.WhatsNewDialog
import com.dynamicisland.ui.sections.NewUserTour
import com.dynamicisland.util.AppLogRecorder
import com.dynamicisland.util.ReportSharer
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dynamicisland.R
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.data.SmartIslandSettingsRepository
import com.dynamicisland.service.SmartIslandNotificationListenerService
import com.dynamicisland.ui.glass.LocalLiquidGlass
import com.dynamicisland.ui.search.searchAnchor
import com.dynamicisland.ui.sections.AboutSection
import com.dynamicisland.ui.sections.AppShortcutsSection
import com.dynamicisland.ui.sections.AppsSection
import com.dynamicisland.ui.sections.BackupRestoreSection
import com.dynamicisland.ui.sections.CalendarSettingsCard
import com.dynamicisland.ui.sections.CustomizationsSection
import com.dynamicisland.ui.components.IslandLivePreviewCard
import com.dynamicisland.ui.sections.DemoSection
import com.dynamicisland.ui.sections.DeveloperOptionsSection
import com.dynamicisland.ui.sections.FaceIdSettingsSection
import com.dynamicisland.ui.sections.GesturesSection
import com.dynamicisland.ui.sections.BrandGuideCard
import com.dynamicisland.ui.sections.HelpSection
import com.dynamicisland.ui.sections.IdleWidgetsSettingsSection
import com.dynamicisland.ui.sections.NetSpeedSettingsCard
import com.dynamicisland.ui.sections.NotificationHistorySection
import com.dynamicisland.ui.sections.NotificationsAndPrivacySection
import com.dynamicisland.ui.sections.PermissionsSection
import com.dynamicisland.ui.sections.StatusBarHideSection
import com.dynamicisland.ui.sections.SupportSection
import com.dynamicisland.ui.sections.TimingSection
import com.dynamicisland.ui.sections.UpdatesAndDownloadsSection
import com.dynamicisland.ui.sections.WeatherSettingsCard

@Composable
internal fun DetailScreenHost(
    section: FeatureDetailSection,
    settings: SmartIslandSettings,
    repository: SmartIslandSettingsRepository,
    overlayGranted: Boolean,
    notificationGranted: Boolean,
    batteryIgnored: Boolean,
    bluetoothGranted: Boolean,
    onBack: () -> Unit,
    onBluetoothClick: () -> Unit,
    onRefreshPermissions: () -> Unit,
    onNavigateTo: (FeatureDetailSection) -> Unit = {}
) {
    val isScrollableParent = section != FeatureDetailSection.NotificationHistory &&
        section != FeatureDetailSection.Apps
    val scrollModifier = if (isScrollableParent) Modifier.verticalScroll(rememberScrollState()) else Modifier
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val horizontalPad = contentSidePadding(screenWidthDp)
    // v1.0.23 Phase 3: the live island preview stays pinned while the color
    // controls scroll, so color / opacity / corner changes are always visible.
    val stickyPreview = section == FeatureDetailSection.ColorStudio && isScrollableParent

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPad, vertical = 14.dp)
    ) {
        if (stickyPreview) {
            IslandLivePreviewCard(settings = settings)
            Spacer(modifier = Modifier.height(12.dp))
        }
        Column(
            modifier = Modifier
                .then(if (stickyPreview) Modifier.weight(1f) else Modifier.fillMaxSize())
                .then(scrollModifier),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        DetailHeader(section = section, onBack = onBack)

        DetailBody(
            section = section,
            settings = settings,
            repository = repository,
            overlayGranted = overlayGranted,
            notificationGranted = notificationGranted,
            batteryIgnored = batteryIgnored,
            bluetoothGranted = bluetoothGranted,
            onBluetoothClick = onBluetoothClick,
            onRefreshPermissions = onRefreshPermissions,
            onNavigateTo = onNavigateTo,
            stickyPreview = stickyPreview
        )

        if (isScrollableParent) {
            Spacer(modifier = Modifier.height(16.dp))
        }
        }
    }
}

@Composable
private fun DetailHeader(
    section: FeatureDetailSection,
    onBack: () -> Unit
) {
    val isGlass = LocalLiquidGlass.current
    val title = when (section) {
        FeatureDetailSection.NotificationRules -> stringResource(R.string.detail_title_notifications_privacy)
        FeatureDetailSection.AppShortcuts -> stringResource(R.string.detail_title_app_shortcuts)
        FeatureDetailSection.NotificationHistory -> stringResource(R.string.detail_title_notification_history)
        FeatureDetailSection.ColorStudio -> stringResource(R.string.detail_title_color_studio)
        FeatureDetailSection.GesturesGuide -> stringResource(R.string.detail_title_gestures_guide)
        FeatureDetailSection.PermissionsCenter -> stringResource(R.string.detail_title_permissions_center)
        FeatureDetailSection.BackupRestore -> stringResource(R.string.detail_title_backup_restore)
        FeatureDetailSection.Diagnostics -> stringResource(R.string.detail_title_diagnostics)
        FeatureDetailSection.Timing -> stringResource(R.string.detail_title_timing)
        FeatureDetailSection.Apps -> stringResource(R.string.detail_title_apps)
        FeatureDetailSection.IdleWidgets -> stringResource(R.string.idle_widgets_title)
        FeatureDetailSection.About -> stringResource(R.string.detail_title_about)
        FeatureDetailSection.UpdatesAndDownloads -> stringResource(R.string.detail_title_updates_downloads)
        FeatureDetailSection.SupportCommunity -> stringResource(R.string.detail_title_support_community)
        FeatureDetailSection.DeveloperOptions -> stringResource(R.string.detail_title_developer_options)
        FeatureDetailSection.FaceIdSettings -> stringResource(R.string.detail_title_face_id)
        FeatureDetailSection.WeatherSettings -> stringResource(R.string.weather_cfg_title)
        FeatureDetailSection.NetSpeedSettings -> stringResource(R.string.net_cfg_title)
        FeatureDetailSection.CalendarSettings -> stringResource(R.string.cal_cfg_title)
        FeatureDetailSection.StatusBarHide -> stringResource(R.string.detail_title_status_bar)
        FeatureDetailSection.Help -> stringResource(R.string.detail_title_help)
        FeatureDetailSection.Demo -> stringResource(R.string.detail_title_demo)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilledTonalIconButton(
                onClick = onBack,
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(
                        alpha = if (isGlass) 0.65f else 1f
                    ),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    }
}

@Composable
private fun ColumnScope.DetailBody(
    section: FeatureDetailSection,
    settings: SmartIslandSettings,
    repository: SmartIslandSettingsRepository,
    overlayGranted: Boolean,
    notificationGranted: Boolean,
    batteryIgnored: Boolean,
    bluetoothGranted: Boolean,
    onBluetoothClick: () -> Unit,
    onRefreshPermissions: () -> Unit,
    onNavigateTo: (FeatureDetailSection) -> Unit,
    stickyPreview: Boolean = false
) {
    when (section) {
        FeatureDetailSection.NotificationRules -> {
            NotificationsAndPrivacySection(
                settings = settings,
                repository = repository,
                onOpenApps = { onNavigateTo(FeatureDetailSection.Apps) }
            )
        }
        FeatureDetailSection.AppShortcuts -> {
            AppShortcutsSection(settings = settings, repository = repository)
        }
        FeatureDetailSection.NotificationHistory -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                NotificationHistorySection(settings = settings, repository = repository)
            }
        }
        FeatureDetailSection.ColorStudio -> {
            CustomizationsSection(
                settings = settings,
                repository = repository,
                includePreview = !stickyPreview
            )
        }
        FeatureDetailSection.GesturesGuide -> {
            GesturesSection(settings = settings, repository = repository)
        }
        FeatureDetailSection.PermissionsCenter -> {
            PermissionsDetail(
                overlayGranted = overlayGranted,
                notificationGranted = notificationGranted,
                batteryIgnored = batteryIgnored,
                bluetoothGranted = bluetoothGranted,
                onBluetoothClick = onBluetoothClick,
                onRefreshPermissions = onRefreshPermissions
            )
            BrandGuideCard()
        }
        FeatureDetailSection.BackupRestore -> {
            BackupRestoreSection(settings = settings, repository = repository)
        }
        FeatureDetailSection.Diagnostics -> {
            DeveloperOptionsSection(settings = settings, repository = repository)
        }
        FeatureDetailSection.Timing -> {
            TimingSection(settings = settings, repository = repository)
        }
        FeatureDetailSection.Apps -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                AppsSection(settings = settings, repository = repository)
            }
        }
        FeatureDetailSection.IdleWidgets -> {
            IdleWidgetsSettingsSection(
                settings = settings,
                repository = repository,
                onOpenWeatherSettings = { onNavigateTo(FeatureDetailSection.WeatherSettings) },
                onOpenNetSpeedSettings = { onNavigateTo(FeatureDetailSection.NetSpeedSettings) },
                onOpenCalendarSettings = { onNavigateTo(FeatureDetailSection.CalendarSettings) }
            )
        }
        FeatureDetailSection.About -> {
            AboutSection(settings = settings, repository = repository)
        }
        FeatureDetailSection.UpdatesAndDownloads -> {
            UpdatesAndDownloadsSection(settings = settings, repository = repository)
        }
        FeatureDetailSection.SupportCommunity -> {
            SupportSection()
        }
        FeatureDetailSection.DeveloperOptions -> {
            DeveloperOptionsSection(settings = settings, repository = repository)
        }
        FeatureDetailSection.FaceIdSettings -> {
            FaceIdSettingsSection(settings = settings, repository = repository)
        }
        FeatureDetailSection.WeatherSettings -> {
            WeatherSettingsCard(
                settings = settings,
                repository = repository,
                modifier = Modifier.searchAnchor("idle.weather")
            )
        }
        FeatureDetailSection.NetSpeedSettings -> {
            NetSpeedSettingsCard(
                settings = settings,
                repository = repository,
                modifier = Modifier.searchAnchor("idle.netspeed")
            )
        }
        FeatureDetailSection.CalendarSettings -> {
            CalendarSettingsCard(modifier = Modifier.searchAnchor("idle.calendar"))
        }
        FeatureDetailSection.StatusBarHide -> {
            StatusBarHideSection(settings = settings, repository = repository)
        }
        FeatureDetailSection.Demo -> {
            DemoSection(settings = settings, notificationRepository = null)
        }
        FeatureDetailSection.Help -> {
            val shareContext = LocalContext.current
            val shareScope = rememberCoroutineScope()
            var showWhatsNewInHelp by rememberSaveable { mutableStateOf(false) }
            var showTourInHelp by rememberSaveable { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                HelpSection(
                    onOpenGestures = { onNavigateTo(FeatureDetailSection.GesturesGuide) },
                    onOpenPermissions = { onNavigateTo(FeatureDetailSection.PermissionsCenter) },
                    onShareReport = {
                        shareScope.launch {
                            runCatching {
                                ReportSharer.share(shareContext, AppLogRecorder.generateDiagnosticReport(shareContext, settings))
                            }
                        }
                    },
                    onShowWhatsNew = { showWhatsNewInHelp = true },
                    onReplayTour = { showTourInHelp = true }
                )
            }
            if (showWhatsNewInHelp) {
                WhatsNewDialog(onDismiss = { showWhatsNewInHelp = false })
            }
            if (showTourInHelp) {
                NewUserTour(settings = settings, onFinish = { showTourInHelp = false })
            }
        }
    }
}

@SuppressLint("BatteryLife")
@Composable
private fun PermissionsDetail(
    overlayGranted: Boolean,
    notificationGranted: Boolean,
    batteryIgnored: Boolean,
    bluetoothGranted: Boolean,
    onBluetoothClick: () -> Unit,
    onRefreshPermissions: () -> Unit
) {
    val context = LocalContext.current
    PermissionsSection(
        overlayGranted = overlayGranted,
        notificationGranted = notificationGranted,
        batteryIgnored = batteryIgnored,
        bluetoothGranted = bluetoothGranted,
        onOverlayClick = {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        },
        onNotificationClick = {
            val detailIntent = Intent("android.settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS").apply {
                val component = ComponentName(context, SmartIslandNotificationListenerService::class.java)
                putExtra("android.provider.extra.NOTIFICATION_LISTENER_COMPONENT_NAME", component.flattenToString())
            }
            runCatching {
                context.startActivity(detailIntent)
            }.onFailure {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        },
        onBatteryClick = {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                        .setData(Uri.parse("package:${context.packageName}"))
                )
            }.onFailure {
                context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        },
        onBluetoothClick = onBluetoothClick,
        onRefreshPermissions = onRefreshPermissions
    )
}
