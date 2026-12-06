# R8 shrinks and optimises, but names stay readable: the source is public anyway, and error
# texts and crash reports show class names (see net/Redact.kt).
-dontobfuscate

# Keep line numbers so a stack trace from a release build points at the real source line.
-keepattributes SourceFile,LineNumberTable
