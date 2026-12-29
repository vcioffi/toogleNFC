package com.cioffi.nfctoggle.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.cioffi.nfctoggle.R
import com.cioffi.nfctoggle.nfc.NfcController
import com.cioffi.nfctoggle.nfc.NfcOffReceiver
import com.cioffi.nfctoggle.nfc.nfcSettingsIntent

private const val TAG = "NfcNotification"
private const val CHANNEL_ID = "nfc_on"
private const val NOTIFICATION_ID = 1
private const val KEY_NOTIFIED = "nfc_on_notified"

private fun prefs(context: Context) =
    context.getSharedPreferences("nfc_notification", Context.MODE_PRIVATE)

/** Warns that NFC is on, once until it is seen off again, even if the user dismisses it. */
fun notifyNfcOnOnce(context: Context) {
    if (prefs(context).getBoolean(KEY_NOTIFIED, false)) return

    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ) {
        Log.i(TAG, "No notification permission")
        return
    }

    val channel = NotificationChannel(
        CHANNEL_ID,
        context.getString(R.string.channel_name),
        NotificationManager.IMPORTANCE_HIGH
    ).apply { description = context.getString(R.string.channel_description) }
    val manager = NotificationManagerCompat.from(context)
    manager.createNotificationChannel(channel)

    val openSettings = PendingIntent.getActivity(
        context, 0, nfcSettingsIntent(), PendingIntent.FLAG_IMMUTABLE
    )
    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.nfc_icon)
        .setContentTitle(context.getString(R.string.notification_title))
        .setContentText(context.getString(R.string.notification_text))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(openSettings)

    if (NfcController(context).canToggle()) {
        val turnOff = PendingIntent.getBroadcast(
            context, 0, Intent(context, NfcOffReceiver::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        builder.addAction(
            R.drawable.nfc_icon, context.getString(R.string.action_turn_off), turnOff
        )
    } else {
        builder.addAction(
            R.drawable.nfc_icon, context.getString(R.string.action_open_settings), openSettings
        )
    }

    manager.notify(NOTIFICATION_ID, builder.build())
    prefs(context).edit().putBoolean(KEY_NOTIFIED, true).apply()
}

fun clearNfcOnNotification(context: Context) {
    NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    prefs(context).edit().remove(KEY_NOTIFIED).apply()
}
