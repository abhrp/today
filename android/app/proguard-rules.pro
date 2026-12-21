# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.abhrp.today.**$$serializer { *; }
-keepclassmembers class com.abhrp.today.** {
    *** Companion;
}
-keepclasseswithmembers class com.abhrp.today.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Ktor
-keep class io.ktor.** { *; }
-keepclassmembers class io.ktor.** { volatile <fields>; }
-keep class io.ktor.client.engine.okhttp.** { *; }
-dontwarn io.ktor.**

# OkHttp
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Kermit
-keep class co.touchlab.kermit.** { *; }

# BuildKonfig - obfuscate the config class
-repackageclasses ''
-allowaccessmodification
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*

# kotlinx-datetime references java.time.zone.ZoneRulesProvider (JVM only, not in the Android SDK)
# from a JVM-specific code path; it is never reached on Android.
-dontwarn java.time.zone.ZoneRulesProvider
