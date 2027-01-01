/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.model.IslandMode
import com.dynamicisland.model.IslandNotification
import com.dynamicisland.ui.IslandCollapsedContent
import com.dynamicisland.ui.SmartIslandTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IslandOverlaySmokeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun collapsedPillRendersTheBatteryPercentage() {
        compose.setContent {
            SmartIslandTheme {
                IslandCollapsedContent(
                    mode = IslandMode.Battery,
                    notification = IslandNotification(
                        key = "t", packageName = "x", appName = "x",
                        title = "Charging", text = "49%", timeMillis = 0,
                        mode = IslandMode.Battery
                    ),
                    collapsedAlpha = 1f,
                    settings = SmartIslandSettings.Default
                )
            }
        }
        compose.onNodeWithText("49%").assertExists()
    }
}
