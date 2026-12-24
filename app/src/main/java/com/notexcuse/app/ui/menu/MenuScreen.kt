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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.notexcuse.app.core.AppLanguage
import com.notexcuse.app.core.Constants
import com.notexcuse.app.core.DeveloperContactHelper
import com.notexcuse.app.core.Formatters
import com.notexcuse.app.core.ThirdPartyLicenses
import com.notexcuse.app.domain.model.UserPreferences
import com.notexcuse.app.domain.repository.NotExcuseRepository
import com.notexcuse.app.ui.components.NeCard
import com.notexcuse.app.ui.theme.NeColors
import com.notexcuse.app.ui.theme.NotoSansBengaliFontFamily
import kotlinx.coroutines.launch

private enum class MenuSubPage {
    ROOT,
    SETTINGS,
    HISTORY,
    PRIVACY,
    TERMS,
    HELP,
    LICENSES,
    ABOUT,
    DEVELOPER;

    fun title(lang: AppLanguage): String = when (this) {
        ROOT -> if (lang == AppLanguage.BENGALI) "মেনু" else "Menu"
        SETTINGS -> if (lang == AppLanguage.BENGALI) "সেটিংস" else "Settings"
        HISTORY -> if (lang == AppLanguage.BENGALI) "ব্যবহার ও পরিবর্তনের ইতিহাস" else "Usage & Modification History"
        PRIVACY -> if (lang == AppLanguage.BENGALI) "গোপনীয়তা নীতি" else "Privacy Policy"
        TERMS -> if (lang == AppLanguage.BENGALI) "শর্তাবলি ও সীমাবদ্ধতা" else "Terms & Conditions"
        HELP -> if (lang == AppLanguage.BENGALI) "হেল্প ও ব্যবহারকারী গাইড" else "Help & User Guide"
        LICENSES -> if (lang == AppLanguage.BENGALI) "ওপেন সোর্স লাইসেন্স" else "Open Source Licenses"
        ABOUT -> if (lang == AppLanguage.BENGALI) "NOT EXCUSE সম্পর্কে" else "About NOT EXCUSE"
        DEVELOPER -> if (lang == AppLanguage.BENGALI) "ডেভেলপার যোগাযোগ" else "Developer Contact"
    }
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
    val language = AppLanguage.fromCode(prefs.languageCode)
    val isBn = language == AppLanguage.BENGALI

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
                        contentDescription = if (isBn) "ফিরে যান" else "Back to Menu",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text = activePage.title(language),
                fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            if (activePage == MenuSubPage.ROOT) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NeColors.EmeraldSoft,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeColors.Emerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        when (activePage) {
            MenuSubPage.ROOT -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        MenuRowItem(
                            title = if (isBn) "সেটিংস ও ভাষা" else "Settings & Language",
                            subtitle = if (isBn) "ভাষা: বাংলা • নোটিফিকেশন ও অ্যালার্ট" else "Language: English • Alerts & lock screen",
                            icon = Icons.Rounded.Settings,
                            isBn = isBn,
                            testTag = "menu_settings"
                        ) { activePage = MenuSubPage.SETTINGS }
                    }
                    item {
                        MenuRowItem(
                            title = if (isBn) "হেল্প ও ব্যবহারকারী গাইড" else "Help & User Guide",
                            subtitle = if (isBn) "সার্চযোগ্য বাংলা ও ইংরেজি গাইড ও FAQ" else "Searchable bilingual guide & FAQ",
                            icon = Icons.AutoMirrored.Rounded.HelpOutline,
                            isBn = isBn,
                            testTag = "menu_help"
                        ) { activePage = MenuSubPage.HELP }
                    }
                    item {
                        MenuRowItem(
                            title = if (isBn) "অ্যাপ পারমিশন" else "App Permissions",
                            subtitle = if (isBn) "Usage Access, Accessibility ও Device Policy" else "Review Usage Access, Accessibility & Device Policy",
                            icon = Icons.Rounded.Security,
                            isBn = isBn,
                            testTag = "menu_permissions",
                            onClick = onNavigateToSecurity
                        )
                    }
                    item {
                        MenuRowItem(
                            title = if (isBn) "ব্যবহারের ইতিহাস" else "Usage History",
                            subtitle = if (isBn) "স্থায়ী সীমা, শুক্রবার এডিট ও ইমার্জেন্সি লগ" else "Permanent limits, Friday edits & emergency log",
                            icon = Icons.Rounded.History,
                            isBn = isBn,
                            testTag = "menu_history"
                        ) { activePage = MenuSubPage.HISTORY }
                    }
                    item {
                        MenuRowItem(
                            title = if (isBn) "গোপনীয়তা নীতি" else "Privacy Policy",
                            subtitle = if (isBn) "লোকাল ডেটা ও জিরো টেলিমেট্রি নীতি" else "On-device storage & zero telemetry policy",
                            icon = Icons.Rounded.Description,
                            isBn = isBn,
                            testTag = "menu_privacy"
                        ) { activePage = MenuSubPage.PRIVACY }
                    }
                    item {
                        MenuRowItem(
                            title = if (isBn) "শর্তাবলি ও সীমাবদ্ধতা" else "Terms & Conditions",
                            subtitle = if (isBn) "ব্যবহারের নিয়ম ও Android সীমাবদ্ধতা" else "Usage rules & Android limitation notice",
                            icon = Icons.Rounded.Gavel,
                            isBn = isBn,
                            testTag = "menu_terms"
                        ) { activePage = MenuSubPage.TERMS }
                    }
                    item {
                        MenuRowItem(
                            title = if (isBn) "ওপেন সোর্স লাইসেন্স" else "Open Source Licenses",
                            subtitle = if (isBn) "তৃতীয় পক্ষের লাইব্রেরি ও ফন্ট লাইসেন্স" else "Third-party libraries and bundled fonts",
                            icon = Icons.Rounded.Code,
                            isBn = isBn,
                            testTag = "menu_licenses"
                        ) { activePage = MenuSubPage.LICENSES }
                    }
                    item {
                        MenuRowItem(
                            title = if (isBn) "NOT EXCUSE সম্পর্কে" else "About NOT EXCUSE",
                            subtitle = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) • ${Constants.APP_TAGLINE}",
                            icon = Icons.Rounded.Info,
                            isBn = isBn,
                            testTag = "menu_about"
                        ) { activePage = MenuSubPage.ABOUT }
                    }
                    item {
                        MenuRowItem(
                            title = if (isBn) "ডেভেলপার যোগাযোগ" else "Developer Contact",
                            subtitle = "WhatsApp ${Constants.DEVELOPER_WHATSAPP_NUMBER}",
                            icon = Icons.Rounded.SupportAgent,
                            isBn = isBn,
                            testTag = "menu_developer"
                        ) { activePage = MenuSubPage.DEVELOPER }
                    }
                }
            }

            MenuSubPage.SETTINGS -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        NeCard(borderColor = NeColors.Emerald.copy(alpha = 0.45f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = NeColors.Emerald)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isBn) "ভাষা নির্বাচন (Language)" else "App Language",
                                        fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isBn) "রিস্টার্টের পরও নির্বাচিত ভাষা সংরক্ষিত থাকে।" else "Your choice is saved after restarting the app.",
                                        fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AppLanguage.entries.forEach { option ->
                                    val selected = option == language
                                    if (selected) {
                                        Button(
                                            onClick = { scope.launch { repository.updateLanguageCode(option.code) } },
                                            colors = ButtonDefaults.buttonColors(containerColor = NeColors.Emerald),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("lang_select_${option.code}")
                                        ) {
                                            Text(
                                                text = option.nativeLabel,
                                                fontFamily = if (option == AppLanguage.BENGALI) NotoSansBengaliFontFamily else null,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { scope.launch { repository.updateLanguageCode(option.code) } },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("lang_select_${option.code}")
                                        ) {
                                            Text(
                                                text = option.nativeLabel,
                                                fontFamily = if (option == AppLanguage.BENGALI) NotoSansBengaliFontFamily else null,
                                                color = NeColors.TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        ToggleCard(
                            title = if (isBn) "নোটিফিকেশন" else "Notifications",
                            description = if (isBn) "লক অ্যালার্ট, ৫ মিনিটের ইমার্জেন্সি ওয়ার্নিং ও রিমাইন্ডার দেখাবে।" else "Show lock notices, 5-minute emergency warnings, and alerts.",
                            checked = prefs.notificationsEnabled,
                            icon = Icons.Rounded.Notifications,
                            isBn = isBn,
                            onCheckedChange = { scope.launch { repository.updateNotificationsEnabled(it) } }
                        )
                    }
                    item {
                        ToggleCard(
                            title = if (isBn) "শুক্রবার রিভিউ রিমাইন্ডার" else "Friday Review Reminders",
                            description = if (isBn) "শুক্রবার সকালে দৈনিক সীমা বদলানোর সুযোগের রিমাইন্ডার পাঠাবে।" else "Send a reminder on Friday mornings that limits can be adjusted once.",
                            checked = prefs.fridayReminderEnabled,
                            icon = Icons.Rounded.Notifications,
                            isBn = isBn,
                            onCheckedChange = { scope.launch { repository.updateFridayReminderEnabled(it) } }
                        )
                    }
                    item {
                        ToggleCard(
                            title = if (isBn) "স্ট্রিক্ট লক স্ক্রিন" else "Strict Lock Screen",
                            description = if (isBn) "লক করা অ্যাপ খোলার সাথে সাথে Accessibility দিয়ে ব্লক স্ক্রিন দেখাবে।" else "Immediately show the NOT EXCUSE lock screen via Accessibility when a locked app opens.",
                            checked = prefs.strictLockScreenEnabled,
                            icon = Icons.Rounded.Security,
                            isBn = isBn,
                            onCheckedChange = { scope.launch { repository.updateStrictLockScreenEnabled(it) } }
                        )
                    }
                    item {
                        ToggleCard(
                            title = if (isBn) "সময় পরিবর্তন সতর্কবার্তা" else "Clock Tampering Alerts",
                            description = if (isBn) "তারিখ, সময় বা টাইমজোন পরিবর্তন হলে সতর্ক করবে ও শুক্রবারের এডিট থামাবে।" else "Warn and pause Friday edits when device date, time, or timezone shifts unexpectedly.",
                            checked = prefs.tamperWarningEnabled,
                            icon = Icons.Rounded.Security,
                            isBn = isBn,
                            onCheckedChange = { scope.launch { repository.updateTamperWarningEnabled(it) } }
                        )
                    }
                    item {
                        MenuRowItem(
                            title = if (isBn) "হেল্প ও ব্যবহারকারী গাইড খুলুন" else "Open Help & User Guide",
                            subtitle = if (isBn) "পারমিশন, ইমার্জেন্সি ও ট্রাবলশুটিং গাইড" else "Permissions, emergency rules & troubleshooting",
                            icon = Icons.AutoMirrored.Rounded.HelpOutline,
                            isBn = isBn,
                            testTag = "settings_open_help"
                        ) { activePage = MenuSubPage.HELP }
                    }
                }
            }

            MenuSubPage.HELP -> {
                HelpCenterContent(language = language)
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
                                    text = if (isBn) "এখনো কোনো লিমিট সেটআপ, শুক্রবারের পরিবর্তন বা ইমার্জেন্সি লগ নেই।"
                                    else "No limit setups, Friday changes, or emergency sessions recorded yet.",
                                    fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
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
                    title = if (isBn) "১০০% লোকাল গোপনীয়তা" else "100% Local Privacy",
                    isBn = isBn,
                    paragraphs = if (isBn) listOf(
                        "আপনার সব দৈনিক সীমা, ব্যবহারের হিসাব, ইমার্জেন্সি কাউন্টডাউন, ভাষা নির্বাচন এবং সিকিউরিটি লগ কেবল আপনার ডিভাইসেই Room ও DataStore-এ সংরক্ষিত থাকে।",
                        "NOT EXCUSE কোনো ব্যবহারের ডেটা বা ব্যক্তিগত তথ্য বাইরের কোনো সার্ভারে পাঠায় না। লোকাল এনফোর্সমেন্ট ডেটার জন্য ক্লাউড ব্যাকআপ বন্ধ রাখা হয়েছে।",
                        "AccessibilityService strictly canRetrieveWindowContent=\"false\" হিসেবে কনফিগার করা হয়েছে এবং কেবল ফোরগ্রাউন্ড প্যাকেজ পরিবর্তনের নাম শনাক্ত করে।"
                    ) else listOf(
                        "All configured daily limits, usage totals, emergency countdowns, language settings, and security logs are stored exclusively on your device using Room and DataStore.",
                        "NOT EXCUSE does not upload app usage data, personal information, or logs to external servers. Cloud backup and device transfer are disabled for local enforcement data.",
                        "The AccessibilityService is strictly configured with canRetrieveWindowContent=\"false\" and only reads the foreground package name on window transitions."
                    )
                )
            }

            MenuSubPage.TERMS -> {
                InfoPage(
                    title = if (isBn) "ব্যবহারের নিয়ম ও Android সীমাবদ্ধতা" else "Rules & Android Platform Notice",
                    isBn = isBn,
                    paragraphs = if (isBn) listOf(
                        "দৈনিক সীমা প্রতিদিন কার্যকর হয় এবং রাত ১২:০০টায় সংরক্ষিত সীমা না মুছেই ব্যবহার শূন্য থেকে শুরু হয়। পরিবর্তন কেবল শুক্রবারে প্রতি অ্যাপে একবার অনুমোদিত।",
                        "ইমার্জেন্সি সময় (৫–১৫ মিনিট) প্রথম সেটআপেই স্থায়ীভাবে নির্ধারিত হয় এবং স্বাভাবিক সীমা শেষ হলে দিনে একবার ব্যবহারযোগ্য।",
                        "সাধারণ Android ফোনে কোনো অ্যাপই আনবাইপাসেবল ব্লকিংয়ের গ্যারান্টি দিতে পারে না। ব্যবহারকারী চাইলে Settings থেকে Force Stop বা পারমিশন বন্ধ করতে পারেন।"
                    ) else listOf(
                        "Daily limits apply every day and reset at midnight without deleting your saved limits. Once-per-app limit edits are permitted only on Fridays.",
                        "Emergency duration (5–15 minutes) is fixed permanently during initial setup and may be used once per app per day after its normal limit is exhausted.",
                        "On standard consumer Android phones, no app can guarantee impossible-to-bypass blocking. Users retain OS-level control over force-stopping, revoking permissions, or uninstalling unless explicit Device Owner provisioning is configured."
                    )
                )
            }

            MenuSubPage.LICENSES -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ThirdPartyLicenses.items, key = { it.library }) { lic ->
                        NeCard {
                            Text(
                                text = lic.library,
                                style = MaterialTheme.typography.titleMedium,
                                color = NeColors.Emerald
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = lic.license,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeColors.WarningOrange
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = lic.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            MenuSubPage.ABOUT -> {
                InfoPage(
                    title = "${Constants.APP_NAME} v${BuildConfig.VERSION_NAME}",
                    isBn = isBn,
                    paragraphs = listOf(
                        "Version: ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                        "Package: ${BuildConfig.APPLICATION_ID}",
                        Constants.APP_TAGLINE,
                        Constants.APP_PHILOSOPHY,
                        if (isBn) {
                            "Kotlin, Jetpack Compose, Room, DataStore, WorkManager, UsageStatsManager এবং ন্যূনতম AccessibilityService ব্যবহার করে নেটিভ Android অ্যাপ হিসেবে নির্মিত।"
                        } else {
                            "Built natively with Kotlin, Jetpack Compose, Room, DataStore, WorkManager, UsageStatsManager, and minimal AccessibilityService integration."
                        }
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
                                text = if (isBn) "সাহায্য বা মতামতের জন্য যোগাযোগ করুন" else "Need Help or Have Feedback?",
                                fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isBn) "সরাসরি WhatsApp-এ ডেভেলপারের সাথে যোগাযোগ করুন।"
                                else "Reach the developer directly on WhatsApp.",
                                fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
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
                                Text(if (isBn) "WhatsApp সাপোর্ট খুলুন" else "Open WhatsApp Support")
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
    isBn: Boolean,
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
                    fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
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
    isBn: Boolean,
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
                Text(
                    title,
                    fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    description,
                    fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun InfoPage(
    title: String,
    isBn: Boolean,
    paragraphs: List<String>
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NeCard {
                Text(
                    title,
                    fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
                    style = MaterialTheme.typography.titleLarge,
                    color = NeColors.Emerald
                )
                Spacer(Modifier.height(10.dp))
                paragraphs.forEachIndexed { idx, text ->
                    Text(
                        text = text,
                        fontFamily = if (isBn) NotoSansBengaliFontFamily else null,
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
