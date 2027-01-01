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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dynamicisland.R
import com.dynamicisland.data.SmartIslandSettingsRepository
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.util.PersianDigits
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Quiet hours: the island's events stand down between the start and end times
 * (minutes of day, midnight-wrapping windows welcome). Calls can be exempt.
 */
@Composable
fun QuietHoursCard(
    settings: SmartIslandSettings,
    repository: SmartIslandSettingsRepository
) {
    val scope = rememberCoroutineScope()
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.quiet_hours_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.quiet_hours_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SwitchRow(
                label = stringResource(R.string.quiet_hours_enabled),
                checked = settings.quietHoursEnabled,
                onChecked = { scope.launch { repository.setQuietHoursEnabled(it) } }
            )
            if (settings.quietHoursEnabled) {
                QuietTimeSlider(
                    label = stringResource(R.string.quiet_hours_start),
                    valueMin = settings.quietStartMin,
                    persian = settings.persianDigits,
                    onCommit = { scope.launch { repository.setQuietStartMin(it) } }
                )
                QuietTimeSlider(
                    label = stringResource(R.string.quiet_hours_end),
                    valueMin = settings.quietEndMin,
                    persian = settings.persianDigits,
                    onCommit = { scope.launch { repository.setQuietEndMin(it) } }
                )
                SwitchRow(
                    label = stringResource(R.string.quiet_hours_keep_calls),
                    checked = settings.quietHoursKeepCalls,
                    onChecked = { scope.launch { repository.setQuietHoursKeepCalls(it) } }
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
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

@Composable
private fun QuietTimeSlider(
    label: String,
    valueMin: Int,
    persian: Boolean,
    onCommit: (Int) -> Unit
) {
    var draft by remember(valueMin) { mutableFloatStateOf(valueMin.toFloat()) }
    val rounded = draft.roundToInt()
    val timeText = String.format(Locale.US, "%02d:%02d", rounded / 60, rounded % 60)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (persian) PersianDigits.convert(timeText) else timeText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = draft,
            onValueChange = { draft = (it.roundToInt() / 15 * 15).toFloat() },
            valueRange = 0f..1439f,
            onValueChangeFinished = { onCommit(draft.roundToInt()) }
        )
    }
}
