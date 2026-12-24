# ProGuard / R8 rules for NOT EXCUSE release builds

# Preserve Room entities, DAOs, and generated database classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# Preserve WorkManager custom workers
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Preserve Android components referenced from manifest
-keep class com.notexcuse.app.NotExcuseApplication { *; }
-keep class com.notexcuse.app.service.** { *; }
-keep class com.notexcuse.app.receiver.** { *; }
-keep class com.notexcuse.app.ui.blocker.BlockedAppActivity { *; }

# Keep stack trace line numbers for crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
