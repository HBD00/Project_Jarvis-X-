-keep class com.jarvis.autopilot.** { *; }
-keep class com.jarvis.autopilot.services.** { *; }
-keep class com.jarvis.autopilot.receivers.** { *; }
-keep interface com.jarvis.autopilot.** { *; }

-dontwarn com.jarvis.autopilot.**
-dontwarn okhttp3.**
-dontwarn kotlinx.coroutines.**

-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*

-libraryjars <java.home>/lib/modules
