/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dynamicisland.R
import com.dynamicisland.ui.StudioTab

/**
 * 1.0.21: the bottom tab bar is gone. Three hubs live in a compact top switcher,
 * which is the same architecture in both the light and the dark world.
 * Demo and the long tail of pages are reachable from the Home hub's "Everything else".
 */
@Composable
internal fun HubTopNavigation(
    selectedTab: StudioTab,
    onTabSelected: (StudioTab) -> Unit
) {
    val palette = LocalHubPalette.current
    val items = listOf(
        StudioTab.Studio to R.string.hub_segment_home,
        StudioTab.Position to R.string.hub_segment_island,
        StudioTab.Settings to R.string.hub_segment_system
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (tab, labelRes) ->
                val selected = selectedTab == tab || (selectedTab == StudioTab.Demo && tab == StudioTab.Studio)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTabSelected(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) palette.onPanel else palette.muted,
                            letterSpacing = palette.labelSpacing
                        )
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .width(26.dp)
                                    .height(2.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
    }
}
