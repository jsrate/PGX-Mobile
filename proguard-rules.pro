# PGX Arena ProGuard Rules

# Keep Gson TypeToken
-keepattributes Signature
-keepattributes *Annotation*

# Keep Gson specific classes
-keep class com.pgx.arena.** { *; }
-keepclassmembers class com.pgx.arena.** { *; }

# Keep data classes
-keep class com.pgx.arena.GameData { *; }
-keep class com.pgx.arena.Player { *; }
-keep class com.pgx.arena.Champion { *; }
-keep class com.pgx.arena.ShopItem { *; }
-keep class com.pgx.arena.Mission { *; }
-keep class com.pgx.arena.InventoryItem { *; }
-keep class com.pgx.arena.MatchHistory { *; }
-keep class com.pgx.arena.Friend { *; }

# General Android rules
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
