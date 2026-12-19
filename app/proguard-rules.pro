# ProGuard / R8 rules for Solis Launcher
-keep class com.lucas.solis.core.model.** { *; }
-keepclassmembers enum com.lucas.solis.core.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
