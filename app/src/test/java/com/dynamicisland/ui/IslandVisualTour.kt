/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.dynamicisland.data.SmartIslandSettings
import com.dynamicisland.model.IslandMode
import com.dynamicisland.model.IslandNotification
import com.dynamicisland.model.TransferKind
import com.dynamicisland.ui.components.CollapsibleCard
import com.dynamicisland.ui.whatsnew.WhatsNewDialog
import com.dynamicisland.ui.whatsnew.WhatsNewContent
import com.dynamicisland.ui.components.IslandLivePreviewCard
import com.dynamicisland.ui.sections.HelpEntryCard
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Visual tour: renders every major surface under Robolectric native graphics and saves real PNGs to
 * build/tour, so a human (or CI artifact) can review pixels — the closest a sandbox gets to a device.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-420dpi")
class IslandVisualTour {

    @get:Rule
    val rule = createComposeRule()

    private var hostView: View? = null

    private fun snap(name: String) {
        // captureToImage() cannot work under Robolectric (its forceRedraw waits on a frame
        // callback that never fires there), so we draw the host view into a software bitmap
        // ourselves; NATIVE graphics mode rasterizes every draw op for real.
        val dir = File("build/tour").apply { mkdirs() }
        val view = requireNotNull(hostView) { "Host view not captured from composition" }
        check(view.width > 0 && view.height > 0) { "Host view not sized: ${view.width}x${view.height}" }
        // Compose records its draw phase inside Choreographer frame callbacks; Robolectric's
        // paused looper never delivers them, so run the pending frame(s) by hand first.
        val mainHandler = Handler(Looper.getMainLooper())
        val shadowLooper = Shadows.shadowOf(Looper.getMainLooper())
        repeat(4) {
            shadowLooper.idle()
            mainHandler.post { view.invalidate() }
            shadowLooper.idle()
        }
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    private fun notification(
        title: String,
        text: String,
        mode: IslandMode,
        category: String? = null,
        progress: Int = 0,
        progressMax: Int = 0,
        position: Long? = null,
        duration: Long? = null,
        playing: Boolean = false,
        timerLeft: Long? = null,
        timerTotal: Long? = null,
        stopwatch: Long? = null,
        transfer: TransferKind = TransferKind.DOWNLOAD
    ) = IslandNotification(
        key = "tour:$mode",
        packageName = "com.tour",
        appName = "تور",
        title = title,
        text = text,
        timeMillis = System.currentTimeMillis(),
        mode = mode,
        category = category,
        progress = progress,
        progressMax = progressMax,
        mediaPositionMs = position,
        mediaDurationMs = duration,
        mediaIsPlaying = playing,
        timerRemainingSeconds = timerLeft,
        timerTotalMs = timerTotal,
        stopwatchElapsedSeconds = stopwatch,
        transferKind = transfer
    )

    /** The pill: a dark rounded shell at the real collapsed size, the island content inside. */
    @Composable
    private fun PillShell(content: @Composable () -> Unit) {
        Box(
            modifier = Modifier
                .width(236.dp)
                .height(44.dp)
                .background(Color(0xFF14151A), SmartIslandShapes.extraLarge),
            contentAlignment = Alignment.Center
        ) { content() }
    }

    private fun tourIsland(name: String, dark: Boolean, notif: IslandNotification?, mode: IslandMode) {
        rule.setContent {
            hostView = LocalView.current
            SmartIslandTheme(darkTheme = dark, themeMode = if (dark) "dark" else "light") {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(top = 40.dp, start = 12.dp, end = 12.dp)) {
                        PillShell {
                            IslandCollapsedContent(
                                mode = mode,
                                notification = notif,
                                collapsedAlpha = 1f,
                                settings = SmartIslandSettings(),
                                modifier = Modifier.fillMaxSize(),
                                pillWidthDp = 236f
                            )
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        snap(name)
    }

    private fun appScene(content: @Composable () -> Unit): @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(16.dp)) { content() }
    }

    /** v1.0.23: tour renders the standard Material 3 home again. */
    private fun homeScene(dark: Boolean, enabled: Boolean) {
        rule.setContent {
            hostView = LocalView.current
            SmartIslandTheme(darkTheme = dark, themeMode = if (dark) "dark" else "light") {
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().padding(top = 24.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            StudioTopHeader(isIslandEnabled = enabled, canEnable = true, onHealthClick = {})
                            MasterPowerCard(
                                enabled = enabled, canEnable = true,
                                overlayGranted = true, notificationGranted = true, batteryIgnored = true,
                                onCheckedChange = {}, onSetupPermissionsClick = {}
                            )
                            IslandLivePreviewCard(settings = SmartIslandSettings.Default)
                            HelpEntryCard(onOpen = {})
                        }
                        Column(Modifier.align(Alignment.BottomCenter)) {
                            StudioBottomNavigationBar(
                                selectedTab = StudioTab.Studio,
                                showDemoSection = true,
                                onTabSelected = {}
                            )
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun homeLight() {
        homeScene(dark = false, enabled = true)
        snap("01_home_light")
    }

    @Test
    fun homeDark() {
        homeScene(dark = true, enabled = true)
        snap("02_home_dark")
    }

    @Test
    fun musicLight() = tourIsland(
        "03_music_light", dark = false,
        notif = notification(
            title = "مثل گیسو", text = "حامد پهلوی", mode = IslandMode.Music,
            position = 83_000L, duration = 214_000L, playing = true
        ), mode = IslandMode.Music
    )

    @Test
    fun musicDark() = tourIsland(
        "04_music_dark", dark = true,
        notif = notification(
            title = "مثل گیسو", text = "حامد پهلوی", mode = IslandMode.Music,
            position = 83_000L, duration = 214_000L, playing = true
        ), mode = IslandMode.Music
    )

    @Test
    fun callRingingLight() = tourIsland(
        "05_call_light", dark = false,
        notif = notification(title = "سارا محمدی", text = "در حال زنگ خوردن…", mode = IslandMode.IncomingCall),
        mode = IslandMode.IncomingCall
    )

    @Test
    fun chargingLight() = tourIsland(
        "06_charging_light", dark = false,
        notif = notification(title = "شارژر", text = "49%", mode = IslandMode.Battery, category = "battery_plugged_in"),
        mode = IslandMode.Battery
    )

    @Test
    fun chargingDark() = tourIsland(
        "07_charging_dark", dark = true,
        notif = notification(title = "شارژر", text = "67%", mode = IslandMode.Battery, category = "battery_plugged_in"),
        mode = IslandMode.Battery
    )

    @Test
    fun batteryFullLight() = tourIsland(
        "08_battery_full_light", dark = false,
        notif = notification(title = "شارژر", text = "100%", mode = IslandMode.Battery, category = "battery_full"),
        mode = IslandMode.Battery
    )

    @Test
    fun timerLight() = tourIsland(
        "09_timer_light", dark = false,
        notif = notification(
            title = "تایمر", text = "۵:۰۰", mode = IslandMode.Timer,
            timerLeft = 300L, timerTotal = 300_000L
        ),
        mode = IslandMode.Timer
    )

    @Test
    fun downloadLight() = tourIsland(
        "10_download_light", dark = false,
        notif = notification(
            title = "دانلود فایل", text = "37%", mode = IslandMode.DownloadUpload,
            progress = 37, progressMax = 100
        ),
        mode = IslandMode.DownloadUpload
    )

    @Test
    fun navigationLight() = tourIsland(
        "11_navigation_light", dark = false,
        notif = notification(title = "به سمت شمال", text = "۸۰۰ متر", mode = IslandMode.Navigation),
        mode = IslandMode.Navigation
    )

    @Test
    fun bluetoothLight() = tourIsland(
        "12_bluetooth_light", dark = false,
        notif = notification(title = "Galaxy Buds", text = "هدفون وصل شد · ۸۳٪", mode = IslandMode.Bluetooth),
        mode = IslandMode.Bluetooth
    )

    @Test
    fun flashlightLight() = tourIsland(
        "13_flashlight_light", dark = false,
        notif = null, mode = IslandMode.Flashlight
    )

    @Test
    fun hotspotLight() = tourIsland(
        "14_hotspot_light", dark = false,
        notif = notification(title = "هات‌اسپات", text = "۳ دستگاه وصل‌اند", mode = IslandMode.Hotspot),
        mode = IslandMode.Hotspot
    )

    @Test
    fun volumeLight() = tourIsland(
        "15_volume_light", dark = false,
        notif = notification(title = "Volume", text = "60%", mode = IslandMode.Volume),
        mode = IslandMode.Volume
    )

    @Test
    fun otpLight() = tourIsland(
        "16_otp_light", dark = false,
        notif = notification(title = "کد تأیید", text = "بانک ملت: کد شما ۵۹۲۴۱۳", mode = IslandMode.Notification),
        mode = IslandMode.Notification
    )

    /** 1.0.16: every settings screen in English, one capture each.
     *  setContent may only run once per test, so the scene is switched through state. */
    @Test
    fun allScreens() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val repository = tourRepository(context)
        val settings = SmartIslandSettings()
        val scenes = tourScreenScenes(settings, repository)
        val sceneIndex = androidx.compose.runtime.mutableIntStateOf(0)
        rule.setContent {
            hostView = LocalView.current
            SmartIslandTheme(darkTheme = false, themeMode = "light") {
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().padding(top = 24.dp)) {
                        scenes[sceneIndex.intValue].second()
                    }
                }
            }
        }
        scenes.forEachIndexed { index, (name, _) ->
            sceneIndex.intValue = index
            rule.waitForIdle()
            snap("${19 + index}_${name}_light")
        }
    }
}

/** The same tour in Persian and RTL: strings, digits and mirrored layouts. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "fa-w411dp-h891dp-420dpi")
class IslandVisualTourFa {

    @get:Rule
    val rule = createComposeRule()

    private var hostView: View? = null

    private fun snap(name: String) {
        // captureToImage() cannot work under Robolectric (its forceRedraw waits on a frame
        // callback that never fires there), so we draw the host view into a software bitmap
        // ourselves; NATIVE graphics mode rasterizes every draw op for real.
        val dir = File("build/tour").apply { mkdirs() }
        val view = requireNotNull(hostView) { "Host view not captured from composition" }
        check(view.width > 0 && view.height > 0) { "Host view not sized: ${view.width}x${view.height}" }
        // Compose records its draw phase inside Choreographer frame callbacks; Robolectric's
        // paused looper never delivers them, so run the pending frame(s) by hand first.
        val mainHandler = Handler(Looper.getMainLooper())
        val shadowLooper = Shadows.shadowOf(Looper.getMainLooper())
        repeat(4) {
            shadowLooper.idle()
            mainHandler.post { view.invalidate() }
            shadowLooper.idle()
        }
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }

    /** v1.0.23: tour renders the standard Material 3 home again. */
    private fun homeScene(dark: Boolean, enabled: Boolean) {
        rule.setContent {
            hostView = LocalView.current
            SmartIslandTheme(darkTheme = dark, themeMode = if (dark) "dark" else "light") {
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().padding(top = 24.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            StudioTopHeader(isIslandEnabled = enabled, canEnable = true, onHealthClick = {})
                            MasterPowerCard(
                                enabled = enabled, canEnable = true,
                                overlayGranted = true, notificationGranted = true, batteryIgnored = true,
                                onCheckedChange = {}, onSetupPermissionsClick = {}
                            )
                            IslandLivePreviewCard(settings = SmartIslandSettings.Default)
                            HelpEntryCard(onOpen = {})
                        }
                        Column(Modifier.align(Alignment.BottomCenter)) {
                            StudioBottomNavigationBar(
                                selectedTab = StudioTab.Studio,
                                showDemoSection = true,
                                onTabSelected = {}
                            )
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun homeFa() {
        homeScene(dark = false, enabled = false)
        snap("17_home_fa")
    }

    /** 1.0.22: RTL + dark world, previously untested. */
    @Test
    fun homeFaDark() {
        homeScene(dark = true, enabled = true)
        snap("17b_home_fa_dark")
    }

    @Test
    fun whatsNewFa() {
        rule.setContent {
            hostView = LocalView.current
            SmartIslandTheme(darkTheme = false, themeMode = "light") {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            text = androidx.compose.ui.res.stringResource(com.dynamicisland.R.string.whatsnew_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        WhatsNewContent()
                    }
                }
            }
        }
        rule.waitForIdle()
        snap("18_whatsnew_fa")
    }

    /** 1.0.23: release notes in the Persian RTL dark world. */
    @Test
    fun whatsNewFaDark() {
        rule.setContent {
            hostView = LocalView.current
            SmartIslandTheme(darkTheme = true, themeMode = "dark") {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            text = androidx.compose.ui.res.stringResource(com.dynamicisland.R.string.whatsnew_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        WhatsNewContent()
                    }
                }
            }
        }
        rule.waitForIdle()
        snap("18_whatsnew_fa_dark")
    }

    /** 1.0.16: the same tour in Persian — every settings screen under fa qualifiers.
     *  setContent may only run once per test, so the scene is switched through state. */
    @Test
    fun allScreensFa() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val repository = tourRepository(context)
        val settings = SmartIslandSettings()
        val scenes = tourScreenScenes(settings, repository)
        val sceneIndex = androidx.compose.runtime.mutableIntStateOf(0)
        rule.setContent {
            hostView = LocalView.current
            SmartIslandTheme(darkTheme = false, themeMode = "light") {
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().padding(top = 24.dp)) {
                        scenes[sceneIndex.intValue].second()
                    }
                }
            }
        }
        scenes.forEachIndexed { index, (name, _) ->
            sceneIndex.intValue = index
            rule.waitForIdle()
            snap("${19 + index}_${name}_fa")
        }
    }

    /** 1.0.23: the same Persian RTL screens in the dark world, for the M3 redesign review. */
    @Test
    fun allScreensFaDark() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val repository = tourRepository(context)
        val settings = SmartIslandSettings()
        val scenes = tourScreenScenes(settings, repository)
        val sceneIndex = androidx.compose.runtime.mutableIntStateOf(0)
        rule.setContent {
            hostView = LocalView.current
            SmartIslandTheme(darkTheme = true, themeMode = "dark") {
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().padding(top = 24.dp)) {
                        scenes[sceneIndex.intValue].second()
                    }
                }
            }
        }
        scenes.forEachIndexed { index, (name, _) ->
            sceneIndex.intValue = index
            rule.waitForIdle()
            snap("${19 + index}_${name}_fa_dark")
        }
    }
}
