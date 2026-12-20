package kz.baibusin.shoppinglist.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO с полным набором CRUD-операций для списков и товаров.
 * Методы, возвращающие Flow, автоматически выдают новые данные при изменении таблиц.
 */
@Dao
interface ShoppingDao {

    // ---------- Списки ----------

    @Query(
        """
        SELECT l.*,
               COUNT(i.id) AS itemCount,
               COALESCE(SUM(CASE WHEN i.isPurchased = 1 THEN 1 ELSE 0 END), 0) AS purchasedCount,
               COALESCE(SUM(i.quantity * i.price), 0) AS totalPrice,
               COALESCE(SUM(CASE WHEN i.isPurchased = 0 THEN i.quantity * i.price ELSE 0 END), 0) AS remainingPrice
        FROM shopping_lists AS l
        LEFT JOIN shopping_items AS i ON i.listId = l.id
        GROUP BY l.id
        ORDER BY l.createdAt DESC
        """
    )
    fun observeListsWithStats(): Flow<List<ShoppingListWithStats>>

    @Query("UPDATE shopping_lists SET budget = :budget WHERE id = :listId")
    suspend fun setBudget(listId: Long, budget: Double?)

    /**
     * Копирует все товары списка в другой список (для «Копировать как шаблон»).
     * Копии не отмечены купленными; порядок товаров сохраняется.
     */
    @Query(
        """
        INSERT INTO shopping_items
            (listId, name, category, quantity, price, isPurchased, barcode, brand, imageUrl,
             nutriScore, createdAt, syncedAt, position)
        SELECT :toListId, name, category, quantity, price, 0, barcode, brand, imageUrl,
               nutriScore, :now, syncedAt, position
        FROM shopping_items WHERE listId = :fromListId
        """
    )
    suspend fun copyItems(fromListId: Long, toListId: Long, now: Long)

    /** Траты по категориям во всех списках (экран статистики). */
    @Query(
        """
        SELECT category,
               COUNT(*) AS itemCount,
               COALESCE(SUM(quantity * price), 0) AS total,
               COALESCE(SUM(CASE WHEN isPurchased = 1 THEN quantity * price ELSE 0 END), 0) AS purchased
        FROM shopping_items
        GROUP BY category
        ORDER BY total DESC
        """
    )
    fun observeCategoryStats(): Flow<List<CategoryStat>>

    @Query("SELECT * FROM shopping_lists WHERE id = :listId")
    fun observeList(listId: Long): Flow<ShoppingListEntity?>

    @Insert
    suspend fun insertList(list: ShoppingListEntity): Long

    @Update
    suspend fun updateList(list: ShoppingListEntity)

    @Delete
    suspend fun deleteList(list: ShoppingListEntity)

    // ---------- Товары ----------

    @Query("SELECT * FROM shopping_items WHERE listId = :listId")
    fun observeItems(listId: Long): Flow<List<ShoppingItemEntity>>

    @Insert
    suspend fun insertItem(item: ShoppingItemEntity): Long

    /** Следующая свободная позиция в списке — новый товар встаёт в конец ручного порядка. */
    @Query("SELECT COALESCE(MAX(position), 0) + 1 FROM shopping_items WHERE listId = :listId")
    suspend fun nextPosition(listId: Long): Int

    @Query("UPDATE shopping_items SET position = :position WHERE id = :itemId")
    suspend fun setPosition(itemId: Long, position: Int)

    /** Сохраняет новый порядок после перетаскивания (одной транзакцией). */
    @Transaction
    suspend fun saveOrder(itemIdsInOrder: List<Long>) {
        itemIdsInOrder.forEachIndexed { index, id -> setPosition(id, index + 1) }
    }

    @Update
    suspend fun updateItem(item: ShoppingItemEntity)

    @Delete
    suspend fun deleteItem(item: ShoppingItemEntity)

    @Query("UPDATE shopping_items SET isPurchased = :purchased WHERE id = :itemId")
    suspend fun setPurchased(itemId: Long, purchased: Boolean)

    @Query("DELETE FROM shopping_items WHERE listId = :listId AND isPurchased = 1")
    suspend fun deletePurchased(listId: Long): Int

    // ---------- Для фонового обновления (WorkManager) ----------

    @Query("SELECT * FROM shopping_items WHERE barcode IS NOT NULL AND barcode != ''")
    suspend fun getItemsWithBarcode(): List<ShoppingItemEntity>

    @Query(
        """
        UPDATE shopping_items
        SET brand = :brand, imageUrl = :imageUrl, nutriScore = :nutriScore, syncedAt = :syncedAt
        WHERE id = :itemId
        """
    )
    suspend fun updateProductInfo(
        itemId: Long,
        brand: String?,
        imageUrl: String?,
        nutriScore: String?,
        syncedAt: Long
    )
}
