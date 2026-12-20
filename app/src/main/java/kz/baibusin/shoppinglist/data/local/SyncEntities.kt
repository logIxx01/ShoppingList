package kz.baibusin.shoppinglist.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kz.baibusin.shoppinglist.data.model.Category
import kz.baibusin.shoppinglist.data.model.Product

/** Этапы фоновой синхронизации. В базе хранится имя (TEXT) — его удобно читать в Database Inspector. */
enum class SyncStatus(val title: String) {
    WAITING("Ожидание"),
    RUNNING("Выполняется"),
    SUCCESS("Успех"),
    FAILED("Ошибка"),
    CANCELLED("Отменено")
}

/**
 * Журнал синхронизаций: одна строка — один запуск ProductRefreshWorker.
 * Строка меняется по ходу работы: WAITING → RUNNING → SUCCESS / FAILED. Добавлено в версии БД 3.
 */
@Entity(tableName = "sync_log")
data class SyncLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** UUID задачи — тот же, что виден в Background Task Inspector. */
    val workId: String,
    /** true — запущено кнопкой, false — по расписанию. */
    val isManual: Boolean,
    val status: SyncStatus,
    val startedAt: Long = System.currentTimeMillis(),
    val finishedAt: Long? = null,
    /** Сколько товаров со штрихкодом проверено. */
    val checkedCount: Int = 0,
    val updatedCount: Int = 0,
    val message: String? = null
)

/**
 * Сохранённые результаты поиска Open Food Facts: без интернета показываем их вместо ошибки.
 * Добавлено в версии БД 3.
 */
@Entity(tableName = "cached_products", primaryKeys = ["searchQuery", "barcode"])
data class CachedProductEntity(
    val searchQuery: String,
    val barcode: String,
    val name: String,
    val brand: String?,
    val quantity: String?,
    val imageUrl: String?,
    val category: Category,
    val nutriScore: String?,
    /** Порядок в выдаче сервера. */
    val position: Int,
    val savedAt: Long
)

fun CachedProductEntity.toProduct() = Product(
    barcode = barcode,
    name = name,
    brand = brand,
    quantity = quantity,
    imageUrl = imageUrl,
    category = category,
    nutriScore = nutriScore
)

fun Product.toCached(searchQuery: String, position: Int, savedAt: Long) = CachedProductEntity(
    searchQuery = searchQuery,
    barcode = barcode,
    name = name,
    brand = brand,
    quantity = quantity,
    imageUrl = imageUrl,
    category = category,
    nutriScore = nutriScore,
    position = position,
    savedAt = savedAt
)
