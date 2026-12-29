package com.cioffi.nfctoggle.glance

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.cioffi.nfctoggle.ToggleNFCWidget
import com.cioffi.nfctoggle.nfc.syncNfcUi
import com.cioffi.nfctoggle.scheduleNfcCheck
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class ToggleWidgetReciver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = ToggleNFCWidget()

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        scheduleNfcCheck(context)
        MainScope().launch { syncNfcUi(context.applicationContext) }
    }
}
