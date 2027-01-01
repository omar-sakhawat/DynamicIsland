/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.app.Activity
import java.io.File

/**
 * Runs in its own (:crash) process so it can display a stack trace even when the main process
 * dies during startup. Plain Android Views are used deliberately: no Compose or Hilt here.
 */
class CrashReportActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val padding = (resources.displayMetrics.density * 16).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
        }
        val title = TextView(this).apply {
            text = getString(R.string.crash_report_title)
            textSize = 18f
            setPadding(0, 0, 0, padding)
        }
        val body = TextView(this).apply {
            val fromIntent = intent.getStringExtra(EXTRA_STACK).orEmpty()
            val fromFile = runCatching {
                File(filesDir, "smartisland_crash_log.txt").takeIf { it.exists() }?.readText()
            }.getOrNull().orEmpty()
            val text = listOf(fromIntent, fromFile).filter { it.isNotBlank() }.joinToString("\n---\n")
            this.text = buildString {
                append("Dynamic Island ").append(BuildConfig.VERSION_NAME)
                append(" · ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                append(" · Android ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n\n")
                append(text.ifBlank { getString(R.string.crash_report_empty) })
            }
            textSize = 11f
            setTextIsSelectable(true)
        }
        val share = Button(this).apply {
            text = getString(R.string.crash_report_share)
            setOnClickListener {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, body.text.toString())
                }
                startActivity(Intent.createChooser(send, getString(R.string.crash_report_share)))
            }
        }
        root.addView(title)
        root.addView(share)
        root.addView(ScrollView(this).apply { addView(body) }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
    }

    companion object {
        const val EXTRA_STACK = "extra_crash_stack"
    }
}
