package com.notexcuse.app.core

import android.Manifest
import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import android.text.TextUtils
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.notexcuse.app.receiver.StrictDeviceAdminReceiver
import com.notexcuse.app.service.AppBlockingAccessibilityService

data class PermissionStatusSnapshot(
    val usageAccessGranted: Boolean,
    val accessibilityEnabled: Boolean,
    val notificationsGranted: Boolean,
    val batteryOptimizationIgnored: Boolean,
    val deviceAdminActive: Boolean,
    val isDeviceOwner: Boolean
) {
    val coreProtectionActive: Boolean
        get() = usageAccessGranted && accessibilityEnabled
}

class PermissionChecker(private val context: Context) {

    fun snapshot(): PermissionStatusSnapshot {
        return PermissionStatusSnapshot(
            usageAccessGranted = hasUsageAccess(),
            accessibilityEnabled = isAccessibilityServiceEnabled(),
            notificationsGranted = hasNotificationPermission(),
            batteryOptimizationIgnored = isIgnoringBatteryOptimizations(),
            deviceAdminActive = isDeviceAdminActive(),
            isDeviceOwner = isDeviceOwner()
        )
    }

    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun isAccessibilityServiceEnabled(): Boolean {
        val expected = ComponentName(context, AppBlockingAccessibilityService::class.java).flattenToString()
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            val component = splitter.next()
            if (component.equals(expected, ignoreCase = true) ||
                component.equals(
                    ComponentName(context, AppBlockingAccessibilityService::class.java).flattenToShortString(),
                    ignoreCase = true
                )
            ) {
                return true
            }
        }
        return false
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun isIgnoringBatteryOptimizations(): Boolean {
        val pm = context.getSystemService(PowerManager::class.java) ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun isDeviceAdminActive(): Boolean {
        val dpm = context.getSystemService(DevicePolicyManager::class.java) ?: return false
        val admin = ComponentName(context, StrictDeviceAdminReceiver::class.java)
        return dpm.isAdminActive(admin)
    }

    fun isDeviceOwner(): Boolean {
        val dpm = context.getSystemService(DevicePolicyManager::class.java) ?: return false
        return dpm.isDeviceOwnerApp(context.packageName)
    }
}
