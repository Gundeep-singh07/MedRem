# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep all classes in your package
-keep class com.example.medrem.** { *; }

# Keep database helper
-keep class com.example.medrem.DatabaseHelper { *; }

# Keep data classes
-keep class com.example.medrem.Medicine { *; }
-keep class com.example.medrem.Reminder { *; }

# SQLite
-keep class android.database.** { *; }
-keep class android.database.sqlite.** { *; }