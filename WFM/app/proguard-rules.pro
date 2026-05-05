-keep class com.wfm.app.domain.model.** { *; }
-keep class com.wfm.app.data.local.entity.** { *; }
-keep class com.wfm.app.data.remote.dto.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
-dontwarn org.apache.poi.**
-keep class org.apache.poi.** { *; }
