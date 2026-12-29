package com.cioffi.nfctoggle.nfc

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.nfc.NfcAdapter
import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.lang.reflect.InvocationTargetException

enum class ToggleResult {
    /** NFC reached the requested state. */
    DONE,

    /** The system accepted or ignored the request, but the state did not change in time. */
    FAILED,

    /** The app is not allowed to switch NFC: see README for the ADB grant. */
    DENIED
}

/** The only place that reads or changes the NFC adapter. */
class NfcController(context: Context) {

    private val appContext = context.applicationContext
    private val adapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(appContext)

    val isAvailable: Boolean get() = adapter != null

    fun isEnabled(): Boolean = adapter?.isEnabled == true

    /** WRITE_SECURE_SETTINGS can only be granted from a PC, with `adb shell pm grant`. */
    fun canToggle(): Boolean = isAvailable &&
        appContext.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
        PackageManager.PERMISSION_GRANTED

    suspend fun setEnabled(enabled: Boolean): ToggleResult {
        if (!canToggle()) return ToggleResult.DENIED
        if (isEnabled() == enabled) return ToggleResult.DONE

        try {
            // enable()/disable() are missing from the SDK we compile against.
            val accepted = NfcAdapter::class.java
                .getMethod(if (enabled) "enable" else "disable")
                .invoke(adapter)
            Log.i(TAG, "setEnabled($enabled) accepted=$accepted")
        } catch (e: InvocationTargetException) {
            Log.e(TAG, "setEnabled($enabled) rejected", e.targetException)
            return if (e.targetException is SecurityException) ToggleResult.DENIED
            else ToggleResult.FAILED
        } catch (e: ReflectiveOperationException) {
            Log.e(TAG, "setEnabled($enabled) not callable", e)
            return ToggleResult.DENIED
        }

        // The switch is asynchronous: wait for the real state.
        val reached = withTimeoutOrNull(TIMEOUT_MS) {
            while (isEnabled() != enabled) delay(POLL_MS)
            true
        }
        return if (reached == true) ToggleResult.DONE else ToggleResult.FAILED
    }

    private companion object {
        const val TAG = "NfcController"
        const val TIMEOUT_MS = 5_000L
        const val POLL_MS = 100L
    }
}
