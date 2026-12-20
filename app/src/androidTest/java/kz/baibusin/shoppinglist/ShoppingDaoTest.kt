package kz.baibusin.shoppinglist

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kz.baibusin.shoppinglist.data.local.AppDatabase
import kz.baibusin.shoppinglist.data.local.ShoppingDao
import kz.baibusin.shoppinglist.data.local.ShoppingItemEntity
import kz.baibusin.shoppinglist.data.local.ShoppingListEntity
import kz.baibusin.shoppinglist.data.model.Category
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Проверка CRUD-операций Room на базе в памяти. */
@RunWith(AndroidJUnit4::class)
class ShoppingDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ShoppingDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = db.shoppingDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private suspend fun createListWithItems(): Long {
        val listId = dao.insertList(ShoppingListEntity(name = "Неделя"))
        dao.insertItem(ShoppingItemEntity(listId = listId, name = "Молоко", category = Category.DAIRY, quantity = 2, price = 450.0))
        dao.insertItem(ShoppingItemEntity(listId = listId, name = "Хлеб", category = Category.BAKERY, price = 200.0, isPurchased = true))
        return listId
    }

    @Test
    fun insertAndRead() = runTest {
        val listId = createListWithItems()
        val items = dao.observeItems(listId).first()
        assertEquals(2, items.size)
        assertEquals(Category.DAIRY, items.first { it.name == "Молоко" }.category)
    }

    @Test
    fun updateItem() = runTest {
        val listId = createListWithItems()
        val milk = dao.observeItems(listId).first().first { it.name == "Молоко" }
        dao.updateItem(milk.copy(quantity = 5))
        dao.setPurchased(milk.id, true)
        val updated = dao.observeItems(listId).first().first { it.id == milk.id }
        assertEquals(5, updated.quantity)
        assertTrue(updated.isPurchased)
    }

    @Test
    fun statsAreCalculatedInQuery() = runTest {
        createListWithItems()
        val stats = dao.observeListsWithStats().first().single()
        assertEquals(2, stats.itemCount)
        assertEquals(1, stats.purchasedCount)
        assertEquals(2 * 450.0 + 200.0, stats.totalPrice, 0.001)
    }

    @Test
    fun deletePurchased_removesOnlyPurchased() = runTest {
        val listId = createListWithItems()
        assertEquals(1, dao.deletePurchased(listId))
        assertEquals(listOf("Молоко"), dao.observeItems(listId).first().map { it.name })
    }

    @Test
    fun deletingList_cascadesToItems() = runTest {
        val listId = createListWithItems()
        val list = dao.observeList(listId).first()!!
        dao.deleteList(list)
        assertTrue(dao.observeItems(listId).first().isEmpty())
        assertTrue(dao.observeListsWithStats().first().isEmpty())
    }
}
