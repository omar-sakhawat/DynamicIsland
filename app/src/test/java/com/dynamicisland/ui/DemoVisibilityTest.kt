/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui

import com.dynamicisland.ui.search.SearchTarget
import com.dynamicisland.ui.search.buildSettingsSearchIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoVisibilityTest {
    @Test
    fun hiddenDemoTabFallsBackToStudio() {
        assertEquals(StudioTab.Studio, StudioTab.Demo.visibleTab(showDemoSection = false))
        assertEquals(StudioTab.Demo, StudioTab.Demo.visibleTab(showDemoSection = true))
        assertEquals(StudioTab.Position, StudioTab.Position.visibleTab(showDemoSection = false))
    }

    @Test
    fun demoIsOnlySearchableWhenEnabled() {
        val stringFor = { id: Int -> "string-$id" }

        assertFalse(
            buildSettingsSearchIndex(showDemoSection = false, str = stringFor)
                .any { it.target == SearchTarget.Tab(StudioTab.Demo) }
        )
        assertTrue(
            buildSettingsSearchIndex(showDemoSection = true, str = stringFor)
                .any { it.target == SearchTarget.Tab(StudioTab.Demo) }
        )
    }
}
