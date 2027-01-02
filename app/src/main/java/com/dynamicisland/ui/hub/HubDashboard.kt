/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui.hub

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dynamicisland.R
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.ui.FeatureDetailSection
import com.dynamicisland.ui.components.IslandLivePreviewCard
import com.dynamicisland.ui.components.MirroredChevron
import com.dynamicisland.ui.components.TonalIconBadge
import com.dynamicisland.ui.glass.Switch

/**
 * 1.0.21: the first screen is a SHORT dashboard instead of a long settings list.
 * Hero → two quick tiles → three priorities → progressive disclosure for everything else.
 * Same composition in the light and the dark world; only the palette changes.
 */
@Composable
internal fun HubDashboard(
    settings: SmartIslandSettings,
    canEnable: Boolean,
    onTogglePower: (Boolean) -> Unit,
    onNavigateTo: (FeatureDetailSection) -> Unit,
    onOpenSettingsHub: () -> Unit,
    onOpenPermissions: () -> Unit
) {
    val palette = LocalHubPalette.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        HubHero(enabled = settings.enabled, canEnable = canEnable, onSearch = onOpenSettingsHub)

        HubPanel {
            IslandLivePreviewCard(
                settings = settings,
                modifier = Modifier.clip(RoundedCornerShape(palette.corner))
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HubQuickPowerTile(
                modifier = Modifier.weight(1f),
                enabled = settings.enabled,
                canEnable = canEnable,
                onToggle = onTogglePower
            )
            HubQuickTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Palette,
                label = stringResource(R.string.hub_quick_colors),
                caption = stringResource(R.string.hub_quick_colors_caption),
                onClick = { onNavigateTo(FeatureDetailSection.ColorStudio) }
            )
        }

        HubSectionLabel(stringResource(R.string.hub_priorities))
        HubPriorityCard(
            icon = Icons.Rounded.Notifications,
            title = stringResource(R.string.hub_priority_notifications),
            caption = stringResource(R.string.hub_priority_notifications_caption),
            onClick = { onNavigateTo(FeatureDetailSection.NotificationRules) }
        )
        HubPriorityCard(
            icon = Icons.Rounded.Palette,
            title = stringResource(R.string.hub_priority_appearance),
            caption = stringResource(R.string.hub_priority_appearance_caption),
            onClick = { onNavigateTo(FeatureDetailSection.ColorStudio) }
        )
        HubPriorityCard(
            icon = Icons.Rounded.Gesture,
            title = stringResource(R.string.hub_priority_behavior),
            caption = stringResource(R.string.hub_priority_behavior_caption),
            onClick = { onNavigateTo(FeatureDetailSection.GesturesGuide) }
        )

        HubSectionLabel(stringResource(R.string.hub_everything_else))
        HubPanel {
            HubRow(Icons.Rounded.Timer, R.string.card_timing_title, FeatureDetailSection.Timing, onNavigateTo, showDivider = true)
            HubRow(Icons.Rounded.Widgets, R.string.idle_widgets_title, FeatureDetailSection.IdleWidgets, onNavigateTo)
            HubRow(Icons.Rounded.Tune, R.string.card_app_shortcuts_title, FeatureDetailSection.AppShortcuts, onNavigateTo)
            HubRow(Icons.Rounded.History, R.string.card_notification_history_title, FeatureDetailSection.NotificationHistory, onNavigateTo)
            HubRow(Icons.Rounded.Shield, R.string.card_permissions_setup_title, FeatureDetailSection.PermissionsCenter, onNavigateTo)
            HubRow(Icons.Rounded.VisibilityOff, R.string.card_status_bar_title, FeatureDetailSection.StatusBarHide, onNavigateTo)
            HubRow(Icons.Rounded.SettingsBackupRestore, R.string.card_backup_restore_title, FeatureDetailSection.BackupRestore, onNavigateTo)
            HubRow(Icons.Rounded.Science, R.string.tab_demo, FeatureDetailSection.Help, onNavigateTo)
            HubRow(Icons.Rounded.Download, R.string.card_updates_downloads_title, FeatureDetailSection.UpdatesAndDownloads, onNavigateTo)
            HubRow(Icons.Rounded.Code, R.string.card_developer_options_title, FeatureDetailSection.DeveloperOptions, onNavigateTo)
            HubRow(Icons.Rounded.People, R.string.card_support_requests_title, FeatureDetailSection.SupportCommunity, onNavigateTo)
            HubRow(Icons.Rounded.HelpOutline, R.string.help_entry_title, FeatureDetailSection.Help, onNavigateTo)
            HubRow(Icons.Rounded.Info, R.string.card_about_title, FeatureDetailSection.About, onNavigateTo, showDivider = false)
        }
        TextButton(
            onClick = onOpenSettingsHub,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = stringResource(R.string.hub_more_settings),
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun HubHero(enabled: Boolean, canEnable: Boolean, onSearch: () -> Unit) {
    val palette = LocalHubPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelMedium,
                color = palette.muted,
                letterSpacing = palette.labelSpacing * 1.6f
            )
            Text(
                text = stringResource(R.string.hub_hero_title),
                style = MaterialTheme.typography.headlineMedium,
                color = palette.onPanel,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.hub_hero_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted
            )
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (enabled) Color(0xFF35C77B) else palette.accent)
                )
                Text(
                    text = stringResource(if (enabled) R.string.status_active else R.string.status_ready),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.muted
                )
            }
        }
        IconButton(onClick = onSearch) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.hub_more_settings),
                tint = palette.onPanel
            )
        }
    }
}

@Composable
private fun HubSectionLabel(text: String) {
    val palette = LocalHubPalette.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = palette.muted,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = palette.labelSpacing * 1.5f,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
    )
}

@Composable
private fun HubPanel(content: @Composable ColumnScope.() -> Unit) {
    val palette = LocalHubPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(palette.corner),
        color = palette.panel,
        border = if (palette.dark) BorderStroke(1.dp, palette.hairline) else null,
        shadowElevation = if (palette.dark) 0.dp else 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun HubQuickPowerTile(
    modifier: Modifier,
    enabled: Boolean,
    canEnable: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val palette = LocalHubPalette.current
    Surface(
        modifier = modifier.heightIn(min = 104.dp),
        shape = RoundedCornerShape(palette.corner),
        color = palette.panel,
        border = if (palette.dark) BorderStroke(1.dp, palette.hairline) else null,
        shadowElevation = if (palette.dark) 0.dp else 1.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            TonalIconBadge(
                icon = Icons.Rounded.PowerSettingsNew,
                tint = palette.accent,
                containerColor = palette.accent.copy(alpha = 0.14f)
            )
            Text(
                text = stringResource(R.string.hub_quick_power),
                style = MaterialTheme.typography.titleSmall,
                color = palette.onPanel,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
            Switch(
                checked = enabled,
                enabled = canEnable || enabled,
                onCheckedChange = onToggle
            )
        }
    }
}

@Composable
private fun HubQuickTile(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    caption: String,
    onClick: () -> Unit
) {
    val palette = LocalHubPalette.current
    Surface(
        modifier = modifier
            .heightIn(min = 104.dp)
            .clip(RoundedCornerShape(palette.corner))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(palette.corner),
        color = palette.panel,
        border = if (palette.dark) BorderStroke(1.dp, palette.hairline) else null,
        shadowElevation = if (palette.dark) 0.dp else 1.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            TonalIconBadge(
                icon = icon,
                tint = palette.accent,
                containerColor = palette.accent.copy(alpha = 0.14f)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = palette.onPanel,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                MirroredChevron(tint = palette.muted, size = 16.dp)
            }
        }
    }
}

@Composable
private fun HubPriorityCard(
    icon: ImageVector,
    title: String,
    caption: String,
    onClick: () -> Unit
) {
    val palette = LocalHubPalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(palette.corner))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(palette.corner),
        color = palette.panel,
        border = if (palette.dark) BorderStroke(1.dp, palette.hairline) else null,
        shadowElevation = if (palette.dark) 0.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TonalIconBadge(
                icon = icon,
                tint = palette.accent,
                containerColor = palette.accent.copy(alpha = 0.14f),
                size = 40.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.onPanel,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            MirroredChevron(tint = palette.muted, size = 18.dp)
        }
    }
}

@Composable
private fun ColumnScope.HubRow(
    icon: ImageVector,
    labelRes: Int,
    target: FeatureDetailSection,
    onNavigateTo: (FeatureDetailSection) -> Unit,
    showDivider: Boolean = true
) {
    val palette = LocalHubPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable { onNavigateTo(target) }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.muted,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onPanel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        MirroredChevron(tint = palette.muted.copy(alpha = 0.7f), size = 18.dp)
    }
    if (showDivider) {
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 14.dp),
            thickness = 1.dp,
            color = palette.hairline
        )
    }
}
