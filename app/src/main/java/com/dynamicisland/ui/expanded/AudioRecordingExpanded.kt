/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui.expanded

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.model.IslandNotification

/** Mic glyph, timer and the recorder's own Pause / Resume and Stop buttons. */
@Composable
fun AudioRecordingExpanded(
    notification: IslandNotification?,
    bottomPadding: Dp,
    onCollapse: () -> Unit,
    settings: SmartIslandSettings = SmartIslandSettings.Default
) {
    RecorderCard(
        notification = notification,
        bottomPadding = bottomPadding,
        onCollapse = onCollapse,
        accent = Color(settings.screenRecordingColor),
        defaultTitle = "Audio recording",
        statusLabel = "Audio recording",
        leadingIcon = Icons.Rounded.Mic
    )
}
