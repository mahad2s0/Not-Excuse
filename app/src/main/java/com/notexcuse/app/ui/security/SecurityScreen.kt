package com.notexcuse.app.ui.security

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notexcuse.app.core.Formatters
import com.notexcuse.app.ui.components.AccessibilityDisclosureDialog
import com.notexcuse.app.ui.components.NeCard
import com.notexcuse.app.ui.components.SectionHeader
import com.notexcuse.app.ui.theme.NeColors

@Composable
fun SecurityScreen(viewModel: SecurityViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showAccessibilityDisclosure by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissions()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Security & Protection",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Manage Android permissions, device-policy status, and enforcement logs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (state.preferences.timeTamperDetected) {
            item {
                NeCard(
                    containerColor = NeColors.LockedRedSoft.copy(alpha = 0.65f),
                    borderColor = NeColors.LockedRed
                ) {
                    Text(
                        text = "Clock Change Alert",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeColors.TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = state.preferences.timeTamperReason.ifBlank {
                            "System date, time, or timezone changed unexpectedly."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = NeColors.TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                runCatching { context.startActivity(Intent(Settings.ACTION_DATE_SETTINGS)) }
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Date Settings")
                        }
                        Button(
                            onClick = viewModel::resyncClockAnchor,
                            colors = ButtonDefaults.buttonColors(containerColor = NeColors.Emerald),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("security_resync_clock_button")
                        ) {
                            Text("Re-sync Anchor")
                        }
                    }
                }
            }
        }

        item {
            PermissionRowCard(
                title = "Usage Access",
                description = "Allows accurate foreground time tracking when Accessibility is unavailable.",
                granted = state.permissions.usageAccessGranted,
                buttonLabel = "Grant Usage Access",
                testTag = "perm_usage_access_button",
                onAction = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
                }
            )
        }

        item {
            PermissionRowCard(
                title = "Accessibility Service",
                description = "Detects foreground app package transitions to show the lock screen instantly. Never reads screen content.",
                granted = state.permissions.accessibilityEnabled,
                buttonLabel = "Review & Enable",
                testTag = "perm_accessibility_button",
                onAction = { showAccessibilityDisclosure = true }
            )
        }

        item {
            PermissionRowCard(
                title = "Notifications",
                description = "Delivers 5-minute emergency warnings, lock notices, and Friday review reminders.",
                granted = state.permissions.notificationsGranted,
                buttonLabel = "Enable Alerts",
                testTag = "perm_notifications_button",
                onAction = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        runCatching { context.startActivity(intent) }
                    }
                }
            )
        }

        item {
            PermissionRowCard(
                title = "Battery Optimization Exemption",
                description = "Helps prevent Android from killing the background limit monitor during idle periods.",
                granted = state.permissions.batteryOptimizationIgnored,
                buttonLabel = "Allow Unrestricted",
                testTag = "perm_battery_button",
                onAction = {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    runCatching { context.startActivity(intent) }
                }
            )
        }

        item {
            NeCard(borderColor = NeColors.SurfaceBorder) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Android limitations",
                        tint = NeColors.EmergencyBlue
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Android & Device-Policy Limitations",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Ordinary Android permissions cannot provide impossible-to-bypass blocking. On standard consumer devices, a user can still force-stop this app, revoke Usage/Accessibility access, or uninstall it in System Settings. NOT EXCUSE detects interruptions, logs them below, and guides quick restoration.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (state.permissions.isDeviceOwner) {
                        "Device Owner Mode: ACTIVE. Optional OS-level package suspension is available."
                    } else {
                        "Device Owner Mode: Not provisioned (standard install). OS package suspension requires explicit setup on a freshly reset device via ADB:\nadb shell dpm set-device-owner com.notexcuse.app/com.notexcuse.app.receiver.StrictDeviceAdminReceiver"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (state.permissions.isDeviceOwner) NeColors.Emerald else NeColors.TextMuted
                )
                if (state.permissions.isDeviceOwner) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Suspend locked apps via DevicePolicyManager",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = state.preferences.deviceOwnerSuspensionEnabled,
                            onCheckedChange = viewModel::setDeviceOwnerSuspensionEnabled
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Security Logs",
                subtitle = if (state.logs.isEmpty()) "No events recorded yet"
                else "Recent enforcement, reboot, and clock events"
            )
        }

        if (state.logs.isEmpty()) {
            item {
                NeCard {
                    Text(
                        text = "Events such as daily locks, emergency sessions, reboot recovery, and clock changes will appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.logs.take(40), key = { it.id }) { log ->
                NeCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = log.title,
                            tint = NeColors.Emerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = log.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = log.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = Formatters.formatTimestamp(log.timestampMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = NeColors.TextMuted
                    )
                }
            }
        }
    }

    if (showAccessibilityDisclosure) {
        AccessibilityDisclosureDialog(
            onAccept = {
                showAccessibilityDisclosure = false
                viewModel.acceptAccessibilityDisclosure()
                runCatching { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
            },
            onDismiss = { showAccessibilityDisclosure = false }
        )
    }
}

@Composable
private fun PermissionRowCard(
    title: String,
    description: String,
    granted: Boolean,
    buttonLabel: String,
    testTag: String,
    onAction: () -> Unit
) {
    NeCard(
        borderColor = if (granted) NeColors.Emerald.copy(alpha = 0.45f)
        else NeColors.WarningOrange.copy(alpha = 0.45f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                contentDescription = if (granted) "Granted" else "Action needed",
                tint = if (granted) NeColors.Emerald else NeColors.WarningOrange
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        if (granted) {
            Text(
                text = "Active",
                style = MaterialTheme.typography.labelLarge,
                color = NeColors.Emerald
            )
        } else {
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = NeColors.Emerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(testTag)
            ) {
                Text(buttonLabel)
            }
        }
    }
}
