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
    fun noRootTabIsHidden() {
        StudioTab.entries.forEach { tab ->
            assertEquals(tab, tab.visibleTab(showDemoSection = false))
            assertEquals(tab, tab.visibleTab(showDemoSection = true))
        }
        assertEquals(4, StudioTab.entries.size)
    }

    @Test
    fun demoIsOnlySearchableWhenEnabled() {
        val stringFor = { id: Int -> "string-$id" }
        val demoTarget = SearchTarget.Detail(FeatureDetailSection.Demo)

        assertFalse(
            buildSettingsSearchIndex(showDemoSection = false, str = stringFor)
                .any { it.target == demoTarget }
        )
        assertTrue(
            buildSettingsSearchIndex(showDemoSection = true, str = stringFor)
                .any { it.target == demoTarget }
        )
    }
}
