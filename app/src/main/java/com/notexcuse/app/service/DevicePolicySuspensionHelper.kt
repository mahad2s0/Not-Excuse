package com.notexcuse.app.service

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.notexcuse.app.receiver.StrictDeviceAdminReceiver

/**
 * Optional Device Owner helper.
 * Package suspension works ONLY if this app has been explicitly provisioned as Device Owner:
 *   adb shell dpm set-device-owner com.notexcuse.app/com.notexcuse.app.receiver.StrictDeviceAdminReceiver
 * On ordinary consumer devices, [isDeviceOwner] returns false and this helper is a safe no-op.
 */
class DevicePolicySuspensionHelper(private val context: Context) {

    fun isDeviceOwner(): Boolean {
        val dpm = context.getSystemService(DevicePolicyManager::class.java) ?: return false
        return dpm.isDeviceOwnerApp(context.packageName)
    }

    fun setPackageSuspended(packageName: String, suspended: Boolean): Boolean {
        val dpm = context.getSystemService(DevicePolicyManager::class.java) ?: return false
        if (!dpm.isDeviceOwnerApp(context.packageName)) return false
        val admin = ComponentName(context, StrictDeviceAdminReceiver::class.java)
        return runCatching {
            val failed = dpm.setPackagesSuspended(admin, arrayOf(packageName), suspended)
            failed.isEmpty()
        }.getOrDefault(false)
    }
}
