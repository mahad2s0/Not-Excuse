package com.notexcuse.app.core

enum class AppLanguage(val code: String, val displayName: String, val nativeLabel: String) {
    BENGALI("bn", "Bengali", "বাংলা"),
    ENGLISH("en", "English", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage = when (code?.lowercase()) {
            "en" -> ENGLISH
            else -> BENGALI
        }
    }
}

object MotivationalQuotes {
    const val BENGALI_MESSAGE =
        "আমরা আপনার অ্যাপ ব্যবহারের সময় নিয়ন্ত্রণ করতে পারি, কিন্তু আপনার মন নিয়ন্ত্রণ করার দায়িত্ব আপনার নিজের। মনকে নিয়ন্ত্রণ করতে না পারলে, শুধু অ্যাপ নিয়ন্ত্রণ করে কোনো লাভ হবে না।\n\nনিজেকে নিয়ন্ত্রণ করুন, সময়কে কাজে লাগান, নিজের লক্ষ্যের দিকে এগিয়ে যান।"

    const val ENGLISH_MESSAGE =
        "We can control your app usage, but controlling your mind is your responsibility. If you cannot control your mind, controlling your apps alone will not make a difference.\n\nControl yourself, use your time wisely, and move closer to your goals."

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> "দৈনিক আত্ম-নিয়ন্ত্রণ বার্তা"
        AppLanguage.ENGLISH -> "Daily Self-Control Reminder"
    }

    fun body(lang: AppLanguage): String = when (lang) {
        AppLanguage.BENGALI -> BENGALI_MESSAGE
        AppLanguage.ENGLISH -> ENGLISH_MESSAGE
    }
}

data class OpenSourceLicense(
    val library: String,
    val license: String,
    val description: String
)

object ThirdPartyLicenses {
    val items: List<OpenSourceLicense> = listOf(
        OpenSourceLicense("Kotlin Standard Library & Coroutines", "Apache License 2.0", "Core language runtime and asynchronous programming"),
        OpenSourceLicense("Jetpack Compose & Material 3", "Apache License 2.0", "Declarative Android UI toolkit and components"),
        OpenSourceLicense("AndroidX Room, DataStore & WorkManager", "Apache License 2.0", "Local SQLite persistence, preferences, and background scheduling"),
        OpenSourceLicense("AndroidX Navigation & Lifecycle", "Apache License 2.0", "Navigation routing and lifecycle-aware state collection"),
        OpenSourceLicense("Desugar JDK Libs", "GPLv2 with Classpath Exception", "Backports java.time APIs cleanly to Android 7.0+ (API 24+)"),
        OpenSourceLicense("Noto Sans Bengali", "SIL Open Font License 1.1", "Bundled Bengali typography for crisp readability")
    )
}
