package com.notexcuse.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.notexcuse.app.NotExcuseApplication
import com.notexcuse.app.core.Constants
import com.notexcuse.app.service.UsageMonitorForegroundService
import com.notexcuse.app.worker.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TimeChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_DATE_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) return

        val pendingResult = goAsync()
        val app = context.applicationContext as? NotExcuseApplication
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app?.container?.repository?.let { repo ->
                    repo.checkAndLogTimeTampering()
                    repo.performMidnightResetIfNeeded()
                    repo.tickActiveEmergencies()
                    repo.refreshCurrentDate()
                }
                // Reschedule midnight and Friday workers against the new clock/timezone.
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
