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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dynamicisland.R
import com.dynamicisland.data.LaunchableApp
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.data.SmartIslandSettingsRepository
import com.dynamicisland.data.AppShortcutProvider
import com.dynamicisland.ui.SettingsCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * When "only these apps pulse" is on (see the toggle above), this card lists the
 * apps whose notifications are allowed to reach the island.
 */
@Composable
fun NotifPulseOnlyAppsCard(
    settings: SmartIslandSettings,
    repository: SmartIslandSettingsRepository
) {
    if (!settings.notifPulseOnlyMode) return
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var picking by rememberSaveable { mutableStateOf(false) }
    val installed by produceState(initialValue = emptyList<LaunchableApp>(), context) {
        value = withContext(Dispatchers.IO) { AppShortcutProvider.installedApps(context) }
    }
    val labels = remember(installed) { installed.associate { it.packageName to it.label } }
    val selected = settings.notifPulseOnlyPackages

    SettingsCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.pulse_only_apps_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (selected.isEmpty()) {
                Text(
                    text = stringResource(R.string.pulse_only_apps_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                selected.sortedBy { (labels[it] ?: it).lowercase() }.forEach { pkg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = labels[pkg] ?: pkg,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            scope.launch { repository.setNotifPulseOnlyApp(pkg, false) }
                        }) {
                            Text(stringResource(R.string.exempt_remove))
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { picking = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.pulse_only_apps_pick))
            }
        }
    }

    if (picking) {
        var query by rememberSaveable { mutableStateOf("") }
        val shown = remember(installed, query) {
            if (query.isBlank()) installed
            else installed.filter {
                it.label.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
        }
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.pulse_only_apps_pick)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    androidx.compose.material3.OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                    ) {
                        items(shown.size) { index ->
                            val app = shown[index]
                            val checked = app.packageName in selected
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                androidx.compose.material3.Checkbox(
                                    checked = checked,
                                    onCheckedChange = { on ->
                                        scope.launch {
                                            repository.setNotifPulseOnlyApp(app.packageName, on)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { picking = false }) {
                    Text(stringResource(R.string.whatsnew_ok))
                }
            }
        )
    }
}
