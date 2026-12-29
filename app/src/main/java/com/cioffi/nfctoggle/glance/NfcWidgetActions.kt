package com.cioffi.nfctoggle.glance

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.cioffi.nfctoggle.nfc.NfcController
import com.cioffi.nfctoggle.nfc.ToggleResult
import com.cioffi.nfctoggle.nfc.nfcSettingsIntent
import com.cioffi.nfctoggle.nfc.syncNfcUi

/** Inverts the real NFC state, or opens NFC settings when the app is not allowed to. */
class ToggleNfcAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val nfc = NfcController(context)
        val result = nfc.setEnabled(!nfc.isEnabled())
        if (result == ToggleResult.DENIED) context.startActivity(nfcSettingsIntent())
        syncNfcUi(context, canToggle = result != ToggleResult.DENIED)
    }
}

/** Picks up NFC or permission changes made outside the app. */
class RefreshNfcAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        syncNfcUi(context)
    }
}
