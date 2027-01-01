/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui.sections

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import com.dynamicisland.R
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.data.SmartIslandSettingsRepository
import com.dynamicisland.ui.SettingsCard
import com.dynamicisland.ui.showToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException

/**
 * Theme share: exports the look (colours, shape, theme mode) to a small JSON file and
 * imports one back — the same look on another phone in two taps.
 */
@Composable
fun ThemeExportImportCard(
    settings: SmartIslandSettings,
    repository: SmartIslandSettingsRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(themeJson(settings).toByteArray())
                        }
                    }.onSuccess { context.showToast(context.getString(R.string.theme_toast_exported)) }
                        .onFailure { context.showToast(context.getString(R.string.theme_toast_failed)) }
                }
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            input.readBytes().toString(Charsets.UTF_8)
                        }
                    }.getOrNull()
                }
                if (text != null) {
                    runCatching { applyThemeJson(text, repository) }
                        .onSuccess { context.showToast(context.getString(R.string.theme_toast_imported)) }
                        .onFailure { context.showToast(context.getString(R.string.theme_toast_failed)) }
                } else {
                    context.showToast(context.getString(R.string.theme_toast_failed))
                }
            }
        }
    }

    SettingsCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.theme_share_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.theme_share_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { exportLauncher.launch("smartisland-theme.json") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.theme_share_export))
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.theme_share_import))
                }
            }
        }
    }
}

private fun themeJson(settings: SmartIslandSettings): String {
    val obj = JSONObject()
    obj.put("kind", "smartisland-theme")
    obj.put("themeMode", settings.themeMode)
    obj.put("accentColor", settings.accentColor)
    obj.put("liquidGlassTheme", settings.liquidGlassTheme)
    obj.put("materialYou", settings.materialYou)
    obj.put("expandedTheme", settings.expandedTheme)
    obj.put("oledBlack", settings.oledBlack)
    obj.put("pillColor", settings.pillColor)
    obj.put("opacity", settings.opacity.toDouble())
    obj.put("cornerRadius", settings.cornerRadius.toDouble())
    obj.put("batteryColor", settings.batteryColor)
    obj.put("islandFont", settings.islandFont)
    return obj.toString(2)
}

private suspend fun applyThemeJson(text: String, repository: SmartIslandSettingsRepository) {
    val obj = JSONObject(text)
    if (obj.optString("kind") != "smartisland-theme") return
    repository.setThemeMode(obj.optString("themeMode", "system"))
    repository.setAccentColor(obj.optLong("accentColor", 0xFF2563EBL))
    repository.setLiquidGlassTheme(obj.optBoolean("liquidGlassTheme", false))
    repository.setMaterialYou(obj.optBoolean("materialYou", false))
    repository.setExpandedTheme(obj.optString("expandedTheme"))
    repository.setOledBlack(obj.optBoolean("oledBlack", false))
    repository.setPillColor(obj.optLong("pillColor", 0xFF000000L))
    repository.setOpacity(obj.optDouble("opacity", 1.0).toFloat())
    repository.setCornerRadius(obj.optDouble("cornerRadius", 22.0).toFloat())
    repository.setBatteryColor(obj.optLong("batteryColor", 0xFF10B981L))
    repository.setIslandFont(obj.optString("islandFont"))
}
