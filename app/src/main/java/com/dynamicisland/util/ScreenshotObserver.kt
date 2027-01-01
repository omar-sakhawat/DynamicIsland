/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.util

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.dynamicisland.data.INotificationRepository
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.model.IslandMode
import com.dynamicisland.model.IslandNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Pulses a small "Screenshot" card when the user takes a screenshot.
 *
 * Two signals, both debounced:
 *  1. `MediaStore` observer on images — the screenshot file lands there (works when
 *     the media permission is granted on this Android version);
 *  2. the accessibility service reports SystemUI screenshot windows on Android 12+,
 *     which [fireFromAccessibility] forwards (no permission needed).
 *
 * The fresh-latest-image check keeps downloads and camera shots out of the pulse.
 */
class ScreenshotObserver(
    private val context: Context,
    private val scope: CoroutineScope,
    private val repository: INotificationRepository,
    private val settings: () -> SmartIslandSettings
) : ContentObserver(Handler(Looper.getMainLooper())) {

    companion object {
        private const val TAG = "ScreenshotObserver"
        private const val KEY = "screenshot_flash"
        private const val WINDOW_MS = 8_000L
        @Volatile private var lastFiredAt = 0L
    }

    private var registered = false

    fun register() {
        if (registered) return
        runCatchingLogged(TAG, "register failed") {
            context.contentResolver.registerContentObserver(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, this
            )
            registered = true
        }
    }

    fun unregister() {
        if (!registered) return
        runCatchingLogged(TAG, "unregister failed") {
            context.contentResolver.unregisterContentObserver(this)
            registered = false
        }
    }

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        if (!settings().screenshotEventEnabled) return
        if (uri == null || uri.authority != MediaStore.AUTHORITY) return
        scope.launch(Dispatchers.IO) { checkLatestImage() }
    }

    /** Queries the newest image; pulses only when it is a fresh screenshot file. */
    private suspend fun checkLatestImage() {
        val now = System.currentTimeMillis()
        if (now - lastFiredAt < WINDOW_MS) return
        runCatchingLogged(TAG, "screenshot lookup failed") {
            val projection = arrayOf(
                MediaStore.Images.ImageColumns._ID,
                MediaStore.Images.ImageColumns.DATE_ADDED,
                MediaStore.Images.ImageColumns.RELATIVE_PATH
            )
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                MediaStore.Images.ImageColumns.DATE_ADDED + " DESC"
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val dateAddedMs = cursor.getLong(1) * 1000L
                    val path = runCatching { cursor.getString(2) }.getOrNull() ?: ""
                    val isFresh = now - dateAddedMs in 0..WINDOW_MS
                    val isScreenshot = path.contains("screenshot", ignoreCase = true) ||
                        path.contains("screencast", ignoreCase = true)
                    if (isFresh && isScreenshot) {
                        lastFiredAt = now
                        postCard()
                    }
                }
            }
        }
    }

    /** Accessibility path: a SystemUI screenshot window appeared. */
    fun fireFromAccessibility() {
        if (!settings().screenshotEventEnabled) return
        val now = System.currentTimeMillis()
        if (now - lastFiredAt < WINDOW_MS) return
        lastFiredAt = now
        postCard()
    }

    private fun postCard() {
        repository.postNotification(
            IslandNotification(
                key = KEY,
                packageName = context.packageName,
                appName = context.getString(com.dynamicisland.R.string.screenshot_app_label),
                title = context.getString(com.dynamicisland.R.string.screenshot_card_title),
                text = "",
                timeMillis = System.currentTimeMillis(),
                mode = IslandMode.Notification
            ),
            false
        )
    }
}
