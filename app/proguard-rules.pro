# Lifeline R8/ProGuard rules.
# Compose, Hilt, Room, WorkManager and Glance ship their own consumer rules; the rules
# below cover kotlinx.serialization (type-safe navigation + JSON columns/backups).

-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

# kotlinx.serialization: keep generated serializers and companions for our models.
-keep,includedescriptorclasses class com.lifeline.app.**$$serializer { *; }
-keepclassmembers class com.lifeline.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.lifeline.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep enum values (used reflectively by serialization and Room converters).
-keepclassmembers enum com.lifeline.app.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Optional dependencies referenced by some libraries.
-dontwarn javax.annotation.**
-dontwarn org.jetbrains.annotations.**
