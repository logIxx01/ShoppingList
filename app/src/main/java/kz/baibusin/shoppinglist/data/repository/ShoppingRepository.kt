package kz.baibusin.shoppinglist.data.repository

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kz.baibusin.shoppinglist.data.local.CategoryStat
import kz.baibusin.shoppinglist.data.local.ProductCacheDao
import kz.baibusin.shoppinglist.data.local.ShoppingDao
import kz.baibusin.shoppinglist.data.local.ShoppingItemEntity
import kz.baibusin.shoppinglist.data.local.ShoppingListEntity
import kz.baibusin.shoppinglist.data.local.ShoppingListWithStats
import kz.baibusin.shoppinglist.data.local.toCached
import kz.baibusin.shoppinglist.data.local.toProduct
import kz.baibusin.shoppinglist.data.model.Product
import kz.baibusin.shoppinglist.data.remote.OpenFoodFactsApi
import kz.baibusin.shoppinglist.data.remote.toProduct
import retrofit2.HttpException
import java.io.IOException

/** Результат поиска. [savedAt] — время сохранения, если показана копия из базы; null — свежий ответ. */
data class SearchResponse(val products: List<Product>, val savedAt: Long? = null)

/** Итог фонового обновления: сколько товаров проверено и сколько обновлено. */
data class RefreshResult(val checked: Int, val updated: Int)

/**
 * Repository — единая точка доступа к данным для ViewModel.
 * Скрывает, откуда берутся данные: из локальной базы Room или из сети (Retrofit).
 */
class ShoppingRepository(
    private val dao: ShoppingDao,
    private val api: OpenFoodFactsApi,
    private val cacheDao: ProductCacheDao
) {

    // ---------- Списки ----------

    fun observeLists(): Flow<List<ShoppingListWithStats>> = dao.observeListsWithStats()

    fun observeList(listId: Long): Flow<ShoppingListEntity?> = dao.observeList(listId)

    suspend fun createList(name: String): Long =
        dao.insertList(ShoppingListEntity(name = name.trim()))

    suspend fun renameList(list: ShoppingListEntity, newName: String) =
        dao.updateList(list.copy(name = newName.trim()))

    suspend fun deleteList(list: ShoppingListEntity) = dao.deleteList(list)

    /** Бюджет списка; null убирает бюджет. */
    suspend fun setBudget(listId: Long, budget: Double?) = dao.setBudget(listId, budget)

    /**
     * «Копировать как шаблон»: новый список с теми же товарами, ничего не отмечено купленным.
     * Возвращает id нового списка.
     */
    suspend fun duplicateList(sourceListId: Long, newName: String): Long {
        val newId = dao.insertList(ShoppingListEntity(name = newName.trim()))
        dao.copyItems(fromListId = sourceListId, toListId = newId, now = System.currentTimeMillis())
        return newId
    }

    fun observeCategoryStats(): Flow<List<CategoryStat>> = dao.observeCategoryStats()

    // ---------- Товары ----------

    fun observeItems(listId: Long): Flow<List<ShoppingItemEntity>> = dao.observeItems(listId)

    /** Новый товар добавляется в конец ручного порядка. */
    suspend fun addItem(item: ShoppingItemEntity): Long =
        dao.insertItem(item.copy(position = dao.nextPosition(item.listId)))

    /** Сохраняет порядок товаров после перетаскивания. */
    suspend fun saveOrder(itemIdsInOrder: List<Long>) = dao.saveOrder(itemIdsInOrder)

    suspend fun updateItem(item: ShoppingItemEntity) = dao.updateItem(item)

    suspend fun deleteItem(item: ShoppingItemEntity) = dao.deleteItem(item)

    /** Возвращает удалённый товар обратно (кнопка «Отменить» в Snackbar). */
    suspend fun restoreItem(item: ShoppingItemEntity) {
        dao.insertItem(item)
    }

    suspend fun setPurchased(item: ShoppingItemEntity, purchased: Boolean) =
        dao.setPurchased(item.id, purchased)

    suspend fun clearPurchased(listId: Long): Int = dao.deletePurchased(listId)

    // ---------- Сеть ----------

    /**
     * Поиск продуктов в Open Food Facts. Удачный ответ сохраняется в таблицу cached_products.
     * Если сети нет или сервер недоступен — возвращает сохранённую ранее выдачу по этому запросу,
     * а когда её нет, пробрасывает ошибку в ViewModel.
     */
    suspend fun searchProducts(query: String): SearchResponse {
        val key = query.trim().lowercase()
        val products = try {
            api.searchProducts(query.trim())
                .products
                .orEmpty()
                .mapNotNull { it.toProduct() }
                .distinctBy { it.barcode }
        } catch (e: IOException) {
            return cachedSearch(key) ?: throw e
        } catch (e: HttpException) {
            return cachedSearch(key) ?: throw e
        }
        val now = System.currentTimeMillis()
        cacheDao.replace(key, products.mapIndexed { index, product -> product.toCached(key, index, now) })
        return SearchResponse(products)
    }

    private suspend fun cachedSearch(key: String): SearchResponse? {
        val cached = cacheDao.find(key)
        return if (cached.isEmpty()) null else SearchResponse(cached.map { it.toProduct() }, cached.first().savedAt)
    }

    /**
     * Обновляет бренд, фото и Nutri-Score у сохранённых товаров со штрихкодом.
     * Вызывается из WorkManager. Возвращает число проверенных и обновлённых товаров.
     * IOException (нет сети) пробрасывается — Worker сделает повторную попытку.
     */
    suspend fun refreshSavedProducts(): RefreshResult {
        val savedItems = dao.getItemsWithBarcode()
        val itemsByBarcode = savedItems.groupBy { it.barcode.orEmpty() }
        var updated = 0

        for ((barcode, items) in itemsByBarcode) {
            val product: Product? = try {
                api.getProduct(barcode).product?.toProduct()
            } catch (e: HttpException) {
                null // продукт удалён из базы OFF или ошибка сервера — пропускаем
            }
            if (product == null) continue

            val now = System.currentTimeMillis()
            items.forEach { item ->
                dao.updateProductInfo(
                    itemId = item.id,
                    brand = product.brand,
                    imageUrl = product.imageUrl,
                    nutriScore = product.nutriScore,
                    syncedAt = now
                )
            }
            updated += items.size
            delay(REQUEST_PAUSE_MS) // бережём лимиты бесплатного API
        }
        return RefreshResult(checked = savedItems.size, updated = updated)
    }

    private companion object {
        const val REQUEST_PAUSE_MS = 300L
    }
}
