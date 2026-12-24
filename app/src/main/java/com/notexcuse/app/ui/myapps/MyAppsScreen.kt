package com.notexcuse.app.ui.myapps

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notexcuse.app.core.Constants
import com.notexcuse.app.core.Formatters
import com.notexcuse.app.core.InstalledAppInfo
import com.notexcuse.app.domain.model.ControlledAppState
import com.notexcuse.app.ui.components.AppIconImage
import com.notexcuse.app.ui.components.NeCard
import com.notexcuse.app.ui.components.StatusBadge
import com.notexcuse.app.ui.theme.NeColors

@Composable
fun MyAppsScreen(viewModel: MyAppsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var appToSetup by remember { mutableStateOf<InstalledAppInfo?>(null) }
    var appToModify by remember { mutableStateOf<ControlledAppState?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My Apps",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (state.isFriday) "Friday: one daily limit change allowed per app"
                        else "Daily limits are locked until Friday",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.isFriday) NeColors.Emerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = viewModel::refreshInstalledApps,
                    modifier = Modifier.testTag("myapps_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh installed apps",
                        tint = NeColors.Emerald
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = "Search apps")
                },
                placeholder = { Text("Search installed apps...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("myapps_search_input")
            )
        }

        state.statusMessage?.let { msg ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (state.isError) NeColors.LockedRedSoft else NeColors.EmeraldSoft
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = msg,
                        color = if (state.isError) NeColors.LockedRed else NeColors.Emerald,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::clearFeedback) {
                        Text("OK", color = NeColors.TextPrimary)
                    }
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = NeColors.Emerald
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("SET APP TIME (${state.unconfiguredApps.size})", maxLines = 1) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tab_set_app_time")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("TIME ALREADY SET (${state.configuredApps.size})", maxLines = 1) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tab_time_already_set")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.unconfiguredApps.isEmpty() && !state.isLoading) {
                    item {
                        NeCard {
                            Text(
                                text = "No unconfigured apps found matching your filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(state.unconfiguredApps, key = { it.packageName }) { app ->
                        NeCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconImage(app.packageName, app.appName, 44.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = app.packageName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeColors.TextMuted,
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { appToSetup = app },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeColors.Emerald),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("set_limit_${app.packageName}")
                                ) {
                                    Text("SET LIMIT")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.configuredApps.isEmpty() && !state.isLoading) {
                    item {
                        NeCard {
                            Text(
                                text = "No apps configured yet. Use SET APP TIME to add permanent daily limits.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(state.configuredApps, key = { it.config.packageName }) { item ->
                        ConfiguredAppCard(
                            state = item,
                            isFriday = state.isFriday,
                            timeTamperDetected = state.timeTamperDetected,
                            onFridayChange = { appToModify = item }
                        )
                    }
                }
            }
        }
    }

    appToSetup?.let { target ->
        InitialSetupDialog(
            app = target,
            onDismiss = { appToSetup = null },
            onConfirm = { limitMin, emergencyMin ->
                viewModel.configureApp(target, limitMin, emergencyMin)
                appToSetup = null
                selectedTab = 1
            }
        )
    }

    appToModify?.let { target ->
        FridayModifyDialog(
            appState = target,
            onDismiss = { appToModify = null },
            onConfirm = { newLimit ->
                viewModel.modifyLimitOnFriday(target.config.packageName, newLimit)
                appToModify = null
            }
        )
    }
}

@Composable
private fun ConfiguredAppCard(
    state: ControlledAppState,
    isFriday: Boolean,
    timeTamperDetected: Boolean,
    onFridayChange: () -> Unit
) {
    NeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconImage(state.config.packageName, state.config.appName, 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.config.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Limit: ${Formatters.formatLimitMinutes(state.config.dailyLimitMinutes)}/day • Emergency: ${state.config.emergencyDurationMinutes}m fixed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Used today: ${Formatters.formatDurationCompact(state.usage.usedSeconds)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeColors.TextMuted
                )
            }
            StatusBadge(status = state.status)
        }
        Spacer(Modifier.height(10.dp))
        when {
            timeTamperDetected -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = "Locked due to clock change", tint = NeColors.LockedRed)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Editing paused: clock change detected. Re-sync in Security.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeColors.LockedRed
                    )
                }
            }
            state.canModifyToday -> {
                Button(
                    onClick = onFridayChange,
                    colors = ButtonDefaults.buttonColors(containerColor = NeColors.Emerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("time_change_${state.config.packageName}")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("TIME CHANGE (Friday Only • 1x)")
                }
            }
            isFriday -> {
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Changed Today • Locked Until Next Friday")
                }
            }
            else -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = "Locked until Friday", tint = NeColors.TextMuted)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Locked until Friday. Emergency duration cannot be changed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeColors.TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun InitialSetupDialog(
    app: InstalledAppInfo,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var limitText by remember { mutableStateOf("30") }
    var emergencyMinutes by remember { mutableIntStateOf(Constants.MIN_EMERGENCY_MINUTES) }
    val parsedLimit = limitText.toIntOrNull()
    val limitValid = parsedLimit != null && parsedLimit in 1..1440

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text("Set Permanent Limit: ${app.appName}", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "These rules apply every day. You can only change the daily limit once on Fridays. Emergency duration is permanent.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { input -> limitText = input.filter { it.isDigit() }.take(4) },
                    label = { Text("Daily limit (minutes, 1–1440)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = !limitValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setup_daily_limit_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 60, 120).forEach { preset ->
                        OutlinedButton(
                            onClick = { limitText = preset.toString() },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Text("${preset}m", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Column {
                    Text(
                        text = "Fixed Emergency Duration: $emergencyMinutes min (permanent)",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeColors.Emerald,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = emergencyMinutes.toFloat(),
                        onValueChange = { emergencyMinutes = it.toInt().coerceIn(5, 15) },
                        valueRange = 5f..15f,
                        steps = 9,
                        colors = SliderDefaults.colors(
                            thumbColor = NeColors.Emerald,
                            activeTrackColor = NeColors.Emerald
                        ),
                        modifier = Modifier.testTag("setup_emergency_slider")
                    )
                    Text(
                        text = if (emergencyMinutes == 5) {
                            "5 minutes selected: no 5-minute warning notification will be shown."
                        } else {
                            "$emergencyMinutes minutes selected: a warning will trigger at minute 5 (\"Your emergency time is almost over.\")."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (emergencyMinutes == 5) NeColors.TextMuted else NeColors.WarningOrange
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (limitValid) onConfirm(parsedLimit!!, emergencyMinutes) },
                enabled = limitValid,
                colors = ButtonDefaults.buttonColors(containerColor = NeColors.Emerald),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("setup_confirm_button")
            ) {
                Text("Save Permanently")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun FridayModifyDialog(
    appState: ControlledAppState,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var limitText by remember { mutableStateOf(appState.config.dailyLimitMinutes.toString()) }
    val parsedLimit = limitText.toIntOrNull()
    val valid = parsedLimit != null && parsedLimit in 1..1440

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Friday Limit Change: ${appState.config.appName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "You can modify this app's daily limit once today. After saving, it locks again until next Friday. Emergency duration (${appState.config.emergencyDurationMinutes}m) cannot be changed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { input -> limitText = input.filter { it.isDigit() }.take(4) },
                    label = { Text("New daily limit (minutes)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = !valid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("friday_limit_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (valid) onConfirm(parsedLimit!!) },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = NeColors.Emerald),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("friday_confirm_button")
            ) {
                Text("Update Limit")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}
