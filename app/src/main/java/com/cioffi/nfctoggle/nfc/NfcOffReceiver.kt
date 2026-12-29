package com.cioffi.nfctoggle.nfc

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/** Handles the notification's "Turn off NFC" button. */
class NfcOffReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        MainScope().launch {
            try {
                NfcController(context).setEnabled(false)
                syncNfcUi(context)
            } finally {
                pending.finish()
            }
        }
    }
}
