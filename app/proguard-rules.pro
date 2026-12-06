# R8 shrinks and optimises, but names stay readable: the source is public anyway, and error
# texts and crash reports show class names (see net/Redact.kt).
-dontobfuscate

# Keep line numbers so a stack trace from a release build points at the real source line.
-keepattributes SourceFile,LineNumberTable

# Retrofit reads the response type from the generic signature. A model that is only counted
# (`api.series().size`) has no other use, so R8 removed it and the call failed at runtime.
-keep @kotlinx.serialization.Serializable class org.phioster.sanctumd.** { *; }
