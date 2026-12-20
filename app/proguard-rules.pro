# Keep runtime annotations for Room / Kotlin metadata
-keepattributes *Annotation*

# Keep Room database entities, DAOs and generated implementations
-keep class com.jaxx.onlinetracker.data.model.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.**

# Keep NotificationListenerService entry point
-keep class com.jaxx.onlinetracker.service.JaxxNotificationListenerService { *; }

# Keep Coroutines internal exception handler references
-dontwarn kotlinx.coroutines.**
