# OSMDroid
-keep class org.osmdroid.** { *; }
-dontwarn org.osmdroid.**

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Coil
-dontwarn coil.**

# Keep data models
-keep class com.example.gramawastetracker.data.model.** { *; }
