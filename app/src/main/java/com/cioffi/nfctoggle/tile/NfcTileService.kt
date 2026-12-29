package com.cioffi.nfctoggle.tile

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.cioffi.nfctoggle.nfc.NfcController
import com.cioffi.nfctoggle.nfc.ToggleResult
import com.cioffi.nfctoggle.nfc.nfcSettingsIntent
import com.cioffi.nfctoggle.nfc.syncNfcUi
import com.cioffi.nfctoggle.scheduleNfcCheck
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Quick Settings tile that switches NFC on and off. */
class NfcTileService : TileService() {

    private val scope = MainScope()
    private var toggleJob: Job? = null

    override fun onTileAdded() {
        super.onTileAdded()
        scheduleNfcCheck(applicationContext)
    }

    override fun onStartListening() {
        super.onStartListening()
        if (toggleJob?.isActive != true) render()
    }

    override fun onClick() {
        super.onClick()
        if (toggleJob?.isActive == true) return
        toggleJob = scope.launch {
            val nfc = NfcController(this@NfcTileService)
            val target = !nfc.isEnabled()
            if (nfc.canToggle()) showState(target)
            // Closing Quick Settings must not leave the widgets out of date.
            val result = withContext(NonCancellable) {
                nfc.setEnabled(target).also {
                    syncNfcUi(applicationContext, canToggle = it != ToggleResult.DENIED)
                }
            }
            render()
            if (result == ToggleResult.DENIED) openNfcSettings()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun render() {
        val nfc = NfcController(this)
        if (nfc.isAvailable) showState(nfc.isEnabled())
        else qsTile?.apply {
            state = Tile.STATE_UNAVAILABLE
            updateTile()
        }
    }

    private fun showState(enabled: Boolean) {
        qsTile?.apply {
            state = if (enabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            updateTile()
        }
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openNfcSettings() {
        val intent = nfcSettingsIntent()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(
                PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
