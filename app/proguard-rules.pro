# R8 shrinks and optimises, but names stay readable: the source is public anyway, and error
# texts and crash reports show class names (see net/Redact.kt).
-dontobfuscate

# Keep line numbers so a stack trace from a release build points at the real source line.
-keepattributes SourceFile,LineNumberTable

# Retrofit reads the response type from the generic signature. A model that is only counted
# (`api.series().size`) has no other use, so R8 removed it and the call failed at runtime.
-keep @kotlinx.serialization.Serializable class org.phioster.sanctumd.** { *; }

# Glance finds the widgets to redraw by the class name of the GlanceAppWidget. R8 merged several
# widget classes into one, so `ResumeWidget().updateAll()` drew its list into the 1x1 tiles.
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }
# Widget taps name their callback class in the pending intent.
-keep class * implements androidx.glance.appwidget.action.ActionCallback { *; }
