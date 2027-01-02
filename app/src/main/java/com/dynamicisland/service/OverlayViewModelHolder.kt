/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.service

import com.dynamicisland.ui.IslandViewModel

/**
 * Shared slot for the [IslandViewModel] the service builds in onCreate, helpers and system callbacks can get here
 * before that or after it failed. Replaces the viewModelProvider / isViewModelReady lambda pair they were wired with
 */
internal class OverlayViewModelHolder {
    @Volatile
    private var model: IslandViewModel? = null

    val ready: Boolean get() = model != null

    fun set(viewModel: IslandViewModel) {
        model = viewModel
    }

    fun get(): IslandViewModel = checkNotNull(model) { "IslandViewModel is not created yet" }
}
