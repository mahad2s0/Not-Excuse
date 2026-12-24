package com.notexcuse.app.core

object Constants {
    const val APP_NAME = "NOT EXCUSE"
    const val APP_TAGLINE = "No Excuses. Take Control."
    const val APP_PHILOSOPHY = "Set Your Limits Once. Follow Them Every Day. No Excuses."

    const val MIN_EMERGENCY_MINUTES = 5
    const val MAX_EMERGENCY_MINUTES = 15
    const val EMERGENCY_WARNING_THRESHOLD_SECONDS = 300L

    const val EMERGENCY_WARNING_MESSAGE = "Your emergency time is almost over."

    const val DEVELOPER_WHATSAPP_NUMBER = "01971681720"
    const val DEVELOPER_WHATSAPP_URL = "https://wa.me/8801971681720"

    const val NOTIFICATION_CHANNEL_MONITOR = "notexcuse_monitor"
    const val NOTIFICATION_CHANNEL_ALERTS = "notexcuse_alerts"
    const val NOTIFICATION_CHANNEL_FRIDAY = "notexcuse_friday"

    const val NOTIFICATION_ID_MONITOR = 1001
    const val NOTIFICATION_ID_FRIDAY = 1002
    const val NOTIFICATION_ID_TAMPER = 1003

    const val EXTRA_BLOCKED_PACKAGE = "extra_blocked_package"
    const val ACTION_REFRESH_MONITOR = "com.notexcuse.app.action.REFRESH_MONITOR"
    const val ACTION_MIDNIGHT_RESET = "com.notexcuse.app.action.MIDNIGHT_RESET"
    const val ACTION_RECONCILE_STATE = "com.notexcuse.app.action.RECONCILE_STATE"

    const val CLOCK_DRIFT_TOLERANCE_MILLIS = 120_000L // 2 minutes
    const val MAX_USAGE_INCREMENT_PER_TICK_SECONDS = 5L
}
