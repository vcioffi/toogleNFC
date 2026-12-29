package com.cioffi.nfctoggle.layout

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import com.cioffi.nfctoggle.R
import com.cioffi.nfctoggle.glance.RefreshNfcAction
import com.cioffi.nfctoggle.glance.ToggleNfcAction
import com.cioffi.nfctoggle.nfc.nfcSettingsIntent

private val nfcOnColor = ColorProvider(day = Color(0xFF2E7D32), night = Color(0xFF5BB45E))
private val nfcOffColor = ColorProvider(day = Color(0xFFC62828), night = Color(0xFFFF5050))

@Composable
fun NFCWidget(nfcEnabled: Boolean, canToggle: Boolean, context: Context) {
    val onTap =
        if (canToggle) actionRunCallback<ToggleNfcAction>()
        else actionStartActivity(nfcSettingsIntent())
    val description = when {
        !canToggle -> R.string.action_open_settings
        nfcEnabled -> R.string.action_turn_off
        else -> R.string.action_turn_on
    }

    // The background follows the wallpaper; green and red stay fixed so the state is obvious.
    val colors = GlanceTheme.colors
    val statusColor = if (nfcEnabled) nfcOnColor else nfcOffColor

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(colors.surfaceVariant)
            .cornerRadius(125.dp),
        verticalAlignment = Alignment.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Image(
                provider = ImageProvider(R.drawable.ic_launcher_foreground),
                contentDescription = context.getString(description),
                modifier = GlanceModifier.clickable(onTap),
                colorFilter = ColorFilter.tint(statusColor)
            )
        }
        Image(
            provider = ImageProvider(R.drawable.ic_refresh),
            contentDescription = context.getString(R.string.action_refresh),
            modifier = GlanceModifier.clickable(actionRunCallback<RefreshNfcAction>()),
            colorFilter = ColorFilter.tint(colors.onSurfaceVariant)
        )
    }
}
