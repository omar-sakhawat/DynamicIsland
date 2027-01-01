/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Short haptic tick when a brand-new event card pulses onto the island.
 * Lives in `util` (not `ui`) so the service can fire it; strength follows the
 * user's [com.dynamicisland.model.HapticStrength] choice and per-event opt-outs
 * come from the settings' `noHapticEvents` set.
 */
object PulseHaptics {
    private const val TAG = "PulseHaptics"

    fun play(context: Context, strengthId: String) {
        runCatchingLogged(TAG, "pulse haptic failed") {
            val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                manager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return@runCatchingLogged
            val amplitude = when (strengthId) {
                "off" -> return@runCatchingLogged
                "light" -> 96
                "strong" -> 220
                else -> 150
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(24L, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(24L)
            }
        }
    }
}
