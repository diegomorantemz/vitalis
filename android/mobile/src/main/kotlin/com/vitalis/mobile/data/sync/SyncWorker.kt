package com.vitalis.mobile.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vitalis.mobile.VitalisApp

class SyncWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as VitalisApp).container
        return try {
            if (container.sessionRepository.syncPending()) Result.success() else Result.retry()
        } catch (ex: Exception) {
            Result.retry()
        }
    }
}
