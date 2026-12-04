# ProGuard / R8 release rules for Humdam (ہمدم) offline self-care app

# Preserve Room entities, Gson backup models, and JSON asset DTOs
-keep class com.humdam.app.data.** { *; }
-keepclassmembers class com.humdam.app.data.** { *; }

# Preserve WorkManager workers and BroadcastReceivers
-keep class com.humdam.app.util.HumdamNotificationWorker { *; }
-keep class com.humdam.app.util.HumdamNotificationReceiver { *; }

# Gson serialization & generics preservation
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod,InnerClasses
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# AndroidX Room & WorkManager reflection safety
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
