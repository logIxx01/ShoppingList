# Правила ProGuard (минификация в release отключена).
# DTO для Gson не должны переименовываться:
-keep class kz.baibusin.shoppinglist.data.remote.** { *; }
