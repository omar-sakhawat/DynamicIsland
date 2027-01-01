/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland.util

import android.content.Context
import android.content.Intent

/**
 * Hands the generated diagnostic report (device + versions + permissions + recorded
 * log tail) to any chat app. Everything happens on the phone; nothing leaves the
 * device until the user picks a destination. The report is built with
 * [com.dynamicisland.util.AppLogRecorder.generateDiagnosticReport] where the
 * `SmartIslandSettings` are already at hand.
 */
object ReportSharer {
    private const val TAG = "ReportSharer"

    private const val MAX_SHARE_CHARS = 60_000

    /** Trims very long reports so chat apps keep the head (environment) and the tail (recent logs). */
    fun share(context: Context, report: String) {
        runCatchingLogged(TAG, "share report failed") {
            val trimmed = if (report.length > MAX_SHARE_CHARS) {
                report.take(MAX_SHARE_CHARS / 2) +
                    "\n\n... [middle cut to fit chat apps] ...\n\n" +
                    report.takeLast(MAX_SHARE_CHARS / 2)
            } else report
            val send = Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, trimmed)
                .putExtra(Intent.EXTRA_SUBJECT, "Smart Island diagnostic report")
            context.startActivity(
                Intent.createChooser(send, context.getString(com.dynamicisland.R.string.help_share_report))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
