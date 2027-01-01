/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * 1.0.10: M3 Expressive motion — top-level cards rise in with a springy stagger when a page
 * appears, so every tab reads as one choreographed cascade instead of a static wall of cards.
 */

/**
 * Staggered springy entrance for a top-level card. The card starts invisible, slightly low and
 * a touch small, then springs up after [index] * 45 ms. Replays whenever the surrounding
 * composable leaves and re-enters composition (tab switch), giving each tab its own cascade.
 */
@Composable
internal fun Modifier.springEntrance(index: Int): Modifier {
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        delay(index.coerceAtMost(7) * 45L)
        target = 1f
    }
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 380f),
        label = "expressiveEntrance"
    )
    return graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * 40.dp.toPx()
        val scale = 0.96f + 0.04f * progress
        scaleX = scale
        scaleY = scale
    }
}
