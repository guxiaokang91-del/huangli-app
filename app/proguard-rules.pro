# Keep calendar & lunar calculation libraries safe against R8 reflection stripping
-keep class com.tyme.** { *; }
-keep class com.nlf.calendar.** { *; }
-dontwarn com.tyme.**
-dontwarn com.nlf.calendar.**

# Keep WorkManager Worker constructor
-keep class com.example.huangli.backup.CloudBackupWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Keep domain & UI enums for SharedPreferences and cloud backup serialization
-keep enum com.example.huangli.** { *; }

# Keep Firebase / ML Kit ComponentRegistrar classes and no-arg constructors under R8 fullMode
-keep class * implements com.google.firebase.components.ComponentRegistrar {
    public <init>();
    public java.util.List getComponents();
}
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.dynamite.descriptors.** { *; }
-keep class com.google.android.libraries.vision.visionkit.pipeline.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.libraries.vision.**

# Google Play Install Referrer (AIDL service binding for channel / campaign attribution)
-keep class com.android.installreferrer.** { *; }
-dontwarn com.android.installreferrer.**
