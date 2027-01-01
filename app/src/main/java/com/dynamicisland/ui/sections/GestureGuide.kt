/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dynamicisland.R
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.model.SwipeAction
import com.dynamicisland.ui.SettingsCard
import com.dynamicisland.ui.components.CollapsibleCard
import com.dynamicisland.ui.glass.Card

private data class GestureLine(val icon: ImageVector, val gesture: String, val result: String)

private data class GestureGroup(val title: String, val note: String?, val lines: List<GestureLine>)

@Composable
private fun actionText(id: String, default: SwipeAction, enabled: Boolean): String =
    if (!enabled) stringResource(R.string.gesture_action_off) else getSwipeActionTitle(SwipeAction.fromId(id, default))

@Composable
private fun gestureGroups(settings: SmartIslandSettings): List<GestureGroup> {
    val pill = settings.enablePillSwipeActions
    val card = settings.enableSwipeActions
    val longPress = SwipeAction.fromId(settings.longPressAction, SwipeAction.TogglePill)
    val longPressTitle = getSwipeActionTitle(longPress)
    val longPressText = if (settings.enableAppShortcuts) {
        stringResource(R.string.g_longpress_shortcuts_r, longPressTitle)
    } else {
        stringResource(R.string.g_longpress_plain_r, longPressTitle)
    }
    return listOf(
        GestureGroup(
            title = stringResource(R.string.gesture_group_small_pill),
            note = stringResource(R.string.g_pill_note),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_pill_tap_icon_g), stringResource(R.string.g_pill_tap_icon_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_pill_tap_mid_g), stringResource(R.string.g_pill_tap_mid_r)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.g_swipe_left_g), actionText(settings.pillSwipeLeftAction, SwipeAction.PreviousNotification, pill)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.g_swipe_right_g), actionText(settings.pillSwipeRightAction, SwipeAction.NextNotification, pill)),
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.g_swipe_up_g), actionText(settings.pillSwipeUpAction, SwipeAction.DismissCurrent, pill)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_press_hold_g), longPressText),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_group_camera_hole),
            note = stringResource(R.string.g_cam_note),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_cam_tap_g), stringResource(R.string.g_cam_tap_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_cam_hold_g), stringResource(R.string.g_cam_hold_r, longPressTitle)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_cam_mid_g), stringResource(R.string.g_cam_mid_r, longPressTitle)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_group_bubbles),
            note = stringResource(R.string.g_bub_note),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_bub_2_g), stringResource(R.string.g_bub_2_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_bub_2list_g), stringResource(R.string.g_bub_2list_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_bub_3_g), stringResource(R.string.g_bub_2_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_bub_land_g), stringResource(R.string.g_bub_land_r)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_group_idle_circle),
            note = stringResource(R.string.g_idle_note),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_tap_g), stringResource(R.string.g_idle_tap_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_press_hold_g), stringResource(R.string.g_idle_hold_r, longPressTitle)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_group_idle_widgets),
            note = stringResource(R.string.g_wdg_note),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_wdg_icon_g), stringResource(R.string.g_wdg_icon_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_wdg_mid_g), stringResource(R.string.g_wdg_mid_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_wdg_out_g), stringResource(R.string.g_wdg_out_r)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.g_wdg_swipe_g), stringResource(R.string.g_wdg_swipe_r)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_group_hidden_pill),
            note = stringResource(R.string.g_hid_note),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_hid_tap_g), stringResource(R.string.g_hid_tap_r)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_group_expanded_card),
            note = stringResource(R.string.g_exp_note),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_exp_tap_g), stringResource(R.string.g_exp_tap_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_exp_mid_g), stringResource(R.string.g_exp_mid_r, longPressTitle)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_exp_out_g), stringResource(R.string.g_exp_out_r)),
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.g_swipe_up_g),
                    stringResource(R.string.g_exp_swipe_up_r, actionText(settings.swipeUpAction, SwipeAction.DismissCurrent, card))),
                GestureLine(Icons.Rounded.DeleteSweep, stringResource(R.string.g_exp_hold_swipe_g),
                    stringResource(R.string.g_exp_hold_swipe_r, actionText(settings.swipeHoldUpAction, SwipeAction.DismissAll, card))),
                GestureLine(Icons.Rounded.ArrowDownward, stringResource(R.string.g_swipe_down_g), stringResource(R.string.g_exp_swipe_down_r)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.g_swipe_left_g), actionText(settings.swipeLeftAction, SwipeAction.None, card)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.g_swipe_right_g), actionText(settings.swipeRightAction, SwipeAction.None, card)),
                GestureLine(Icons.Rounded.ArrowDownward, stringResource(R.string.g_exp_pull_g), stringResource(R.string.g_exp_pull_r)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_group_long_messages),
            note = stringResource(R.string.g_read_note),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_read_arrow_g), stringResource(R.string.g_read_arrow_r)),
                GestureLine(Icons.Rounded.ArrowDownward, stringResource(R.string.g_swipe_down_g), stringResource(R.string.g_read_down_r)),
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.g_swipe_up_g), stringResource(R.string.g_read_up_r)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.g_read_lr_g), stringResource(R.string.g_read_lr_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_read_photo_g), stringResource(R.string.g_read_photo_r)),
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.g_read_scroll_g), stringResource(R.string.g_read_scroll_r)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_group_multi_cards),
            note = stringResource(R.string.g_multi_note),
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_multi_row_g), stringResource(R.string.g_multi_row_r)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.g_multi_drag_g), stringResource(R.string.g_multi_drag_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_multi_close_g), stringResource(R.string.g_multi_close_r)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_group_quick_launch),
            note = stringResource(R.string.g_ql_note),
            lines = listOf(
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.g_ql_ud_g), stringResource(R.string.g_ql_ud_r)),
                GestureLine(Icons.Rounded.Swipe, stringResource(R.string.g_swipe_left_g), stringResource(R.string.g_ql_lr_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_ql_tap_g), stringResource(R.string.g_ql_tap_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_ql_hold_g), stringResource(R.string.g_ql_hold_r)),
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_ql_out_g), stringResource(R.string.g_ql_out_r)),
            )
        ),
        GestureGroup(
            title = stringResource(R.string.gesture_group_utilities),
            note = null,
            lines = listOf(
                GestureLine(Icons.Rounded.TouchApp, stringResource(R.string.g_util_tap_g), stringResource(R.string.g_util_tap_r)),
                GestureLine(Icons.Rounded.ArrowUpward, stringResource(R.string.g_util_edge_g), stringResource(R.string.g_util_edge_r)),
            )
        ),
    )
}


/** Full list of gestures, grouped by where they happen. */
@Composable
fun GestureReferenceCard(settings: SmartIslandSettings) {
    val groups = gestureGroups(settings)
    SettingsCard {
        Column(modifier = Modifier.padding(top = 16.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconBadge(Icons.Rounded.Gesture, size = 38)
                Column {
                    Text(
                        text = stringResource(R.string.gesture_ref_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.gesture_ref_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            groups.forEachIndexed { index, group ->
                SettingsDivider(0.25f)
                CollapsibleCard(
                    title = group.title,
                    stateKey = "gesture_ref_group_$index",
                    summary = stringResource(R.string.gesture_ref_group_count, group.lines.size),
                    initiallyExpanded = index == 0,
                    framed = false
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        group.note?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        group.lines.forEach { line ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IconBadge(line.icon, size = 30)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = line.gesture,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = line.result,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IconBadge(icon: ImageVector, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size((size * 0.55f).dp))
    }
}

// The tour for new users: a few steps, 1 idea each

private data class TourStep(val icon: ImageVector, val title: String, val points: List<String>, val tip: String)

@Composable
private fun tourSteps(settings: SmartIslandSettings): List<TourStep> {
    val left = getSwipeActionTitle(SwipeAction.fromId(settings.pillSwipeLeftAction, SwipeAction.PreviousNotification))
    val right = getSwipeActionTitle(SwipeAction.fromId(settings.pillSwipeRightAction, SwipeAction.NextNotification))
    val up = getSwipeActionTitle(SwipeAction.fromId(settings.pillSwipeUpAction, SwipeAction.DismissCurrent))
    val cardUp = getSwipeActionTitle(SwipeAction.fromId(settings.swipeUpAction, SwipeAction.DismissCurrent))
    val cardHold = getSwipeActionTitle(SwipeAction.fromId(settings.swipeHoldUpAction, SwipeAction.DismissAll))
    return listOf(
        TourStep(
            Icons.Rounded.Gesture, stringResource(R.string.tour_1_title),
            listOf(
                stringResource(R.string.tour_1_p1),
                stringResource(R.string.tour_1_p2),
                stringResource(R.string.tour_1_p3),
            ),
            stringResource(R.string.tour_1_tip)
        ),
        TourStep(
            Icons.Rounded.TouchApp, stringResource(R.string.tour_2_title),
            listOf(
                stringResource(R.string.tour_2_p1),
                stringResource(R.string.tour_2_p2),
                stringResource(R.string.tour_2_p3),
                stringResource(R.string.tour_2_p4),
                stringResource(R.string.tour_2_p5),
            ),
            stringResource(R.string.tour_2_tip)
        ),
        TourStep(
            Icons.Rounded.Swipe, stringResource(R.string.tour_3_title),
            listOf(
                stringResource(R.string.tour_3_p1, left),
                stringResource(R.string.tour_3_p2, right),
                stringResource(R.string.tour_3_p3, up),
            ),
            stringResource(R.string.tour_3_tip)
        ),
        TourStep(
            Icons.Rounded.TouchApp, stringResource(R.string.tour_4_title),
            listOf(
                if (settings.enableAppShortcuts) stringResource(R.string.tour_4_p1_shortcuts)
                else stringResource(R.string.tour_4_p1_hide),
                stringResource(R.string.tour_4_p2),
                stringResource(R.string.tour_4_p3),
            ),
            stringResource(R.string.tour_4_tip)
        ),
        TourStep(
            Icons.Rounded.ArrowUpward, stringResource(R.string.tour_5_title),
            listOf(
                stringResource(R.string.tour_5_p1, cardUp),
                stringResource(R.string.tour_5_p2, cardHold),
                stringResource(R.string.tour_5_p3),
                stringResource(R.string.tour_5_p4),
            ),
            stringResource(R.string.tour_5_tip)
        ),
        TourStep(
            Icons.Rounded.Apps, stringResource(R.string.tour_6_title),
            listOf(
                stringResource(R.string.tour_6_p1),
                stringResource(R.string.tour_6_p2),
                stringResource(R.string.tour_6_p3),
                stringResource(R.string.tour_6_p4),
            ),
            stringResource(R.string.tour_6_tip)
        ),
        TourStep(
            Icons.Rounded.Tune, stringResource(R.string.tour_7_title),
            listOf(
                stringResource(R.string.tour_7_p1),
                stringResource(R.string.tour_7_p2),
                stringResource(R.string.tour_7_p3),
            ),
            stringResource(R.string.tour_7_tip)
        ),
    )
}


@Composable
fun NewUserTour(settings: SmartIslandSettings, onFinish: () -> Unit) {
    val steps = tourSteps(settings)
    var index by rememberSaveable { mutableIntStateOf(0) }
    val step = steps[index.coerceIn(0, steps.lastIndex)]
    val last = index >= steps.lastIndex
    Dialog(onDismissRequest = onFinish, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(12.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.gesture_step_counter, index + 1, steps.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!last) TextButton(onClick = onFinish) { Text(stringResource(R.string.gesture_btn_skip)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    steps.indices.forEach { i ->
                        Box(
                            Modifier
                                .height(4.dp)
                                .weight(1f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (i <= index) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconBadge(step.icon, size = 48)
                    Text(step.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    step.points.forEach { point ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .padding(top = 7.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(point, style = MaterialTheme.typography.bodyMedium, lineHeight = 20.sp,
                                modifier = Modifier.weight(1f))
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(step.tip, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (index > 0) {
                        TextButton(onClick = { index -= 1 }) { Text(stringResource(R.string.gesture_btn_back)) }
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { if (last) onFinish() else index += 1 }, shape = RoundedCornerShape(14.dp)) {
                        Text(if (last) stringResource(R.string.btn_done) else stringResource(R.string.gesture_btn_next), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** Card at the top of the Gestures screen that opens the tour. */
@Composable
fun NewUserTourCard(onStart: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onStart),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadge(Icons.Rounded.Lightbulb, size = 40)
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.gesture_new_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    stringResource(R.string.gesture_new_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(stringResource(R.string.btn_start), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}
