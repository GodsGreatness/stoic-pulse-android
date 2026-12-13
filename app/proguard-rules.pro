# Keep Room and Kotlin Coroutines classes intact if minification is enabled
-keepclassmembers class * extends androidx.room.RoomDatabase { <init>(); }
-dontwarn androidx.room.**
