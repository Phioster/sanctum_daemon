package org.phioster.sanctumd.widget

import android.content.Context
import androidx.work.Constraints
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

/** How often a refresh that reached no server at all is retried before the failure is shown. */
internal const val MAX_REFRESH_RETRIES = 3

/**
 * One-off widget refresh that waits until the app actually has network. Battery saver cuts
 * background apps off; without the constraint the job ran anyway and drew every server offline.
 */
internal inline fun <reified W : ListenableWorker> enqueueWidgetRefresh(context: Context) {
    val req = OneTimeWorkRequestBuilder<W>()
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .build()
    WorkManager.getInstance(context).enqueue(req)
}

/** True when no fetch got through: then the old snapshot is kept rather than overwritten. */
internal fun nothingReached(total: Int, failed: Int): Boolean = total > 0 && failed >= total
