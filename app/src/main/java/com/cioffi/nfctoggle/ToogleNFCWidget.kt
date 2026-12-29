package com.cioffi.nfctoggle

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.cioffi.nfctoggle.layout.NFCWidget
import com.cioffi.nfctoggle.nfc.CAN_TOGGLE_KEY
import com.cioffi.nfctoggle.nfc.NFC_STATUS_KEY

class ToggleNFCWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*>
        get() = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val state = currentState<Preferences>()

            // Material You: colors follow the wallpaper and the light/dark theme.
            GlanceTheme {
                NFCWidget(
                    nfcEnabled = state[NFC_STATUS_KEY] ?: false,
                    canToggle = state[CAN_TOGGLE_KEY] ?: true,
                    context = context
                )
            }
        }
    }
}
