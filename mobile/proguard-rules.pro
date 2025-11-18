# Add project specific ProGuard rules here.

# Rokid CXR SDK
-keep class com.rokid.glass.cxr.** { *; }

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.musicxml.ar.shared.** { *; }

# ProxyMusic (MusicXML)
-keep class org.audiveris.proxymusic.** { *; }
-dontwarn org.audiveris.proxymusic.**

# Kotlin
-keep class kotlin.** { *; }
-keep class kotlinx.** { *; }
