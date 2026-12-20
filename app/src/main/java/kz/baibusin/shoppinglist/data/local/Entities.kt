package kz.baibusin.shoppinglist.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kz.baibusin.shoppinglist.data.model.Category

/** Таблица списков покупок. */
@Entity(tableName = "shopping_lists")
data class ShoppingListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    /** Бюджет списка; null — бюджет не задан. Добавлено в версии БД 2. */
    val budget: Double? = null
)

/**
 * Таблица товаров. Каждый товар принадлежит списку (listId).
 * При удалении списка его товары удаляются каскадно.
 */
@Entity(
    tableName = "shopping_items",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("listId")]
)
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listId: Long,
    val name: String,
    val category: Category,
    val quantity: Int = 1,
    /** Цена за одну штуку. */
    val price: Double = 0.0,
    val isPurchased: Boolean = false,
    /** Штрихкод из Open Food Facts; null — товар добавлен вручную. */
    val barcode: String? = null,
    val brand: String? = null,
    val imageUrl: String? = null,
    val nutriScore: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    /** Время последнего обновления сведений из API (WorkManager). */
    val syncedAt: Long? = null,
    /** Порядок товара при ручной сортировке (перетаскивание). Добавлено в версии БД 2. */
    @ColumnInfo(defaultValue = "0")
    val position: Int = 0
)

/** Траты по одной категории — для экрана статистики. */
data class CategoryStat(
    val category: Category,
    val itemCount: Int,
    /** Стоимость всех товаров категории во всех списках. */
    val total: Double,
    /** Из них уже куплено. */
    val purchased: Double
)

/** Результат запроса с агрегатами для главного экрана. */
data class ShoppingListWithStats(
    @Embedded val list: ShoppingListEntity,
    val itemCount: Int,
    val purchasedCount: Int,
    val totalPrice: Double,
    /** Сумма ещё не купленных товаров. */
    val remainingPrice: Double
)
