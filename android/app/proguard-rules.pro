# R8 rules for Class Manager (release builds).
#
# Activities, services and providers named in AndroidManifest.xml are kept
# automatically. androidbrowserhelper, AndroidX and Google Mobile Ads ship their
# own consumer rules, so almost nothing extra is needed here.

# Keep file names and line numbers so crash reports in Play Console can be
# deobfuscated with mapping.txt.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Annotations and generic signatures used by Play Services callbacks.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# The rewarded ad screen is opened from the website by intent; keep its name stable.
-keep class io.github.mrwengkb.classmanager.SupportActivity

# The Trusted Web Activity library refers to its own components by class name
# (ComponentName / setComponentEnabledSetting / meta-data). Renaming them made
# v0.3.2 crash on launch, so keep the whole library as is. It is small.
-keep class com.google.androidbrowserhelper.** { *; }
-keep class androidx.browser.** { *; }
