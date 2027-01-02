/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.model

enum class AppShortcutAction { AppInfo, FloatingWindow, SplitScreen }

/** Long-press menu in display order, floating window only when enabled in settings. */
fun appShortcutMenu(floatingRoute: FloatingWindowRoute): List<AppShortcutAction> = buildList {
    add(AppShortcutAction.AppInfo)
    if (floatingRoute != FloatingWindowRoute.Off) add(AppShortcutAction.FloatingWindow)
    add(AppShortcutAction.SplitScreen)
}

enum class SplitPlan {
    PairWithForeground,

    /** Nothing to pair with: open the chosen app, then let Android's split-screen picker choose the second. */
    LaunchThenSystemPicker
}

/** Split plan from what is on screen. The home screen cannot be half of a split, so Android's own picker takes over. */
fun splitScreenPlan(foregroundPackage: String?, homePackages: Set<String>, targetPackage: String): SplitPlan = when {
    foregroundPackage.isNullOrEmpty() -> SplitPlan.LaunchThenSystemPicker
    foregroundPackage in homePackages -> SplitPlan.LaunchThenSystemPicker
    foregroundPackage == targetPackage -> SplitPlan.LaunchThenSystemPicker
    else -> SplitPlan.PairWithForeground
}
