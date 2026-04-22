# Rules for Hilt
-keep public class * extends android.app.Service
-keep public class * extends android.app.Application
-keep public class * extends android.app.Activity
-keep public class * extends android.view.View
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# Rules for Kotlin Serialization
-keepattributes *Annotation*, EnclosingMethod, Signature
-keepclassmembers class ** {
    @kotlinx.serialization.Serializable *** Companion;
    *** serializer(...);
}

# Rules for Room
-keep class * extends androidx.room.RoomDatabase
-keep class * { @androidx.room.Entity *; }
-keep class * { @androidx.room.Dao *; }

# Rules for Ktor / OkHttp
-keepattributes Signature
-keepattributes *Annotation*
-keep class io.ktor.** { *; }
-dontwarn java.lang.management.**

# Rules for Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Rules for AndroidX Security / Tink
-dontwarn com.google.api.client.http.**
-dontwarn org.joda.time.**
