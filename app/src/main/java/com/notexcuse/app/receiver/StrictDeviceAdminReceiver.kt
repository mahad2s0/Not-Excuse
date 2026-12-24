package com.notexcuse.app.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import com.notexcuse.app.NotExcuseApplication
import com.notexcuse.app.domain.model.SecurityEventType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StrictDeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        val app = context.applicationContext as? NotExcuseApplication ?: return
        CoroutineScope(Dispatchers.IO).launch {
            app.container.repository.logSecurityEvent(
                type = SecurityEventType.SERVICE_RESTARTED,
                title = "Device Admin Enabled",
                description = "Optional Device Admin component activated. Full suspension still requires Device Owner provisioning."
            )
        }
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        val app = context.applicationContext as? NotExcuseApplication ?: return
        CoroutineScope(Dispatchers.IO).launch {
            app.container.repository.logSecurityEvent(
                type = SecurityEventType.ACCESSIBILITY_DISABLED,
                title = "Device Admin Disabled",
                description = "Optional Device Admin protection was turned off."
            )
        }
    }
}
