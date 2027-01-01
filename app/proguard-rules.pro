# Keep Room database, entities, and DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep class ly.nidaa.app.data.local.** { *; }

# Keep BroadcastReceivers, Services, Workers, and Glance Widgets
-keep class ly.nidaa.app.alarm.** { *; }
-keep class ly.nidaa.app.widget.** { *; }
-keep class * extends androidx.work.ListenableWorker { *; }
-keep class * extends androidx.glance.appwidget.action.ActionCallback { *; }

# Keep domain models & enums used in serialization/intent extras
-keepclassmembers enum ly.nidaa.app.domain.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep class ly.nidaa.app.domain.model.** { *; }

# Coroutines & DataStore safety
-dontwarn kotlinx.coroutines.**
