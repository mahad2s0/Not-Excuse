package com.notexcuse.app.core

data class HelpItem(
    val id: String,
    val questionBn: String,
    val answerBn: String,
    val questionEn: String,
    val answerEn: String
) {
    fun question(lang: AppLanguage) = if (lang == AppLanguage.BENGALI) questionBn else questionEn
    fun answer(lang: AppLanguage) = if (lang == AppLanguage.BENGALI) answerBn else answerEn
    fun matches(query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return questionBn.lowercase().contains(q) ||
            answerBn.lowercase().contains(q) ||
            questionEn.lowercase().contains(q) ||
            answerEn.lowercase().contains(q)
    }
}

data class HelpSection(
    val id: String,
    val code: String,
    val titleBn: String,
    val titleEn: String,
    val items: List<HelpItem>
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.BENGALI) "$code. $titleBn" else "$code. $titleEn"
}

object HelpCenterData {
    val sections: List<HelpSection> = listOf(
        HelpSection(
            id = "getting_started",
            code = "A",
            titleBn = "শুরু করা (Getting Started)",
            titleEn = "Getting Started",
            items = listOf(
                HelpItem(
                    id = "gs_what",
                    questionBn = "NOT EXCUSE কী?",
                    answerBn = "NOT EXCUSE একটি আত্ম-নিয়ন্ত্রণ অ্যাপ যা আপনার নির্বাচিত প্রতিটি অ্যাপের জন্য স্থায়ী দৈনিক ব্যবহারের সীমা নির্ধারণ করে। সীমা শেষ হলে অ্যাপটি রাত ১২:০০টা পর্যন্ত লক থাকে।",
                    questionEn = "What is NOT EXCUSE?",
                    answerEn = "NOT EXCUSE is a self-discipline app that enforces permanent daily usage limits per installed app. Once an app's daily limit is exhausted, it stays locked until midnight (12:00 AM)."
                ),
                HelpItem(
                    id = "gs_how",
                    questionBn = "অ্যাপটি কীভাবে ব্যবহার করবেন?",
                    answerBn = "১. Security ট্যাবে গিয়ে প্রয়োজনীয় পারমিশন চালু করুন।\n২. My Apps → SET APP TIME এ গিয়ে অ্যাপ বেছে নিন।\n৩. দৈনিক সময়সীমা ও স্থায়ী ইমার্জেন্সি সময় (৫–১৫ মিনিট) নির্ধারণ করে সেভ করুন।\n৪. Home ট্যাবে লাইভ সময় ও লক স্ট্যাটাস দেখুন।",
                    questionEn = "How do I use the application?",
                    answerEn = "1. Open Security and grant the required permissions.\n2. Go to My Apps → SET APP TIME and pick an app.\n3. Set its daily limit and permanent emergency duration (5–15 minutes).\n4. Track live remaining time and locked states from Home."
                ),
                HelpItem(
                    id = "gs_perms",
                    questionBn = "প্রয়োজনীয় পারমিশন কীভাবে দেবেন?",
                    answerBn = "Security ট্যাবে প্রতিটি পারমিশনের পাশে বাটন রয়েছে:\n• Usage Access → Allow usage tracking\n• Accessibility Service → ডিসক্লোজার পড়ে Agree & Open Settings চাপুন এবং NOT EXCUSE চালু করুন\n• Notifications → অ্যালার্ট ও ওয়ার্নিংয়ের জন্য অনুমতি দিন\n• Battery Optimization → Unrestricted নির্বাচন করুন।",
                    questionEn = "How do I grant necessary permissions?",
                    answerEn = "Open the Security tab and tap each permission card:\n• Usage Access → Enable usage tracking\n• Accessibility Service → Review disclosure, tap Agree & Open Settings, and turn on NOT EXCUSE\n• Notifications → Allow alerts and 5-minute warnings\n• Battery Optimization → Allow Unrestricted background operation."
                )
            )
        ),
        HelpSection(
            id = "time_management",
            code = "B",
            titleBn = "অ্যাপ সময় ব্যবস্থাপনা",
            titleEn = "App Time Management",
            items = listOf(
                HelpItem(
                    id = "tm_find",
                    questionBn = "ইনস্টল করা অ্যাপ কীভাবে খুঁজবেন?",
                    answerBn = "My Apps ট্যাবে উপরের সার্চ বারে অ্যাপের নাম লিখে খুঁজুন। SET APP TIME ট্যাবে যেসব অ্যাপে এখনো সীমা দেওয়া হয়নি সেগুলো দেখায়।",
                    questionEn = "How do I find installed applications?",
                    answerEn = "Open My Apps and use the search box at the top to filter installed apps by name. The SET APP TIME tab lists apps that do not have a limit yet."
                ),
                HelpItem(
                    id = "tm_limit",
                    questionBn = "প্রতিটি অ্যাপের জন্য আলাদা সীমা কীভাবে দেবেন?",
                    answerBn = "যেকোনো অ্যাপের পাশে SET LIMIT চাপুন, ১–১৪৪০ মিনিটের মধ্যে দৈনিক সীমা দিন (বা ১৫/৩০/৬০/১২০ মিনিট প্রিসেট ব্যবহার করুন), এরপর ৫–১৫ মিনিটের স্থায়ী ইমার্জেন্সি সময় নির্বাচন করে Save Permanently চাপুন।",
                    questionEn = "How do I set individual daily usage limits?",
                    answerEn = "Tap SET LIMIT beside any app, choose a daily limit between 1 and 1440 minutes (or use a preset), pick a fixed emergency duration (5–15 minutes), and tap Save Permanently."
                ),
                HelpItem(
                    id = "tm_countdown",
                    questionBn = "কাউন্টডাউন কীভাবে কাজ করে?",
                    answerBn = "আপনি যখন সীমাবদ্ধ অ্যাপটি সামনে (স্ক্রিন চালু রেখে) ব্যবহার করেন, তখন কেবল সেই অ্যাপের সময় কমে। স্ক্রিন বন্ধ থাকলে বা অন্য অ্যাপে গেলে গণনা বন্ধ থাকে। প্রতিদিন রাত ১২:০০টায় ব্যবহার শূন্য থেকে শুরু হয়, কিন্তু আপনার সেট করা সীমা মুছে যায় না।",
                    questionEn = "How does the countdown work?",
                    answerEn = "Time counts down only while the configured app is actively open with the screen on. Switching away or turning off the screen pauses counting. At midnight (12:00 AM), daily usage resets without deleting your saved limits."
                ),
                HelpItem(
                    id = "tm_expiry",
                    questionBn = "সময় শেষ হলে কী হয়?",
                    answerBn = "দৈনিক সীমা শেষ হওয়ার সাথে সাথে অ্যাপটি LOCKED হয়ে যায় এবং ব্লক স্ক্রিন দেখায়। চাইলে দিনে একবার নির্ধারিত ইমার্জেন্সি সময় ব্যবহার করতে পারবেন, নইলে রাত ১২:০০টা পর্যন্ত লক থাকবে।",
                    questionEn = "What happens when the time expires?",
                    answerEn = "The app immediately transitions to LOCKED and displays the block screen. You may use its one-time emergency access for the day if needed; otherwise it stays locked until midnight."
                ),
                HelpItem(
                    id = "tm_view",
                    questionBn = "আগে সেট করা অ্যাপগুলো কোথায় দেখবেন?",
                    answerBn = "My Apps → TIME ALREADY SET ট্যাবে এবং Home ড্যাশবোর্ডে সব কনফিগার করা অ্যাপ, ব্যবহৃত সময় এবং লক/অ্যাক্টিভ স্ট্যাটাস দেখা যায়।",
                    questionEn = "How do I view already configured applications?",
                    answerEn = "Go to My Apps → TIME ALREADY SET or check the Home dashboard to see every configured app, remaining time, and live status."
                )
            )
        ),
        HelpSection(
            id = "friday",
            code = "C",
            titleBn = "শুক্রবার সময় পরিবর্তন",
            titleEn = "Friday Adjustment",
            items = listOf(
                HelpItem(
                    id = "fr_rule",
                    questionBn = "সাপ্তাহিক শুক্রবার পরিবর্তনের নিয়ম কী?",
                    answerBn = "অস্থির সিদ্ধান্ত রোধ করতে দৈনিক সীমা কেবল শুক্রবারে পরিবর্তন করা যায়। প্রতি শুক্রবারে প্রতিটি অ্যাপের সীমা সর্বোচ্চ একবার পরিবর্তন করা সম্ভব। ইমার্জেন্সি সময় (৫–১৫ মিনিট) স্থায়ী—তা শুক্রবারেও পরিবর্তন করা যায় না।",
                    questionEn = "How does the weekly Friday adjustment work?",
                    answerEn = "To prevent impulsive edits, daily limits can only be changed on Fridays—once per app per Friday. The emergency duration (5–15 minutes) is permanent and never editable."
                ),
                HelpItem(
                    id = "fr_change",
                    questionBn = "আগের সেট করা সময় কীভাবে বদলাবেন?",
                    answerBn = "শুক্রবারে My Apps → TIME ALREADY SET ট্যাবে যান এবং সংশ্লিষ্ট অ্যাপে TIME CHANGE বাটন চাপুন। নতুন দৈনিক সীমা সেভ করলে সেটি পরের শুক্রবার পর্যন্ত আবার লক হয়ে যাবে।",
                    questionEn = "How do I change a previously configured limit?",
                    answerEn = "On Friday, open My Apps → TIME ALREADY SET and tap TIME CHANGE on the app card. Once saved, it locks again until next Friday."
                ),
                HelpItem(
                    id = "fr_ignore",
                    questionBn = "শুক্রবারের নোটিফিকেশন উপেক্ষা করলে কী হবে?",
                    answerBn = "কোনো সমস্যা নেই। আপনার আগের সব দৈনিক সীমা স্বাভাবিকভাবেই চলতে থাকবে। পরিবর্তন না করলে পরের শুক্রবার আবার সুযোগ পাবেন।",
                    questionEn = "What happens if I ignore the Friday notification?",
                    answerEn = "Nothing breaks—your existing daily limits simply continue unchanged. You will get another chance to adjust them next Friday."
                )
            )
        ),
        HelpSection(
            id = "emergency",
            code = "D",
            titleBn = "ইমার্জেন্সি অ্যাক্সেস",
            titleEn = "Emergency Access",
            items = listOf(
                HelpItem(
                    id = "em_how",
                    questionBn = "ইমার্জেন্সি অ্যাক্সেস কীভাবে কাজ করে?",
                    answerBn = "কোনো অ্যাপের স্বাভাবিক দৈনিক সীমা শেষ হয়ে লক হলে, জরুরি প্রয়োজনে ব্লক স্ক্রিন থেকে ইমার্জেন্সি অ্যাক্সেস চালু করতে পারবেন। অ্যাপ বন্ধ করলে বা ফোন রিস্টার্ট করলেও কাউন্টডাউন চালু থাকে।",
                    questionEn = "How does emergency access work?",
                    answerEn = "After an app's normal daily limit is exhausted and locked, you can start its emergency access from the lock screen. The countdown persists even if you close the app or reboot the phone."
                ),
                HelpItem(
                    id = "em_config",
                    questionBn = "একবার কনফিগার করার নিয়ম কী?",
                    answerBn = "অ্যাপ প্রথমবার সেট করার সময়ই ৫ থেকে ১৫ মিনিটের মধ্যে একটি নির্দিষ্ট ইমার্জেন্সি সময় বেছে নিতে হয়। এটি স্থায়ী এবং পরে বদলানো যায় না।",
                    questionEn = "What is the one-time emergency configuration?",
                    answerEn = "During initial setup, you choose a fixed emergency duration between 5 and 15 minutes for each app. This value is permanent and cannot be modified later."
                ),
                HelpItem(
                    id = "em_once",
                    questionBn = "দিনে একবারের নিয়মটি কী?",
                    answerBn = "একটি অ্যাপের জন্য প্রতিদিন (রাত ১২:০০টার আগে) কেবল একবার ইমার্জেন্সি অ্যাক্সেস নেওয়া যায়। এটি অন্য অ্যাপের ইমার্জেন্সি ব্যবহারে প্রভাব ফেলে না।",
                    questionEn = "What is the one-emergency-per-app-per-day rule?",
                    answerEn = "Each app gets at most one emergency session per calendar day, independent of other apps. Availability resets automatically at midnight."
                ),
                HelpItem(
                    id = "em_warning",
                    questionBn = "৫ মিনিটের ওয়ার্নিং ও অটো-টাইমআউট কীভাবে কাজ করে?",
                    answerBn = "আপনি যদি ৫ মিনিটের বেশি (যেমন ৬–১৫ মিনিট) ইমার্জেন্সি সময় বেছে নেন, তবে ঠিক ৫ম মিনিটে ওয়ার্নিং আসবে: \"Your emergency time is almost over.\"। যদি ঠিক ৫ মিনিট বেছে নেন, তবে ওয়ার্নিং দেখানো হবে না। সময় শেষ হলেই অ্যাপ স্বয়ংক্রিয়ভাবে আবার লক হয়ে যাবে।",
                    questionEn = "How do the 5-minute warning and automatic timeout work?",
                    answerEn = "If the selected emergency duration is longer than 5 minutes (6–15m), a warning fires at minute 5 (\"Your emergency time is almost over.\"). If it is exactly 5 minutes, no warning is shown. Once the duration ends, the app automatically re-locks."
                ),
                HelpItem(
                    id = "em_reuse",
                    questionBn = "একই দিনে কি আবার ইমার্জেন্সি ব্যবহার করা যাবে?",
                    answerBn = "না। একবার ব্যবহার করার পর একই দিনে সেই অ্যাপে আর ইমার্জেন্সি চালু করা যাবে না; রাত ১২:০০টায় রিসেট হবে।",
                    questionEn = "Can emergency access be reused on the same day?",
                    answerEn = "No. Once used or expired, emergency access cannot be reactivated for that same app until midnight."
                )
            )
        ),
        HelpSection(
            id = "security",
            code = "E",
            titleBn = "নিরাপত্তা ও পারমিশন",
            titleEn = "Security & Permissions",
            items = listOf(
                HelpItem(
                    id = "sec_usage",
                    questionBn = "Usage Access কেন প্রয়োজন?",
                    answerBn = "কোন অ্যাপটি স্ক্রিনে চলছে তা সঠিকভাবে গণনা করার জন্য Usage Access দরকার। এটি না থাকলে ব্যবহারের সময় ট্র্যাক করা যাবে না।",
                    questionEn = "Why is Usage Access required?",
                    answerEn = "Usage Access lets NOT EXCUSE measure active foreground time per app accurately when Accessibility transitions are unavailable."
                ),
                HelpItem(
                    id = "sec_a11y",
                    questionBn = "Accessibility Service কেন প্রয়োজন?",
                    answerBn = "কোনো লক করা অ্যাপ খোলার সাথে সাথেই ব্লক স্ক্রিন দেখানোর জন্য এটি ব্যবহৃত হয়। এটি স্ক্রিনের কোনো লেখা, মেসেজ, পাসওয়ার্ড বা কীস্ট্রোক পড়ে না (canRetrieveWindowContent=\"false\")।",
                    questionEn = "Why is Accessibility Service required?",
                    answerEn = "AccessibilityService detects foreground package changes immediately so the lock screen appears as soon as a locked app opens. It does NOT read screen text, messages, passwords, or keystrokes (canRetrieveWindowContent=\"false\")."
                ),
                HelpItem(
                    id = "sec_restricted",
                    questionBn = "Android 13/14/15+ এ Restricted Settings কীভাবে চালু করবেন?",
                    answerBn = "GitHub থেকে APK ইনস্টল করার পর Accessibility চালু করতে গেলে যদি \"Restricted setting\" দেখায়:\n১. ফোনের Settings → Apps → NOT EXCUSE এ যান।\n২. উপরে ডানে ⋮ (তিন ডট) মেনু চাপুন।\n৩. \"Allow restricted settings\" নির্বাচন করে পিন/ফিঙ্গারপ্রিন্ট নিশ্চিত করুন।\n৪. এরপর Security ট্যাব থেকে Accessibility Service চালু করুন।",
                    questionEn = "How to enable Restricted Settings on Android 13/14/15+?",
                    answerEn = "If Android blocks Accessibility with \"Restricted setting\" after sideloading an APK:\n1. Open Settings → Apps → NOT EXCUSE.\n2. Tap the ⋮ menu in the top-right corner.\n3. Tap \"Allow restricted settings\" and confirm with your PIN/biometrics.\n4. Return to NOT EXCUSE → Security and enable the Accessibility Service."
                ),
                HelpItem(
                    id = "sec_data",
                    questionBn = "আমার ডেটা কীভাবে সংরক্ষিত হয়?",
                    answerBn = "আপনার সব অ্যাপ লিমিট, ব্যবহারের হিসাব, লগ এবং ভাষা নির্বাচন কেবল আপনার ফোনের লোকাল স্টোরেজে (Room ও DataStore) থাকে। কোনো ডেটা সার্ভারে পাঠানো হয় না এবং অপ্রয়োজনীয় কোনো পারমিশন চাওয়া হয় না।",
                    questionEn = "How is my user data handled?",
                    answerEn = "All limits, usage counters, logs, and language settings are stored strictly on-device in Room and DataStore. No personal usage data leaves your phone, and no unnecessary permissions are requested."
                )
            )
        ),
        HelpSection(
            id = "troubleshooting",
            code = "F",
            titleBn = "সমস্যা সমাধান (Troubleshooting)",
            titleEn = "Troubleshooting",
            items = listOf(
                HelpItem(
                    id = "tr_a11y",
                    questionBn = "Accessibility Service কাজ করছে না?",
                    answerBn = "১. Android Settings → Accessibility → NOT EXCUSE বন্ধ করে আবার চালু করুন।\n২. Restricted setting দেখালে Settings → Apps → NOT EXCUSE → ⋮ → Allow restricted settings করুন।\n৩. ব্যাটারি অপ্টিমাইজেশন Unrestricted করুন।",
                    questionEn = "Accessibility Service is not working",
                    answerEn = "1. Toggle NOT EXCUSE off and back on in Android Settings → Accessibility.\n2. If blocked by Restricted settings, go to Settings → Apps → NOT EXCUSE → ⋮ → Allow restricted settings.\n3. Set battery usage to Unrestricted."
                ),
                HelpItem(
                    id = "tr_usage",
                    questionBn = "Usage Access কাজ করছে না?",
                    answerBn = "Security ট্যাব থেকে Usage Access খুলে NOT EXCUSE সিলেক্ট করুন এবং \"Permit usage access\" চালু আছে কি না নিশ্চিত করুন।",
                    questionEn = "Usage Access is not working",
                    answerEn = "Open Usage Access from the Security tab, select NOT EXCUSE, and verify \"Permit usage access\" is toggled on."
                ),
                HelpItem(
                    id = "tr_block",
                    questionBn = "অ্যাপ ব্লক হচ্ছে না?",
                    answerBn = "নিশ্চিত করুন:\n• Home ট্যাবে স্ট্যাটাস PROTECTED দেখাচ্ছে।\n• Settings → Strict Lock Screen চালু আছে।\n• Usage Access ও Accessibility উভয়ই চালু আছে।\n• ফোনটির ডেট/টাইম অটোমেটিক করা আছে।",
                    questionEn = "App blocking is not working",
                    answerEn = "Check that:\n• Home shows PROTECTED.\n• Menu → Settings → Strict Lock Screen is enabled.\n• Both Usage Access and Accessibility Service are active.\n• Device date & time are set to automatic."
                ),
                HelpItem(
                    id = "tr_notif",
                    questionBn = "নোটিফিকেশন আসছে না?",
                    answerBn = "Android 13+ এ Security ট্যাব থেকে Enable Alerts চাপুন। ফোনের Settings → Apps → NOT EXCUSE → Notifications চালু করুন এবং Menu → Settings → Notifications অন আছে কি না দেখুন।",
                    questionEn = "Notifications are not appearing",
                    answerEn = "On Android 13+, tap Enable Alerts in Security. Also verify system notifications are allowed under Settings → Apps → NOT EXCUSE → Notifications, and Menu → Settings → Notifications is turned on."
                ),
                HelpItem(
                    id = "tr_battery",
                    questionBn = "ব্যাটারি অপ্টিমাইজেশন ব্যাকগ্রাউন্ড মনিটর বন্ধ করে দিচ্ছে?",
                    answerBn = "Security ট্যাব থেকে Battery Optimization Exemption দিন। কিছু ফোনে (Xiaomi/Oppo/Vivo/Samsung) App Info → Battery → Unrestricted / Don't optimize চালু করতে হয় এবং Autostart অনুমতি দিলে ভালো কাজ করে।",
                    questionEn = "Battery optimization stops background monitoring",
                    answerEn = "Grant Battery Optimization Exemption in Security. On Xiaomi, Oppo, Vivo, or Samsung devices, also set Battery to Unrestricted and enable Autostart if available."
                ),
                HelpItem(
                    id = "tr_install",
                    questionBn = "APK ইনস্টল হচ্ছে না?",
                    answerBn = "ফাইলের ডাউনলোড সম্পূর্ণ হয়েছে কি না এবং পর্যাপ্ত স্টোরেজ আছে কি না দেখুন। প্রথমবার ইনস্টল করার সময় ব্রাউজার বা ফাইল ম্যানেজারের জন্য \"Install unknown apps\" অনুমতি দিন।",
                    questionEn = "Android installation problems",
                    answerEn = "Confirm the APK download finished completely and you have free storage. On first install, allow \"Install unknown apps\" for your browser or file manager when Android prompts you."
                ),
                HelpItem(
                    id = "tr_update",
                    questionBn = "নতুন ভার্সন আপডেট করতে সমস্যা হচ্ছে?",
                    answerBn = "আগের ভার্সন ও নতুন ভার্সন অবশ্যই একই অফিশিয়াল রিলিজ সাইনিং কি দিয়ে সাইন করা হতে হবে। আপনি যদি আগে ডিবাগ APK ইনস্টল করে থাকেন, তাহলে প্রথমবার রিলিজ APK ইনস্টলের আগে পুরোনোটি আনইনস্টল করতে হতে পারে (যাতে ডেটা মুছে যাবে)। এরপরের সব রিলিজ আপডেট সরাসরি ডেটা রেখেই ইনস্টল হবে।",
                    questionEn = "App update problems (App not installed)",
                    answerEn = "Updates must share the exact same signing key as the installed version. If you previously installed a debug build, switching to the official signed release APK requires uninstalling the debug build once (which resets data). Future signed release updates install directly on top without losing data."
                )
            )
        ),
        HelpSection(
            id = "faq",
            code = "G",
            titleBn = "সাধারণ জিজ্ঞাসা (FAQ)",
            titleEn = "Frequently Asked Questions",
            items = listOf(
                HelpItem(
                    id = "faq_bypass",
                    questionBn = "এই অ্যাপ কি একেবারেই বাইপাস করা অসম্ভব?",
                    answerBn = "না। সাধারণ Android পারমিশন ব্যবহার করে কোনো অ্যাপই ১০০% আনবাইপাসেবল ব্লকিং নিশ্চিত করতে পারে না। ব্যবহারকারী চাইলে Settings থেকে Force Stop বা Accessibility বন্ধ করতে পারেন। NOT EXCUSE এসব পরিবর্তন শনাক্ত করে Security Logs-এ রেকর্ড করে।",
                    questionEn = "Is blocking impossible to bypass on normal Android?",
                    answerEn = "No. With ordinary Android permissions, no app can guarantee unbypassable blocking—users can force-stop the app or disable Accessibility in Settings. NOT EXCUSE detects interruptions and records them in Security Logs."
                ),
                HelpItem(
                    id = "faq_clock",
                    questionBn = "ফোনের তারিখ বদলে কি শুক্রবার বানানো যাবে?",
                    answerBn = "না। NOT EXCUSE মনোটোনিক ক্লক দিয়ে টাইম ও টাইমজোন পরিবর্তন শনাক্ত করে। সন্দেহজনক পরিবর্তন ধরা পড়লে শুক্রবারের এডিট ও অটো-রিসেট স্থগিত রাখা হয়।",
                    questionEn = "Can I change the phone date to Friday to edit limits?",
                    answerEn = "No. NOT EXCUSE tracks clock drift against a monotonic anchor. Suspicious date, time, or timezone shifts pause Friday editing and midnight resets until you re-sync automatic time."
                ),
                HelpItem(
                    id = "faq_reboot",
                    questionBn = "ফোন রিস্টার্ট করলে কি কাউন্টডাউন বা লিমিট মুছে যায়?",
                    answerBn = "না। সব লিমিট, দৈনিক ব্যবহার এবং ইমার্জেন্সি চেকপয়েন্ট Room ডেটাবেসে সংরক্ষিত থাকে এবং বুট সম্পন্ন হলে BootReceiver মনিটরিং আবার চালু করে।",
                    questionEn = "Do limits or emergency countdowns reset after a reboot?",
                    answerEn = "No. All limits, daily usage totals, and emergency checkpoints persist in Room, and BootReceiver restarts monitoring after you unlock the device."
                ),
                HelpItem(
                    id = "faq_playprotect",
                    questionBn = "Play Protect সতর্কবার্তা দেখালে কী করব?",
                    answerBn = "GitHub থেকে সরাসরি ডাউনলোড করা নতুন APK-তে Play Protect মাঝে মাঝে \"Unknown app\" বা স্ক্যান বার্তা দেখায়। কখনোই Play Protect বন্ধ করবেন না। কেবল অফিশিয়াল GitHub Releases পেজ থেকে ডাউনলোড করুন এবং SHA-256 চেকসাম মিলিয়ে নিন।",
                    questionEn = "What if Google Play Protect shows a warning?",
                    answerEn = "Apps downloaded directly from GitHub may trigger an unfamiliar-developer warning from Play Protect. Never disable Play Protect. Only download from the official GitHub Releases page and verify the APK SHA-256 checksum if unsure."
                )
            )
        )
    )
}
