# Imam Mahdi Civilizition R8 / ProGuard Keep Rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Preserve Kotlinx Serialization metadata and serializers
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-dontwarn kotlinx.serialization.**

# Preserve data models
-keep class com.example.data.** { *; }
-keep class com.example.domain.** { *; }

# Preserve Firebase & App Check
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.recaptcha.**
