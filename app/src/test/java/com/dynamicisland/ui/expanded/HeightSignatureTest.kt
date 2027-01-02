/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui.expanded

import com.dynamicisland.model.IslandMode
import com.dynamicisland.model.IslandNotification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HeightSignatureTest {
    private fun card(mode: IslandMode, text: String) = IslandNotification(
        key = "k", packageName = "p", appName = "App", title = "Title", text = text, timeMillis = 0L, mode = mode
    )

    @Test
    fun liveCardHeightSignature() {
        for (mode in listOf(
            IslandMode.Timer, IslandMode.Stopwatch, IslandMode.ScreenRecording, IslandMode.AudioRecording,
            IslandMode.IncomingCall, IslandMode.Navigation, IslandMode.DownloadUpload
        )) {
            assertEquals(mode.name, notificationHeightSignature(card(mode, "00:01")), notificationHeightSignature(card(mode, "00:02")))
        }

        assertNotEquals(
            notificationHeightSignature(card(IslandMode.Notification, "short")),
            notificationHeightSignature(card(IslandMode.Notification, "a much longer message that wraps"))
        )
    }

    @Test
    fun onlyTheLiveModesAreListed() {
        assertTrue(liveCardTextDoesNotChangeHeight(IslandMode.Timer))
        assertFalse(liveCardTextDoesNotChangeHeight(IslandMode.Notification))
        assertFalse(liveCardTextDoesNotChangeHeight(IslandMode.Music))
        assertFalse(liveCardTextDoesNotChangeHeight(null))
    }
}
