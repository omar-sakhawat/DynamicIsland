/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HelpCenter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Tour
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.ui.graphics.vector.ImageVector
import com.dynamicisland.R
import com.dynamicisland.ui.SettingsCard
import com.dynamicisland.ui.components.CollapsibleCard

private data class HelpTopic(val key: String, val questionRes: Int, val answerRes: Int)

private val HELP_TOPICS = listOf(
    HelpTopic("start", R.string.help_start_q, R.string.help_start_a),
    HelpTopic("perms", R.string.help_perms_q, R.string.help_perms_a),
    HelpTopic("noshow", R.string.help_noshow_q, R.string.help_noshow_a),
    HelpTopic("notifs", R.string.help_notifs_q, R.string.help_notifs_a),
    HelpTopic("move", R.string.help_move_q, R.string.help_move_a),
    HelpTopic("cutout", R.string.help_cutout_q, R.string.help_cutout_a),
    HelpTopic("battery", R.string.help_battery_q, R.string.help_battery_a),
    HelpTopic("shizuku", R.string.help_shizuku_q, R.string.help_shizuku_a),
    HelpTopic("gestures", R.string.help_gestures_q, R.string.help_gestures_a),
    HelpTopic("crash", R.string.help_crash_q, R.string.help_crash_a),
    HelpTopic("privacy", R.string.help_privacy_q, R.string.help_privacy_a),
    HelpTopic("update", R.string.help_update_q, R.string.help_update_a),
    HelpTopic("more", R.string.help_more_q, R.string.help_more_a)
)

/** The Help screen: short answers for a fresh install, grouped as openable questions. */
@Composable
fun HelpSection(
    onOpenGestures: () -> Unit,
    onOpenPermissions: () -> Unit,
    onShareReport: () -> Unit = {},
    onShowWhatsNew: () -> Unit = {},
    onReplayTour: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SettingsCard {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HelpCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = stringResource(R.string.help_intro_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = stringResource(R.string.help_intro_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        SettingsCard {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.help_tools_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HelpToolRow(
                    icon = Icons.Rounded.Description,
                    title = stringResource(R.string.help_share_report),
                    desc = stringResource(R.string.help_share_report_desc),
                    onClick = onShareReport
                )
                HelpToolRow(
                    icon = Icons.Rounded.NewReleases,
                    title = stringResource(R.string.help_whats_new),
                    desc = stringResource(R.string.help_whats_new_desc),
                    onClick = onShowWhatsNew
                )
                HelpToolRow(
                    icon = Icons.Rounded.Tour,
                    title = stringResource(R.string.help_replay_tour),
                    desc = stringResource(R.string.help_replay_tour_desc),
                    onClick = onReplayTour
                )
            }
        }
        HELP_TOPICS.forEachIndexed { index, topic ->
            CollapsibleCard(
                title = stringResource(topic.questionRes),
                stateKey = "help_${topic.key}",
                initiallyExpanded = index == 0,
                framed = false
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Text(
                        text = stringResource(topic.answerRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    when (topic.key) {
                        "gestures" -> {
                            Spacer(Modifier.size(8.dp))
                            Text(
                                text = stringResource(R.string.detail_title_gestures_guide),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenGestures)
                                    .padding(4.dp)
                            )
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}

/** Compact card on the Home tab that opens the Help screen. */
@Composable
fun HelpEntryCard(onOpen: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.HelpCenter,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.help_entry_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.help_entry_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = stringResource(R.string.gesture_btn_next),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(2.dp))
        }
    }
}

@Composable
private fun HelpToolRow(
    icon: ImageVector,
    title: String,
    desc: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}
