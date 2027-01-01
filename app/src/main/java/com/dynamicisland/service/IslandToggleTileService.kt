/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.service

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.dynamicisland.data.SmartIslandSettingsRepository
import com.dynamicisland.util.AppLogRecorder
import com.dynamicisland.util.runCatchingLogged
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Quick Settings tile that switches the whole island on or off — the same master
 * power the app's own home screen card uses. One tap from any screen, no app open.
 */
@AndroidEntryPoint
class IslandToggleTileService : TileService() {

    @Inject lateinit var repository: SmartIslandSettingsRepository

    private val exceptionHandler = CoroutineExceptionHandler { _, error ->
        AppLogRecorder.e(TAG, "island tile coroutine failure", error)
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate + exceptionHandler)
    private var syncJob: Job? = null

    override fun onTileAdded() {
        super.onTileAdded()
        scope.launch {
            runCatchingLogged(TAG, "island tile initial render failed") {
                render(repository.settings.first().enabled)
            }
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        syncJob?.cancel()
        syncJob = scope.launch {
            runCatchingLogged(TAG, "island tile sync failed") {
                repository.settings
                    .map { it.enabled }
                    .distinctUntilChanged()
                    .collectLatest { enabled -> render(enabled) }
            }
        }
    }

    override fun onStopListening() {
        syncJob?.cancel()
        syncJob = null
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        if (isSecure && isLocked) unlockAndRun { toggle() } else toggle()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun toggle() {
        scope.launch {
            runCatchingLogged(TAG, "island tile toggle failed") {
                val enabled = repository.settings.first()
                repository.setEnabled(!enabled.enabled)
                render(!enabled.enabled)
            }
        }
    }

    private fun render(enabled: Boolean) {
        val tile = qsTile ?: return
        runCatchingLogged(TAG, "island tile render failed") {
            tile.state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            tile.contentDescription = getString(com.dynamicisland.R.string.tile_island_label)
            tile.updateTile()
        }
    }

    private companion object {
        const val TAG = "IslandTile"
    }
}
