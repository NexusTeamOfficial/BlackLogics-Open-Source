# Obfuscation (naam badalna) band karo - bade project mein load kam hoga
-dontobfuscate

# Optimization (code rewrite) band karo - StackOverflow crash ka fix
-dontoptimize

# Shrinking (code hatana) band karo - kuch bhi galti se delete nahi hoga
-dontshrink

# Warnings ignore karo taaki build fail na ho
-dontwarn **

# Sketchware ke internal classes ko protect karo (aapke purane rules)
-keep class com.nexusteam.internal.** { *; }
-keep class com.nexusteam.internal.hb { *; }