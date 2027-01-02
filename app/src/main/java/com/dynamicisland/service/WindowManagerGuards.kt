/*
 * Dynamic Island (2026–2027)
 * © omar-sakhawat — github.com/omar-sakhawat/DynamicIsland
 * Licensed under the GNU GPL v3 License
 */

package com.dynamicisland.service

import android.os.RemoteException
import android.view.WindowManager
import com.dynamicisland.util.AppLogRecorder

/**
 * v1.0.23 Phase 4: every addView / updateViewLayout / removeView call goes
 * through here. Rapid rotation, lock-screen teardown and OEM WindowManager
 * implementations can throw BadTokenException, SecurityException (Android 12+),
 * IllegalArgumentException ("View not attached to window manager") or a binder
 * RemoteException — none of them may take the overlay service down.
 */
internal inline fun <T> safeWindowOperation(tag: String, message: String, block: () -> T): T? = try {
    block()
} catch (e: WindowManager.BadTokenException) {
    AppLogRecorder.e(tag, "$message: window token became invalid", e)
    null
} catch (e: SecurityException) {
    AppLogRecorder.e(tag, "$message: overlay permission was revoked", e)
    null
} catch (e: IllegalArgumentException) {
    AppLogRecorder.e(tag, "$message: view no longer attached", e)
    null
} catch (e: IllegalStateException) {
    AppLogRecorder.e(tag, "$message: window manager in an inconsistent state", e)
    null
} catch (e: RemoteException) {
    AppLogRecorder.e(tag, "$message: system server binder failure", e)
    null
} catch (e: Exception) {
    AppLogRecorder.e(tag, message, e)
    null
}
