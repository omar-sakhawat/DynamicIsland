/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dynamicisland.R
import com.dynamicisland.model.EventTitleRes
import com.dynamicisland.model.IslandEvent

/** Resource lookups for the events' user-facing names (tiles, pulse, search, lists). */
object EventTitles {
    fun shortResOf(event: IslandEvent): Int = EventTitleRes.shortResOf(event)

    fun labelResOf(event: IslandEvent): Int = EventTitleRes.labelResOf(event)

    fun groupResOf(group: String): Int = EventTitleRes.groupResOf(group)

    @Composable fun title(event: IslandEvent): String = stringResource(shortResOf(event))
    @Composable fun label(event: IslandEvent): String = stringResource(labelResOf(event))
    @Composable fun group(group: String): String = stringResource(groupResOf(group))
}
