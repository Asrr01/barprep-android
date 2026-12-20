# Keep BarPrep data models and org.json serialization intact under R8
-keep class com.barprep.app.data.** { *; }
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
