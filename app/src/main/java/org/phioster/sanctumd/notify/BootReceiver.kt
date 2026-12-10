package org.phioster.sanctumd.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.phioster.sanctumd.data.NotifyStore
import org.phioster.sanctumd.model.liveTopics

/** Restarts the live-push stream after a reboot, if the user has it enabled. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext
                val s = NotifyStore(app).currentSettings()
                val hasNtfyService = runCatching {
                    org.phioster.sanctumd.data.ServiceStore(app).realServices.first()
                        .any { it.type == org.phioster.sanctumd.model.ServiceType.NTFY && it.topics.isNotEmpty() }
                }.getOrDefault(false)
                if ((s.live && s.ntfyServer.isNotBlank() && s.liveTopics().isNotEmpty()) || hasNtfyService) {
                    NtfyStreamService.start(app)
                }
            } finally {
                result.finish()
            }
        }
    }
}
