package kz.baibusin.shoppinglist.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ShoppingListEntity::class,
        ShoppingItemEntity::class,
        SyncLogEntity::class,
        CachedProductEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun shoppingDao(): ShoppingDao
    abstract fun syncDao(): SyncDao
    abstract fun productCacheDao(): ProductCacheDao

    companion object {
        /**
         * Версия 2: бюджет у списка и позиция товара для ручной сортировки.
         * Миграция сохраняет все данные пользователя; существующие товары
         * получают позиции в порядке добавления.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE shopping_lists ADD COLUMN budget REAL")
                db.execSQL("ALTER TABLE shopping_items ADD COLUMN position INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE shopping_items SET position = id")
            }
        }

        /** Версия 3: журнал синхронизаций и сохранённые результаты поиска. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sync_log (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        workId TEXT NOT NULL,
                        isManual INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        startedAt INTEGER NOT NULL,
                        finishedAt INTEGER,
                        checkedCount INTEGER NOT NULL,
                        updatedCount INTEGER NOT NULL,
                        message TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cached_products (
                        searchQuery TEXT NOT NULL,
                        barcode TEXT NOT NULL,
                        name TEXT NOT NULL,
                        brand TEXT,
                        quantity TEXT,
                        imageUrl TEXT,
                        category TEXT NOT NULL,
                        nutriScore TEXT,
                        position INTEGER NOT NULL,
                        savedAt INTEGER NOT NULL,
                        PRIMARY KEY(searchQuery, barcode)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        /** Singleton: одна база данных на всё приложение. */
        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shopping.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
    }
}
