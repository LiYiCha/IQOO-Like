# ==============================================================================
# IQOOLike Release ProGuard / R8 Rules
# Designed to shrink & obfuscate safely without breaking Xposed/libxposed hooks,
# self-activation checks, Gson serialization, or IPC components.
# ==============================================================================

# Preserve annotations, generics (Gson TypeToken), inner/enclosing class info,
# exception metadata, and readable stack trace line numbers.
-keepattributes *Annotation*,Signature,EnclosingMethod,InnerClasses,Exceptions
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Kotlin metadata for coroutines, Compose, and reflection interop.
-keepclassmembers class kotlin.Metadata { *; }

# ------------------------------------------------------------------------------
# 1. Xposed / libxposed Entry Points & Hook Implementation (CRITICAL)
# ------------------------------------------------------------------------------
-keep class com.yc.iqoolike.hook.** { *; }
-keep interface com.yc.iqoolike.hook.** { *; }
-keep class io.github.libxposed.** { *; }
-keep class de.robv.android.xposed.** { *; }
-keep class * extends io.github.libxposed.api.XposedModule { *; }
-keep class * implements de.robv.android.xposed.IXposedHookLoadPackage { *; }
-keep class * implements de.robv.android.xposed.IXposedHookZygoteInit { *; }
-keep class * implements de.robv.android.xposed.IXposedHookInitPackageResources { *; }

-dontwarn io.github.libxposed.**
-dontwarn de.robv.android.xposed.**

# ------------------------------------------------------------------------------
# 2. Module Self-Detection Methods Hooked by Xposed (CRITICAL)
# Must NOT be renamed, shrunk, or constant-folded/inlined away.
# ------------------------------------------------------------------------------
-keep public class com.yc.iqoolike.MainActivity {
    public boolean isModuleActive();
}

-keep public class com.yc.iqoolike.ui.viewmodel.MainViewModel {
    public <init>();
    public boolean isModuleActiveNative();
}

# ------------------------------------------------------------------------------
# 3. Android Application & Static BroadcastReceiver Components
# ------------------------------------------------------------------------------
-keep public class com.yc.iqoolike.IQOOApplication {
    public <init>();
    *;
}

-keep public class com.yc.iqoolike.receiver.CompanionStatusReceiver {
    public <init>();
    *;
}

# ------------------------------------------------------------------------------
# 4. Data Models, Repository, IPC Constants, SecurityUtil & Gson Serialization
# ------------------------------------------------------------------------------
-keep class com.yc.iqoolike.data.** { *; }

-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
    @com.google.gson.annotations.Expose <fields>;
}

-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
-keep class com.google.gson.annotations.** { *; }
-keepclassmembers class * extends com.google.gson.TypeAdapter {
    public <init>(...);
}
-keepclassmembers class * implements com.google.gson.TypeAdapterFactory {
    public <init>(...);
}
-keepclassmembers class * implements com.google.gson.JsonSerializer {
    public <init>(...);
}
-keepclassmembers class * implements com.google.gson.JsonDeserializer {
    public <init>(...);
}

# ------------------------------------------------------------------------------
# 5. Third-party Libraries (OkHttp / Okio / Coroutines)
# ------------------------------------------------------------------------------
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
