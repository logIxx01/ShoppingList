package kz.baibusin.shoppinglist.data.local

import androidx.room.TypeConverter
import kz.baibusin.shoppinglist.data.model.Category

/** Room не знает, как хранить enum Category, поэтому сохраняем его как строку. */
class Converters {
    @TypeConverter
    fun fromCategory(category: Category): String = category.name

    @TypeConverter
    fun toCategory(value: String): Category = Category.fromName(value)

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    /** Неизвестное значение (например, введённое вручную в Database Inspector) не роняет приложение. */
    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus =
        SyncStatus.entries.firstOrNull { it.name == value } ?: SyncStatus.CANCELLED
}
