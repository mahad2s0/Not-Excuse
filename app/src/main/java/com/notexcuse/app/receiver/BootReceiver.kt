package com.notexcuse.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.UserManager
import com.notexcuse.app.NotExcuseApplication
import com.notexcuse.app.core.Constants
import com.notexcuse.app.domain.model.SecurityEventType
import com.notexcuse.app.service.UsageMonitorForegroundService
import com.notexcuse.app.worker.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_LOCKED_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        // Direct Boot guard: credential-encrypted Room/DataStore cannot be opened before unlock.
        val userManager = context.getSystemService(UserManager::class.java)
        if (userManager != null && !userManager.isUserUnlocked) {
            return
        }

        val pendingResult = goAsync()
        val app = context.applicationContext as? NotExcuseApplication
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app?.container?.let { container ->
                    container.repository.logSecurityEvent(
                        type = SecurityEventType.REBOOT_RECOVERY,
                        title = "Monitoring Recovered",
                        description = "Recovered enforcement state after ${action.substringAfterLast('.')}."
                    )
                    container.repository.tickActiveEmergencies()
                    container.repository.performMidnightResetIfNeeded()
                }
                WorkScheduler.scheduleAll(context.applicationContext)
                UsageMonitorForegroundService.startOrRefresh(
                    context.applicationContext,
                    Constants.ACTION_RECONCILE_STATE
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
