/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dynamicisland.R
import com.dynamicisland.model.IslandEvent

/** Resource lookups for the events' user-facing names (tiles, pulse, search, lists). */
object EventTitles {
    fun shortResOf(event: IslandEvent): Int = when (event) {
        IslandEvent.PLUGGED_IN -> R.string.event_short_plugged_in
        IslandEvent.PLUGGED_OUT -> R.string.event_short_plugged_out
        IslandEvent.FULLY_CHARGED -> R.string.event_short_fully_charged
        IslandEvent.LOW_BATTERY -> R.string.event_short_low_battery
        IslandEvent.BATTERY_SAVER -> R.string.event_short_battery_saver
        IslandEvent.WIFI -> R.string.event_short_wifi
        IslandEvent.VPN -> R.string.event_short_vpn
        IslandEvent.WIFI_DISCONNECTED -> R.string.event_short_wifi_lost
        IslandEvent.VPN_DISCONNECTED -> R.string.event_short_vpn_lost
        IslandEvent.BLUETOOTH -> R.string.event_short_bluetooth
        IslandEvent.USB_CONNECTED -> R.string.event_short_usb_in
        IslandEvent.USB_DISCONNECTED -> R.string.event_short_usb_out
        IslandEvent.HEADPHONES_CONNECTED -> R.string.event_short_headphone_in
        IslandEvent.HEADPHONES_DISCONNECTED -> R.string.event_short_headphone_out
        IslandEvent.HOTSPOT -> R.string.event_short_hotspot
        IslandEvent.AIRPLANE_MODE -> R.string.event_short_airplane
        IslandEvent.RING -> R.string.event_short_ring
        IslandEvent.VIBRATE -> R.string.event_short_vibrate
        IslandEvent.SILENT -> R.string.event_short_silent
        IslandEvent.DND -> R.string.event_short_dnd
        IslandEvent.MODE -> R.string.event_short_mode
        IslandEvent.VOLUME -> R.string.event_short_volume
        IslandEvent.CALL -> R.string.event_short_calls
        IslandEvent.CALL_ENDED -> R.string.event_short_call_end
        IslandEvent.MUSIC -> R.string.event_short_music
        IslandEvent.NOTIFICATION -> R.string.event_short_notifications
        IslandEvent.NAVIGATION -> R.string.event_short_navigation
        IslandEvent.LIVE_ACTIVITY -> R.string.event_short_live
        IslandEvent.DOWNLOAD -> R.string.event_short_downloads
        IslandEvent.UPLOAD -> R.string.event_short_uploads
        IslandEvent.BACKUP -> R.string.event_short_backups
        IslandEvent.FILE_COPY_MOVE -> R.string.event_short_copy_move
        IslandEvent.FILE_DELETE -> R.string.event_short_delete
        IslandEvent.APP_INSTALL -> R.string.event_short_installs
        IslandEvent.FLASHLIGHT -> R.string.event_short_flashlight
        IslandEvent.SCREEN_RECORDING -> R.string.event_short_screen_rec
        IslandEvent.AUDIO_RECORDING -> R.string.event_short_audio_rec
        IslandEvent.TIMER -> R.string.event_short_timer
        IslandEvent.TIMER_FINISHED -> R.string.event_short_timer_done
        IslandEvent.STOPWATCH -> R.string.event_short_stopwatch
        IslandEvent.FACE_UNLOCK -> R.string.event_short_face_id
    }

    fun labelResOf(event: IslandEvent): Int = when (event) {
        IslandEvent.PLUGGED_IN -> R.string.event_label_plugged_in
        IslandEvent.PLUGGED_OUT -> R.string.event_label_plugged_out
        IslandEvent.FULLY_CHARGED -> R.string.event_label_fully_charged
        IslandEvent.LOW_BATTERY -> R.string.event_label_low_battery
        IslandEvent.BATTERY_SAVER -> R.string.event_label_battery_saver
        IslandEvent.WIFI -> R.string.event_label_wifi
        IslandEvent.VPN -> R.string.event_label_vpn
        IslandEvent.WIFI_DISCONNECTED -> R.string.event_label_wifi_disconnected
        IslandEvent.VPN_DISCONNECTED -> R.string.event_label_vpn_disconnected
        IslandEvent.BLUETOOTH -> R.string.event_label_bluetooth
        IslandEvent.USB_CONNECTED -> R.string.event_label_usb_connected
        IslandEvent.USB_DISCONNECTED -> R.string.event_label_usb_disconnected
        IslandEvent.HEADPHONES_CONNECTED -> R.string.event_label_headphones_connected
        IslandEvent.HEADPHONES_DISCONNECTED -> R.string.event_label_headphones_disconnected
        IslandEvent.HOTSPOT -> R.string.event_label_hotspot
        IslandEvent.AIRPLANE_MODE -> R.string.event_label_airplane_mode
        IslandEvent.RING -> R.string.event_label_ring
        IslandEvent.VIBRATE -> R.string.event_label_vibrate
        IslandEvent.SILENT -> R.string.event_label_silent
        IslandEvent.DND -> R.string.event_label_dnd
        IslandEvent.MODE -> R.string.event_label_mode
        IslandEvent.VOLUME -> R.string.event_label_volume
        IslandEvent.CALL -> R.string.event_label_call
        IslandEvent.CALL_ENDED -> R.string.event_label_call_ended
        IslandEvent.MUSIC -> R.string.event_label_music
        IslandEvent.NOTIFICATION -> R.string.event_label_notification
        IslandEvent.NAVIGATION -> R.string.event_label_navigation
        IslandEvent.LIVE_ACTIVITY -> R.string.event_label_live_activity
        IslandEvent.DOWNLOAD -> R.string.event_label_download
        IslandEvent.UPLOAD -> R.string.event_label_upload
        IslandEvent.BACKUP -> R.string.event_label_backup
        IslandEvent.FILE_COPY_MOVE -> R.string.event_label_file_copy_move
        IslandEvent.FILE_DELETE -> R.string.event_label_file_delete
        IslandEvent.APP_INSTALL -> R.string.event_label_app_install
        IslandEvent.FLASHLIGHT -> R.string.event_label_flashlight
        IslandEvent.SCREEN_RECORDING -> R.string.event_label_screen_recording
        IslandEvent.AUDIO_RECORDING -> R.string.event_label_audio_recording
        IslandEvent.TIMER -> R.string.event_label_timer
        IslandEvent.TIMER_FINISHED -> R.string.event_label_timer_finished
        IslandEvent.STOPWATCH -> R.string.event_label_stopwatch
        IslandEvent.FACE_UNLOCK -> R.string.event_label_face_unlock
    }

    fun groupResOf(group: String): Int = when (group) {
        "Power" -> R.string.event_group_power
        "Connectivity" -> R.string.event_group_connectivity
        "Modes" -> R.string.event_group_modes
        else -> R.string.event_group_activities
    }

    @Composable fun title(event: IslandEvent): String = stringResource(shortResOf(event))
    @Composable fun label(event: IslandEvent): String = stringResource(labelResOf(event))
    @Composable fun group(group: String): String = stringResource(groupResOf(group))
}

/**
 * Localized event short labels for non-composable code (the overlay pulse and service paths).
 * Initialised from the Application; falls back to the enum's English label before that, so unit
 * tests and early overlays keep working.
 */
object PulseTitles {
    @Volatile private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun shortLabel(event: IslandEvent?): String {
        val e = event ?: return ""
        val ctx = appContext ?: return e.shortLabel
        return runCatching { ctx.getString(EventTitles.shortResOf(e)) }.getOrDefault(e.shortLabel)
    }
}
