# Keep Kotlinx Serialization models & metadata
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep @kotlinx.serialization.Serializable class com.northfield.fxpouch.domain.model.** { *; }
-keepclassmembers enum com.northfield.fxpouch.domain.model.** { *; }
-keep,includedescriptorclasses class com.northfield.fxpouch.**$$serializer { *; }
-keepclassmembers class com.northfield.fxpouch.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.fxpouch.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Room entities, DAOs, and Database
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

# Keep Google Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Keep Firebase AI Logic, Auth, Firestore, and Credentials
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep Jetpack Glance & Quick Settings Tile
-keep class com.northfield.fxpouch.platform.** { *; }

# Keep ViewModels instantiated via reflection
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(android.app.Application, ...);
}
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
