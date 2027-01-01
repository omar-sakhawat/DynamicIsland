/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.dynamicisland

import com.dynamicisland.util.PulseTitles

import android.app.Application
import android.content.Intent
import android.os.Build
import android.util.Log
import com.dynamicisland.util.AppLogRecorder
import com.dynamicisland.util.DoNotDisturbState
import com.dynamicisland.util.quietly
import dagger.hilt.android.HiltAndroidApp
import org.lsposed.hiddenapibypass.HiddenApiBypass
import java.lang.reflect.Method

@HiltAndroidApp
class SmartIslandApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // A process the system restarted keeps recording from its first line, before settings load.
        // Every startup step is isolated: an OEM-specific failure in one optional initialiser must
        // never take down the whole app before the user can reach Settings (issues #196, #182, #191).
        quietly { AppLogRecorder.restore(this) }
        quietly { PulseTitles.init(this) }
        quietly { PulseTitles.init(this) }
        quietly { DoNotDisturbState.init(this) }
        quietly { installCrashLogger() }
        quietly { bypassHiddenApis() }
    }

    private fun installCrashLogger() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            quietly { AppLogRecorder.recordCrash(thread, error) }
            // Show the stack trace in a separate (:crash) process. If the app dies on launch,
            // the user can still read and share the exact reason without root or ADB.
            quietly {
                val stack = Log.getStackTraceString(error).take(60_000)
                startActivity(Intent(this, CrashReportActivity::class.java).apply {
                    putExtra(CrashReportActivity.EXTRA_STACK, stack)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                })
            }
            previous?.uncaughtException(thread, error)
        }
    }

    private fun bypassHiddenApis() {
        // Hidden API restrictions only exist on API 28+, and HiddenApiBypass requires API 28
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return

        // Only exempt the android.view.* hidden APIs we actually use (internal insets listener).
        // A blanket "L" exemption has been observed to destabilise OEM platform code on
        // Android 10/11 (e.g. NoSuchMethodError in ActivityThread / Resources on launch).
        val exemption = "Landroid/view/"
        val exempted = quietly(false) {
            HiddenApiBypass.addHiddenApiExemptions(exemption)
        }
        if (exempted) return
        try {
            val forName = Class::class.java.getDeclaredMethod("forName", String::class.java)
            val getDeclaredMethod = Class::class.java.getDeclaredMethod(
                "getDeclaredMethod",
                String::class.java,
                arrayOf<Class<*>>().javaClass
            )

            val vmRuntimeClass = forName.invoke(null, "dalvik.system.VMRuntime") as Class<*>
            val getRuntime = getDeclaredMethod.invoke(vmRuntimeClass, "getRuntime", null) as Method
            val setHiddenApiExemptions = getDeclaredMethod.invoke(
                vmRuntimeClass,
                "setHiddenApiExemptions",
                arrayOf(arrayOf<String>().javaClass)
            ) as Method

            val vmRuntime = getRuntime.invoke(null)
            setHiddenApiExemptions.invoke(vmRuntime, arrayOf(exemption) as Any)
        } catch (e: Exception) {
            AppLogRecorder.e("SmartIslandApp", "hidden API bypass failed", e)
        }
    }
}
