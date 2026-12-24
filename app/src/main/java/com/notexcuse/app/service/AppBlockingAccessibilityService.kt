package com.notexcuse.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.notexcuse.app.NotExcuseApplication
import com.notexcuse.app.core.Constants
import com.notexcuse.app.domain.model.SecurityEventType
import com.notexcuse.app.ui.blocker.BlockedAppActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Minimal, Play-compliant AccessibilityService:
 * - Only listens to TYPE_WINDOW_STATE_CHANGED to detect foreground package transitions.
 * - Does NOT retrieve window content, text, passwords, or keystrokes.
 */
class AppBlockingAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        @Volatile
        var currentForegroundPackage: String? = null

        @Volatile
        var isServiceConnected: Boolean = false

        @Volatile
        var isBlockerVisible: Boolean = false

        @Volatile
        var activeBlockedPackage: String? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceConnected = true
        val app = applicationContext as? NotExcuseApplication ?: return
        scope.launch {
            app.container.repository.logSecurityEvent(
                type = SecurityEventType.SERVICE_RESTARTED,
                title = "Accessibility Protection Active",
                description = "Foreground app transition monitor connected."
            )
        }
        UsageMonitorForegroundService.startOrRefresh(this, Constants.ACTION_REFRESH_MONITOR)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString()?.takeIf { it.isNotBlank() } ?: return

        // Ignore transient overlays like system input methods or status bar shade
        if (pkg == "com.android.systemui" || pkg.contains("inputmethod", ignoreCase = true)) {
            return
        }

        // Properly clear foreground package when user enters NOT EXCUSE or the blocker screen
        // so the monitor service doesn't loop re-launching BlockedAppActivity.
        if (pkg == packageName) {
            currentForegroundPackage = null
            return
        }

        currentForegroundPackage = pkg
        if (activeBlockedPackage != pkg) {
            isBlockerVisible = false
            activeBlockedPackage = null
        }

        val app = applicationContext as? NotExcuseApplication ?: return
        scope.launch {
            val repo = app.container.repository
            val prefs = app.container.preferences.getSnapshot()
            if (!prefs.strictLockScreenEnabled) return@launch

            val state = repo.getControlledAppSnapshot(pkg) ?: return@launch
            if (state.status == com.notexcuse.app.domain.model.AppStatus.LOCKED) {
                launchBlocker(pkg)
            }
        }
    }

    private fun launchBlocker(blockedPackage: String) {
        if (isBlockerVisible && activeBlockedPackage == blockedPackage) return
        isBlockerVisible = true
        activeBlockedPackage = blockedPackage
        val intent = Intent(this, BlockedAppActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            putExtra(Constants.EXTRA_BLOCKED_PACKAGE, blockedPackage)
        }
        runCatching { startActivity(intent) }
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        isServiceConnected = false
        val app = applicationContext as? NotExcuseApplication
        app?.let {
            scope.launch {
                it.container.repository.logSecurityEvent(
                    type = SecurityEventType.ACCESSIBILITY_DISABLED,
                    title = "Accessibility Protection Turned Off",
                    description = "Foreground instant blocking paused until re-enabled in Settings."
                )
            }
        }
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        isServiceConnected = false
        scope.cancel()
        super.onDestroy()
    }
}
