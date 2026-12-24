package com.notexcuse.app.ui.blocker

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.notexcuse.app.NotExcuseApplication
import com.notexcuse.app.core.Constants
import com.notexcuse.app.core.Formatters
import com.notexcuse.app.domain.model.ActionResult
import com.notexcuse.app.domain.model.AppStatus
import com.notexcuse.app.domain.model.ControlledAppState
import com.notexcuse.app.service.AppBlockingAccessibilityService
import com.notexcuse.app.ui.components.AppIconImage
import com.notexcuse.app.ui.components.NeCard
import com.notexcuse.app.ui.theme.NeColors
import com.notexcuse.app.ui.theme.NotExcuseTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class BlockedAppActivity : ComponentActivity() {

    private var blockedPackage: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        blockedPackage = intent.getStringExtra(Constants.EXTRA_BLOCKED_PACKAGE).orEmpty()
        AppBlockingAccessibilityService.isBlockerVisible = true
        AppBlockingAccessibilityService.activeBlockedPackage = blockedPackage

        val app = application as NotExcuseApplication

        setContent {
            NotExcuseTheme {
                BackHandler { goHomeAndFinish() }

                BlockerScreen(
                    blockedPackage = blockedPackage,
                    app = app,
                    onGoHome = { goHomeAndFinish() },
                    onEmergencyActivated = {
                        // Return user smoothly to the allowed app after one-time emergency starts
                        clearBlockerVisibility()
                        val launchIntent = packageManager.getLaunchIntentForPackage(blockedPackage)
                        if (launchIntent != null) {
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            runCatching { startActivity(launchIntent) }
                        }
                        finish()
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        blockedPackage = intent.getStringExtra(Constants.EXTRA_BLOCKED_PACKAGE).orEmpty()
        AppBlockingAccessibilityService.isBlockerVisible = true
        AppBlockingAccessibilityService.activeBlockedPackage = blockedPackage
    }

    override fun onStop() {
        clearBlockerVisibility()
        super.onStop()
    }

    private fun clearBlockerVisibility() {
        AppBlockingAccessibilityService.isBlockerVisible = false
        AppBlockingAccessibilityService.activeBlockedPackage = null
    }

    private fun goHomeAndFinish() {
        clearBlockerVisibility()
        val home = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { startActivity(home) }
        finish()
    }
}

@Composable
private fun BlockerScreen(
    blockedPackage: String,
    app: NotExcuseApplication,
    onGoHome: () -> Unit,
    onEmergencyActivated: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<ControlledAppState?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var tick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(blockedPackage, tick) {
        if (blockedPackage.isNotBlank()) {
            val fresh = app.container.repository.getControlledAppSnapshot(blockedPackage)
            state = fresh
            if (fresh != null && fresh.status == AppStatus.ACTIVE) {
                onGoHome()
            }
        }
        delay(1_000L)
        tick += 1L
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeColors.Background)
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val current = state
        if (current != null) {
            AppIconImage(current.config.packageName, current.config.appName, 72.dp)
            Spacer(Modifier.height(16.dp))
        }

        Icon(
            imageVector = if (current?.status == AppStatus.EMERGENCY) Icons.Rounded.Timer else Icons.Rounded.Lock,
            contentDescription = "App locked",
            tint = if (current?.status == AppStatus.EMERGENCY) NeColors.EmergencyBlue else NeColors.LockedRed,
            modifier = Modifier.size(44.dp)
        )

        Spacer(Modifier.height(12.dp))
        Text(
            text = current?.config?.appName ?: "App Locked",
            style = MaterialTheme.typography.headlineLarge,
            color = NeColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = when {
                current == null -> "Daily limit reached."
                current.status == AppStatus.EMERGENCY -> "Emergency Access Active"
                current.emergency.isUsed -> "Locked until 12:00 AM midnight.\nToday's emergency access has already been used."
                else -> "Daily limit (${Formatters.formatLimitMinutes(current.config.dailyLimitMinutes)}) exhausted.\nNo excuses — locked until midnight."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = NeColors.TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        if (current != null) {
            NeCard(
                borderColor = if (current.status == AppStatus.EMERGENCY) NeColors.EmergencyBlue else NeColors.LockedRed
            ) {
                if (current.status == AppStatus.EMERGENCY) {
                    Text(
                        text = Formatters.formatDurationHms(current.emergencyRemainingSeconds),
                        style = MaterialTheme.typography.headlineLarge,
                        color = NeColors.EmergencyBlue,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    if (current.emergency.durationSeconds > Constants.EMERGENCY_WARNING_THRESHOLD_SECONDS &&
                        current.emergencyElapsedSeconds >= Constants.EMERGENCY_WARNING_THRESHOLD_SECONDS
                    ) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = Constants.EMERGENCY_WARNING_MESSAGE,
                            color = NeColors.WarningOrange,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                } else {
                    Text(
                        text = "Used today: ${Formatters.formatDurationCompact(current.usage.usedSeconds)} / ${Formatters.formatLimitMinutes(current.config.dailyLimitMinutes)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeColors.TextPrimary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Emergency allowance: ${current.config.emergencyDurationMinutes} min (1x/day)",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeColors.TextMuted,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        feedback?.let {
            Spacer(Modifier.height(10.dp))
            Text(text = it, color = NeColors.WarningOrange, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(24.dp))

        if (current?.canActivateEmergency == true) {
            Button(
                onClick = {
                    scope.launch {
                        when (val result = app.container.repository.activateEmergency(blockedPackage)) {
                            is ActionResult.Success -> onEmergencyActivated()
                            is ActionResult.Error -> feedback = result.message
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeColors.WarningOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("blocker_start_emergency_button")
            ) {
                Text(
                    text = "Use One-Time Emergency (${current.config.emergencyDurationMinutes} min)",
                    color = NeColors.Background,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        OutlinedButton(
            onClick = onGoHome,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("blocker_go_home_button")
        ) {
            Text("Back to Home Screen", color = NeColors.TextPrimary)
        }
    }
}
