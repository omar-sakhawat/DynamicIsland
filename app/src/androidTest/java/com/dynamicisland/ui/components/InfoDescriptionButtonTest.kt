/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dynamicisland.ui.sections.ToggleRowItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicInteger

@RunWith(AndroidJUnit4::class)
class InfoDescriptionButtonTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun tappingInfoShowsDescriptionAndCloseDismissesIt() {
        compose.setContent {
            MaterialTheme {
                InfoDescriptionButton(
                    title = "Colors",
                    description = "Choose how Dynamic Island looks."
                )
            }
        }

        compose.onNodeWithContentDescription("More information about Colors").performClick()
        compose.onNodeWithText("Colors").assertExists()
        compose.onNodeWithText("Choose how Dynamic Island looks.").assertExists()
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithText("Choose how Dynamic Island looks.").assertDoesNotExist()
    }

    @Test
    fun toggleRowMovesItsDescriptionBehindTheInfoButton() {
        val toggleCount = AtomicInteger()
        compose.setContent {
            MaterialTheme {
                ToggleRowItem(
                    title = "Show notifications",
                    subtitle = "Display new alerts in Dynamic Island.",
                    icon = Icons.Rounded.Notifications,
                    checked = true,
                    onCheckedChange = { toggleCount.incrementAndGet() }
                )
            }
        }

        compose.onNodeWithText("Display new alerts in Dynamic Island.").assertDoesNotExist()
        compose.onNodeWithContentDescription("More information about Show notifications").performClick()
        assertEquals(0, toggleCount.get())
        compose.onNodeWithText("Display new alerts in Dynamic Island.").assertExists()
    }

    @Test
    fun clickableRowMovesItsSubtitleBehindTheInfoButton() {
        val clickCount = AtomicInteger()
        compose.setContent {
            MaterialTheme {
                ClickableRowItem(
                    label = "App shortcuts",
                    subtitle = "Open pinned apps from Dynamic Island.",
                    icon = Icons.Rounded.Apps,
                    onClick = { clickCount.incrementAndGet() }
                )
            }
        }

        compose.onNodeWithText("Open pinned apps from Dynamic Island.").assertDoesNotExist()
        compose.onNodeWithContentDescription("More information about App shortcuts").performClick()
        assertEquals(0, clickCount.get())
        compose.onNodeWithText("Open pinned apps from Dynamic Island.").assertExists()
    }
}
