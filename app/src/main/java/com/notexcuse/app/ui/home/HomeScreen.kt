package com.notexcuse.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notexcuse.app.core.AppLanguage
import com.notexcuse.app.core.Constants
import com.notexcuse.app.core.Formatters
import com.notexcuse.app.core.MotivationalQuotes
import com.notexcuse.app.domain.model.AppStatus
import com.notexcuse.app.domain.model.ControlledAppState
import com.notexcuse.app.ui.components.AppIconImage
import com.notexcuse.app.ui.components.MetricPill
import com.notexcuse.app.ui.components.NeCard
import com.notexcuse.app.ui.components.SectionHeader
import com.notexcuse.app.ui.components.StatusBadge
import com.notexcuse.app.ui.theme.NeColors
import com.notexcuse.app.ui.theme.NotoSansBengaliFontFamily

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToMyApps: () -> Unit,
    onNavigateToSecurity: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HeroHeader(
                coreProtected = state.permissions.coreProtectionActive,
                todayDateIso = state.todayDateIso,
                onNavigateToSecurity = onNavigateToSecurity
            )
        }

        item {
            MotivationalMessageCard(
                language = AppLanguage.fromCode(state.preferences.languageCode)
            )
        }

        if (state.preferences.timeTamperDetected) {
            item {
                NeCard(
                    containerColor = NeColors.LockedRedSoft.copy(alpha = 0.65f),
                    borderColor = NeColors.LockedRed.copy(alpha = 0.7f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = "Clock change warning",
                            tint = NeColors.LockedRed
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Clock Change Detected",
                                style = MaterialTheme.typography.titleMedium,
                                color = NeColors.TextPrimary
                            )
                            Text(
                                text = state.preferences.timeTamperReason.ifBlank {
                                    "Friday edits and automatic reset are paused until time is re-synced."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = NeColors.TextSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = viewModel::resyncClockAnchor,
                        modifier = Modifier.testTag("home_resync_clock_button")
                    ) {
                        Text("I Restored Automatic Time • Re-sync")
                    }
                }
            }
        }

        if (!state.permissions.coreProtectionActive) {
            item {
                NeCard(
                    containerColor = NeColors.WarningOrangeSoft.copy(alpha = 0.55f),
                    borderColor = NeColors.WarningOrange.copy(alpha = 0.6f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Protection incomplete",
                            tint = NeColors.WarningOrange
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Protection Needs Attention",
                                style = MaterialTheme.typography.titleMedium,
                                color = NeColors.TextPrimary
                            )
                            Text(
                                text = "Enable Usage Access and Accessibility Service so limits can be tracked and enforced.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeColors.TextSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onNavigateToSecurity,
                        colors = ButtonDefaults.buttonColors(containerColor = NeColors.WarningOrange),
                        modifier = Modifier.testTag("home_fix_protection_button")
                    ) {
                        Text("Review Security Setup", color = NeColors.Background)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = "ACTIVE",
                    value = state.activeCount.toString(),
                    accent = NeColors.Emerald,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "LOCKED",
                    value = state.lockedCount.toString(),
                    accent = NeColors.LockedRed,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = "EMERGENCY",
                    value = state.emergencyCount.toString(),
                    accent = NeColors.EmergencyBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (state.isFriday) {
            item {
                NeCard(
                    containerColor = NeColors.EmeraldSoft.copy(alpha = 0.55f),
                    borderColor = NeColors.Emerald.copy(alpha = 0.6f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "Friday review day",
                            tint = NeColors.Emerald
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Friday Review Day",
                                style = MaterialTheme.typography.titleMedium,
                                color = NeColors.TextPrimary
                            )
                            Text(
                                text = "You can adjust each configured app's daily limit once today. Emergency duration remains permanent.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeColors.TextSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onNavigateToMyApps,
                        colors = ButtonDefaults.buttonColors(containerColor = NeColors.Emerald),
                        modifier = Modifier.testTag("home_friday_review_button")
                    ) {
                        Text("Open My Apps")
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Today's Controlled Apps",
                subtitle = if (state.apps.isEmpty()) "No limits configured yet"
                else "Resets automatically at 12:00 AM • Limits stay saved"
            )
        }

        if (state.apps.isEmpty() && !state.isLoading) {
            item {
                NeCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircleOutline,
                            contentDescription = "Add apps",
                            tint = NeColors.Emerald,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Take Control of Your Screen Time",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Choose installed apps, set a permanent daily limit, and pick a fixed 5–15 minute emergency allowance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onNavigateToMyApps,
                            colors = ButtonDefaults.buttonColors(containerColor = NeColors.Emerald),
                            modifier = Modifier.testTag("home_add_first_app_button")
                        ) {
                            Text("Configure My Apps")
                        }
                    }
                }
            }
        } else {
            items(state.apps, key = { it.config.packageName }) { appState ->
                ControlledAppLiveCard(appState)
            }
        }
    }
}

@Composable
private fun HeroHeader(
    coreProtected: Boolean,
    todayDateIso: String,
    onNavigateToSecurity: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        NeColors.SurfaceElevated,
                        if (coreProtected) NeColors.EmeraldSoft.copy(alpha = 0.7f)
                        else NeColors.Surface
                    )
                )
            )
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = Constants.APP_NAME,
                        style = MaterialTheme.typography.headlineLarge,
                        color = NeColors.TextPrimary
                    )
                    Text(
                        text = Constants.APP_TAGLINE,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeColors.Emerald
                    )
                }
                OutlinedButton(
                    onClick = onNavigateToSecurity,
                    modifier = Modifier.testTag("home_protection_badge")
                ) {
                    Icon(
                        imageVector = if (coreProtected) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                        contentDescription = "Protection status",
                        tint = if (coreProtected) NeColors.Emerald else NeColors.WarningOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (coreProtected) "PROTECTED" else "SETUP",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (coreProtected) NeColors.Emerald else NeColors.WarningOrange
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = Constants.APP_PHILOSOPHY,
                style = MaterialTheme.typography.bodySmall,
                color = NeColors.TextSecondary
            )
            if (todayDateIso.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Today: $todayDateIso",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeColors.TextMuted
                )
            }
        }
    }
}

@Composable
private fun MotivationalMessageCard(language: AppLanguage) {
    val isBengali = language == AppLanguage.BENGALI
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        NeColors.SurfaceElevated,
                        NeColors.EmeraldSoft.copy(alpha = 0.35f)
                    )
                )
            )
            .testTag("home_motivational_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(NeColors.Emerald)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.FormatQuote,
                        contentDescription = null,
                        tint = NeColors.Emerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = MotivationalQuotes.title(language),
                        fontFamily = if (isBengali) NotoSansBengaliFontFamily else null,
                        style = MaterialTheme.typography.labelLarge,
                        color = NeColors.Emerald
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = MotivationalQuotes.body(language),
                    fontFamily = if (isBengali) NotoSansBengaliFontFamily else null,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = if (isBengali) 22.sp else 20.sp,
                    color = NeColors.TextPrimary
                )
            }
        }
    }
}

@Composable
private fun ControlledAppLiveCard(state: ControlledAppState) {
    val progress = if (state.status == AppStatus.EMERGENCY && state.emergency.durationSeconds > 0L) {
        (state.emergencyRemainingSeconds.toFloat() / state.emergency.durationSeconds.toFloat()).coerceIn(0f, 1f)
    } else if (state.usage.dailyLimitSeconds > 0L) {
        (state.usage.usedSeconds.toFloat() / state.usage.dailyLimitSeconds.toFloat()).coerceIn(0f, 1f)
    } else 1f

    val accentColor = when (state.status) {
        AppStatus.ACTIVE -> NeColors.Emerald
        AppStatus.WARNING -> NeColors.WarningOrange
        AppStatus.EMERGENCY -> NeColors.EmergencyBlue
        AppStatus.LOCKED -> NeColors.LockedRed
    }

    NeCard(
        borderColor = accentColor.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconImage(
                packageName = state.config.packageName,
                contentDescription = state.config.appName,
                size = 44.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.config.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                val detail = when (state.status) {
                    AppStatus.EMERGENCY -> "Emergency left: ${Formatters.formatDurationHms(state.emergencyRemainingSeconds)}"
                    AppStatus.LOCKED -> if (state.emergency.isUsed) {
                        "Locked until midnight • Emergency used"
                    } else {
                        "Locked • ${state.config.emergencyDurationMinutes}m emergency ready"
                    }
                    else -> "${Formatters.formatDurationCompact(state.usage.remainingSeconds)} left of ${Formatters.formatLimitMinutes(state.config.dailyLimitMinutes)}"
                }
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (state.status == AppStatus.LOCKED || state.status == AppStatus.EMERGENCY) accentColor
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusBadge(status = state.status)
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accentColor,
            trackColor = NeColors.SurfaceElevated
        )
        if (state.status == AppStatus.EMERGENCY &&
            state.emergency.durationSeconds > Constants.EMERGENCY_WARNING_THRESHOLD_SECONDS &&
            state.emergencyElapsedSeconds >= Constants.EMERGENCY_WARNING_THRESHOLD_SECONDS
        ) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = "Emergency warning",
                    tint = NeColors.WarningOrange,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = Constants.EMERGENCY_WARNING_MESSAGE,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NeColors.WarningOrange
                )
            }
        } else if (state.status == AppStatus.LOCKED) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = NeColors.LockedRed,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Used: ${Formatters.formatDurationCompact(state.usage.usedSeconds)} / ${Formatters.formatLimitMinutes(state.config.dailyLimitMinutes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeColors.TextMuted
                )
            }
        }
    }
}
