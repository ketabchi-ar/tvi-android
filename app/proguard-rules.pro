-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn kotlinx.serialization.**
-keepclassmembers class ir.tvi.app.data.remote.** { *; }
-keep class ir.tvi.app.data.remote.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <init>(...);
}
