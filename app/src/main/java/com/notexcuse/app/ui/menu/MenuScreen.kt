package com.notexcuse.app.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notexcuse.app.core.Constants
import com.notexcuse.app.core.DeveloperContactHelper
import com.notexcuse.app.core.Formatters
import com.notexcuse.app.domain.model.UserPreferences
import com.notexcuse.app.domain.repository.NotExcuseRepository
import com.notexcuse.app.ui.components.NeCard
import com.notexcuse.app.ui.theme.NeColors
import kotlinx.coroutines.launch

private enum class MenuSubPage(val title: String) {
    ROOT("Menu"),
    SETTINGS("Settings"),
    HISTORY("Usage & Modification History"),
    PRIVACY("Privacy Policy"),
    TERMS("Terms & Conditions"),
    HELP("Help & Support"),
    ABOUT("About NOT EXCUSE"),
    DEVELOPER("Developer Contact")
}

@Composable
fun MenuScreen(
    repository: NotExcuseRepository,
    onNavigateToSecurity: () -> Unit
) {
    var activePage by remember { mutableStateOf(MenuSubPage.ROOT) }
    val prefs by repository.observePreferences().collectAsStateWithLifecycle(initialValue = UserPreferences())
    val history by repository.observeModificationHistory().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    if (activePage != MenuSubPage.ROOT) {
        BackHandler { activePage = MenuSubPage.ROOT }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (activePage != MenuSubPage.ROOT) {
                IconButton(
                    onClick = { activePage = MenuSubPage.ROOT },
                    modifier = Modifier.testTag("menu_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Menu",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text = activePage.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        when (activePage) {
            MenuSubPage.ROOT -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { MenuRowItem("Settings", "Notifications, lock screen & alerts", Icons.Rounded.Settings, "menu_settings") { activePage = MenuSubPage.SETTINGS } }
                    item { MenuRowItem("App Permissions", "Review Usage Access, Accessibility & Device Policy", Icons.Rounded.Security, "menu_permissions", onNavigateToSecurity) }
                    item { MenuRowItem("Usage History", "Permanent limits, Friday edits & emergency log", Icons.Rounded.History, "menu_history") { activePage = MenuSubPage.HISTORY } }
                    item { MenuRowItem("Privacy Policy", "On-device storage & zero telemetry policy", Icons.Rounded.Description, "menu_privacy") { activePage = MenuSubPage.PRIVACY } }
                    item { MenuRowItem("Terms & Conditions", "Usage rules & Android limitation notice", Icons.Rounded.Gavel, "menu_terms") { activePage = MenuSubPage.TERMS } }
                    item { MenuRowItem("Help & Support", "How limits, Friday edits & emergencies work", Icons.AutoMirrored.Rounded.HelpOutline, "menu_help") { activePage = MenuSubPage.HELP } }
                    item { MenuRowItem("About NOT EXCUSE", Constants.APP_TAGLINE, Icons.Rounded.Info, "menu_about") { activePage = MenuSubPage.ABOUT } }
                    item { MenuRowItem("Developer Contact", "WhatsApp ${Constants.DEVELOPER_WHATSAPP_NUMBER}", Icons.Rounded.SupportAgent, "menu_developer") { activePage = MenuSubPage.DEVELOPER } }
                }
            }

            MenuSubPage.SETTINGS -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        ToggleCard(
                            title = "Notifications",
                            description = "Show lock notices, 5-minute emergency warnings, and alerts.",
                            checked = prefs.notificationsEnabled,
                            icon = Icons.Rounded.Notifications,
                            onCheckedChange = { scope.launch { repository.updateNotificationsEnabled(it) } }
                        )
                    }
                    item {
                        ToggleCard(
                            title = "Friday Review Reminders",
                            description = "Send a reminder on Friday mornings that limits can be adjusted once.",
                            checked = prefs.fridayReminderEnabled,
                            icon = Icons.Rounded.Notifications,
                            onCheckedChange = { scope.launch { repository.updateFridayReminderEnabled(it) } }
                        )
                    }
                    item {
                        ToggleCard(
                            title = "Strict Lock Screen",
                            description = "Immediately show the NOT EXCUSE lock screen via Accessibility when a locked app opens.",
                            checked = prefs.strictLockScreenEnabled,
                            icon = Icons.Rounded.Security,
                            onCheckedChange = { scope.launch { repository.updateStrictLockScreenEnabled(it) } }
                        )
                    }
                    item {
                        ToggleCard(
                            title = "Clock Tampering Alerts",
                            description = "Warn and pause Friday edits when device date, time, or timezone shifts unexpectedly.",
                            checked = prefs.tamperWarningEnabled,
                            icon = Icons.Rounded.Security,
                            onCheckedChange = { scope.launch { repository.updateTamperWarningEnabled(it) } }
                        )
                    }
                }
            }

            MenuSubPage.HISTORY -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (history.isEmpty()) {
                        item {
                            NeCard {
                                Text(
                                    text = "No limit setups, Friday changes, or emergency sessions recorded yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(history, key = { it.id }) { item ->
                            NeCard {
                                Text(
                                    text = "${item.appName} • ${item.type.name.replace('_', ' ')}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeColors.Emerald
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = item.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = Formatters.formatTimestamp(item.timestampMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeColors.TextMuted
                                )
                            }
                        }
                    }
                }
            }

            MenuSubPage.PRIVACY -> {
                InfoPage(
                    title = "100% Local Privacy",
                    paragraphs = listOf(
                        "All configured daily limits, usage totals, emergency countdowns, and security logs are stored exclusively on your device using Room and DataStore.",
                        "NOT EXCUSE does not upload app usage data, personal information, or logs to external servers. Cloud backup and device transfer are disabled for local enforcement data.",
                        "The AccessibilityService is strictly configured with canRetrieveWindowContent=\"false\" and only reads the foreground package name on window transitions."
                    )
                )
            }

            MenuSubPage.TERMS -> {
                InfoPage(
                    title = "Rules & Android Platform Notice",
                    paragraphs = listOf(
                        "Daily limits apply every day and reset at midnight without deleting your saved limits. Once-per-app limit edits are permitted only on Fridays.",
                        "Emergency duration (5–15 minutes) is fixed permanently during initial setup and may be used once per app per day after its normal limit is exhausted.",
                        "On standard consumer Android phones, no app can guarantee impossible-to-bypass blocking. Users retain OS-level control over force-stopping, revoking permissions, or uninstalling unless explicit Device Owner provisioning is configured."
                    )
                )
            }

            MenuSubPage.HELP -> {
                InfoPage(
                    title = "How NOT EXCUSE Works",
                    paragraphs = listOf(
                        "1. Open My Apps → SET APP TIME to pick an app, set its permanent daily limit, and choose a fixed 5–15 minute emergency duration.",
                        "2. Daily usage resets at 12:00 AM automatically. Your configured limits remain saved.",
                        "3. Every Friday, TIME CHANGE unlocks once per app so you can adjust the daily limit.",
                        "4. After an app locks for the day, you can start its one-time emergency access. The countdown persists across closing the app, process death, and reboot.",
                        "5. If the selected emergency duration is longer than 5 minutes, a warning triggers at minute 5 (\"Your emergency time is almost over.\"). No warning triggers if the emergency duration is exactly 5 minutes."
                    )
                )
            }

            MenuSubPage.ABOUT -> {
                InfoPage(
                    title = Constants.APP_NAME,
                    paragraphs = listOf(
                        Constants.APP_TAGLINE,
                        Constants.APP_PHILOSOPHY,
                        "Built natively with Kotlin, Jetpack Compose, Room, DataStore, WorkManager, UsageStatsManager, and minimal AccessibilityService integration."
                    )
                )
            }

            MenuSubPage.DEVELOPER -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        NeCard {
                            Text(
                                text = "Need Help or Have Feedback?",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Reach the developer directly on WhatsApp.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "WhatsApp: ${Constants.DEVELOPER_WHATSAPP_NUMBER}",
                                style = MaterialTheme.typography.titleMedium,
                                color = NeColors.Emerald
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = { DeveloperContactHelper.openWhatsAppSupport(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeColors.Emerald),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("developer_whatsapp_button")
                            ) {
                                Text("Open WhatsApp Support")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    NeCard(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = NeColors.Emerald)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = NeColors.TextMuted
            )
        }
    }
}

@Composable
private fun ToggleCard(
    title: String,
    description: String,
    checked: Boolean,
    icon: ImageVector,
    onCheckedChange: (Boolean) -> Unit
) {
    NeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = NeColors.Emerald)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun InfoPage(title: String, paragraphs: List<String>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NeCard {
                Text(title, style = MaterialTheme.typography.titleLarge, color = NeColors.Emerald)
                Spacer(Modifier.height(10.dp))
                paragraphs.forEachIndexed { idx, text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (idx < paragraphs.lastIndex) {
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}
