# Add project specific ProGuard rules here.
-keep class com.additionalany.app.data.model.** { *; }
-keep class com.additionalany.app.data.remote.** { *; }
-keepclassmembers class kotlinx.serialization.json.** { *; }
-dontwarn kotlinx.serialization.**
