/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dynamicisland.R
import com.dynamicisland.ui.SettingsCard
import com.dynamicisland.ui.components.CardTitleBlock
import com.dynamicisland.util.ServiceHealth
import kotlinx.coroutines.delay

/**
 * Service health card for Diagnostics: the overlay service beats every 30 seconds;
 * a stale beat means an OEM task killer (or a crash) took the island down.
 */
@Composable
fun IslandHealthCard() {
    val sinceBeat by produceState(initialValue = -1L) {
        while (true) {
            value = ServiceHealth.secondsSinceBeat()
            delay(2000)
        }
    }
    val uptime = remember(ServiceHealth.startedAtElapsedMs) { ServiceHealth.uptimeSeconds() }
    SettingsCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CardTitleBlock(
                title = stringResource(R.string.health_title),
                description = stringResource(R.string.health_desc)
            )
            val statusText = when {
                sinceBeat < 0L -> stringResource(R.string.health_no_service)
                sinceBeat <= 60L -> stringResource(R.string.health_alive, sinceBeat)
                else -> stringResource(R.string.health_stale, sinceBeat)
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = when {
                    sinceBeat in 0L..60L -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.error
                }
            )
            if (uptime >= 0L) {
                Text(
                    text = stringResource(R.string.health_uptime, uptime / 60, uptime % 60),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = stringResource(R.string.health_recover_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
