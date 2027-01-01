/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dynamicisland.R
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.data.SmartIslandSettingsRepository
import com.dynamicisland.ui.SettingsCard
import com.dynamicisland.ui.glass.Switch
import kotlinx.coroutines.launch

/**
 * iOS and One UI look presets for the island:
 *  - the iOS-style charging halo (soft green glow while charging);
 *  - the One UI-style edge flash when a new card arrives;
 *  - corner presets: iOS = fully rounded pill, One UI = soft rounded rectangle.
 */
@Composable
fun IosOneUiStyleCard(
    settings: SmartIslandSettings,
    repository: SmartIslandSettingsRepository
) {
    val scope = rememberCoroutineScope()
    SettingsCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.ios_oneui_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            StyleRow(
                label = stringResource(R.string.ios_charging_glow),
                checked = settings.iosChargingGlow,
                onChecked = { scope.launch { repository.setIosChargingGlow(it) } }
            )
            StyleRow(
                label = stringResource(R.string.oneui_edge_glow),
                checked = settings.edgeGlowPulse,
                onChecked = { scope.launch { repository.setEdgeGlowPulse(it) } }
            )
            Text(
                text = stringResource(R.string.ios_oneui_corners),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.cornerRadius >= settings.height / 2f - 1f,
                    onClick = {
                        scope.launch { repository.setCornerRadius(settings.height / 2f) }
                    },
                    label = { Text(stringResource(R.string.ios_corner_preset)) }
                )
                FilterChip(
                    selected = settings.cornerRadius < settings.height / 2f - 1f &&
                        settings.cornerRadius <= 16f,
                    onClick = { scope.launch { repository.setCornerRadius(14f) } },
                    label = { Text(stringResource(R.string.oneui_corner_preset)) }
                )
            }
        }
    }
}

@Composable
private fun StyleRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}
