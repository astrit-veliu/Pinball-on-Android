# ---------------------------------------------------------------------------
# Native bridge. The C++ code resolves these classes/methods by NAME and JNI
# descriptor (FindClass / GetStaticMethodID / RegisterNatives-by-name), so
# neither shrinking nor renaming may touch them. A missing rule here shows up
# only in release builds, as a native abort ("NoSuchMethodError").
# ---------------------------------------------------------------------------
-keep class com.fexed.spacecadetpinball.JNIEntryPoint { *; }

# `native` members keep their names (also covered by proguard-android-optimize.txt,
# repeated here so the contract is explicit for the one class that declares them).
-keepclasseswithmembers class com.fexed.spacecadetpinball.MainActivity {
    native <methods>;
}
# Called reflectively-by-name from SDLActivity's loader.
-keepclassmembers class com.fexed.spacecadetpinball.MainActivity {
    protected java.lang.String getMainFunction();
    protected java.lang.String[] getLibraries();
}

# SDL's Java glue is called from native by name and signature.
-keep,includedescriptorclasses class org.libsdl.app.** { *; }

# ---------------------------------------------------------------------------
# Diagnostics: keep line numbers so Play/Crashlytics stack traces stay readable.
# ---------------------------------------------------------------------------
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Strip verbose logging from release builds.
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
# Hilt, Compose, Navigation, Lifecycle and Firebase ship their own consumer rules.
