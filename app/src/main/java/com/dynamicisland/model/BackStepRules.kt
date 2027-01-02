/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.model

enum class BackStep { None, CloseReply, ClearSelection, CloseSiblingPicker, CloseLauncher, CardBack, Collapse }

object BackStepRules {
    fun next(
        expanded: Boolean,
        inputActive: Boolean,
        selecting: Boolean,
        pickerOpen: Boolean,
        launcherOpen: Boolean,
        cardDepth: CardDepth
    ): BackStep = when {
        !expanded -> BackStep.None
        selecting -> BackStep.ClearSelection
        // Back closes the reply box before it closes the notification card.
        inputActive -> BackStep.CloseReply
        pickerOpen -> BackStep.CloseSiblingPicker
        launcherOpen -> BackStep.CloseLauncher
        cardDepth != CardDepth.First -> BackStep.CardBack
        else -> BackStep.Collapse
    }

    /**
     * When a card opens automatically, the app underneath keeps focus. Back can still go to its previous screen.
     */
    fun windowFocusable(inputActive: Boolean, expanded: Boolean, passiveOpen: Boolean = false): Boolean =
        inputActive || (expanded && !passiveOpen)

    fun windowTakesKeyboard(inputActive: Boolean): Boolean = inputActive
}
