package com.cioffi.nfctoggle

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.cioffi.nfctoggle.nfc.syncNfcUi
import com.cioffi.nfctoggle.utils.notifyNfcOnOnce
import kotlinx.coroutines.CancellationException
import java.util.concurrent.TimeUnit

private const val TAG = "CheckNFCWorker"

/** Periodically refreshes the widgets and warns once when NFC has been left on. */
class CheckNFCWorker(
    private val context: Context,
    workParams: WorkerParameters,
) : CoroutineWorker(context, workParams) {

    override suspend fun doWork(): Result = try {
        if (syncNfcUi(context)) notifyNfcOnOnce(context)
        Result.success()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "NFC check failed", e)
        Result.retry()
    }
}

/** Safe to call repeatedly: an already scheduled check keeps its timing. */
fun scheduleNfcCheck(context: Context) {
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "NFC_CONTROLLER",
        ExistingPeriodicWorkPolicy.KEEP,
        PeriodicWorkRequestBuilder<CheckNFCWorker>(15, TimeUnit.MINUTES).build()
    )
}
