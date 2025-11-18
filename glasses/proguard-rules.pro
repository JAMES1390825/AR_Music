# Add project specific ProGuard rules here.

# Rokid CXR SDK
-keep class com.rokid.glass.cxr.** { *; }

# Rokid AI Speech SDK
-keep class com.rokid.ai.speech.** { *; }

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.musicxml.ar.shared.** { *; }

# Kotlin
-keep class kotlin.** { *; }
-keep class kotlinx.** { *; }
