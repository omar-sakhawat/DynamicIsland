/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dynamicisland.util.InAppTimer
import com.dynamicisland.util.runCatchingLogged

class TimerActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        runCatchingLogged("TimerActionReceiver", "Timer action handling failed") {
            InAppTimer.handle(context, intent.action)
        }
    }
}
