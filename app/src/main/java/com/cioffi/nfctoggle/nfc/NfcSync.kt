package com.cioffi.nfctoggle.nfc

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import com.cioffi.nfctoggle.ToggleNFCWidget
import com.cioffi.nfctoggle.utils.clearNfcOnNotification

val NFC_STATUS_KEY = booleanPreferencesKey("nfc_status")
val CAN_TOGGLE_KEY = booleanPreferencesKey("can_toggle")

/**
 * Shows the real NFC state on every widget and drops the notification when NFC is off.
 * The tile needs no push: it rereads the state each time Quick Settings opens.
 *
 * @param canToggle false makes the next widget tap open NFC settings directly.
 * @return whether NFC is on.
 */
suspend fun syncNfcUi(
    context: Context,
    canToggle: Boolean = NfcController(context).canToggle()
): Boolean {
    val enabled = NfcController(context).isEnabled()
    if (!enabled) clearNfcOnNotification(context)

    GlanceAppWidgetManager(context).getGlanceIds(ToggleNFCWidget::class.java).forEach { id ->
        updateAppWidgetState(context, id) { prefs ->
            prefs[NFC_STATUS_KEY] = enabled
            prefs[CAN_TOGGLE_KEY] = canToggle
        }
    }
    ToggleNFCWidget().updateAll(context)
    return enabled
}

fun nfcSettingsIntent(): Intent =
    Intent(Settings.ACTION_NFC_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
