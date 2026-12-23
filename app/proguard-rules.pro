# Project specific ProGuard rules for Alarmstrong.
# Add rules here when a library needs them; keep a comment with the reason.

# Since AGP 9, R8 no longer keeps the empty constructor of a class that is only kept by its name.
# The rules of these libraries still rely on it, and they create the classes by reflection:
# WorkManager (comes with Glance) its database, at every start of the app, and its input merger
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class * extends androidx.work.InputMerger { <init>(); }
# Glance the actions of the widget
-keep class * extends androidx.glance.appwidget.action.ActionCallback { <init>(); }
