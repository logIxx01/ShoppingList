package kz.baibusin.shoppinglist

import kz.baibusin.shoppinglist.data.local.ShoppingItemEntity
import kz.baibusin.shoppinglist.data.model.Category
import kz.baibusin.shoppinglist.data.model.SortOrder
import kz.baibusin.shoppinglist.domain.ShoppingCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class ShoppingCalculatorTest {

    private fun item(
        id: Long,
        name: String,
        category: Category = Category.OTHER,
        quantity: Int = 1,
        price: Double = 0.0,
        purchased: Boolean = false,
        createdAt: Long = id,
        position: Int = 0
    ) = ShoppingItemEntity(
        id = id,
        listId = 1,
        name = name,
        category = category,
        quantity = quantity,
        price = price,
        isPurchased = purchased,
        createdAt = createdAt,
        position = position
    )

    private val milk = item(1, "Молоко", Category.DAIRY, quantity = 2, price = 450.0)
    private val bread = item(2, "хлеб", Category.BAKERY, quantity = 1, price = 200.0, purchased = true)
    private val apples = item(3, "Яблоки", Category.FRUITS_VEGETABLES, quantity = 3, price = 300.0)
    private val items = listOf(milk, bread, apples)

    @Test
    fun total_sumsQuantityTimesPrice() {
        assertEquals(2 * 450.0 + 200.0 + 3 * 300.0, ShoppingCalculator.total(items), 0.001)
    }

    @Test
    fun remaining_ignoresPurchasedItems() {
        assertEquals(2 * 450.0 + 3 * 300.0, ShoppingCalculator.remaining(items), 0.001)
    }

    @Test
    fun total_ofEmptyListIsZero() {
        assertEquals(0.0, ShoppingCalculator.total(emptyList()), 0.0)
    }

    @Test
    fun sortByName_isCaseInsensitive_andPurchasedGoLast() {
        val sorted = ShoppingCalculator.sort(items, SortOrder.NAME)
        assertEquals(listOf("Молоко", "Яблоки", "хлеб"), sorted.map { it.name })
    }

    @Test
    fun sortByPrice_mostExpensiveFirst() {
        val sorted = ShoppingCalculator.sort(items, SortOrder.PRICE)
        assertEquals(listOf(milk.id, apples.id, bread.id), sorted.map { it.id })
    }

    @Test
    fun sortByCategory_followsEnumOrder() {
        val sorted = ShoppingCalculator.sort(items, SortOrder.CATEGORY)
        assertEquals(
            listOf(Category.FRUITS_VEGETABLES, Category.DAIRY, Category.BAKERY),
            sorted.map { it.category }
        )
    }

    @Test
    fun sortByDate_keepsInsertionOrder() {
        val sorted = ShoppingCalculator.sort(items, SortOrder.DATE_ADDED)
        assertEquals(listOf(milk.id, apples.id, bread.id), sorted.map { it.id })
    }

    @Test
    fun sortManual_keepsUserOrderIncludingPurchased() {
        val a = item(1, "А", position = 3)
        val b = item(2, "Б", position = 1, purchased = true)
        val c = item(3, "В", position = 2)
        val sorted = ShoppingCalculator.sort(listOf(a, b, c), SortOrder.MANUAL)
        assertEquals(listOf(2L, 3L, 1L), sorted.map { it.id })
    }

    @Test
    fun budgetLeft_positiveWhenUnderBudget() {
        assertEquals(300.0, ShoppingCalculator.budgetLeft(1000.0, 700.0)!!, 0.001)
    }

    @Test
    fun budgetLeft_negativeWhenOverBudget() {
        assertEquals(-250.0, ShoppingCalculator.budgetLeft(1000.0, 1250.0)!!, 0.001)
    }

    @Test
    fun budgetLeft_nullWithoutBudget() {
        assertEquals(null, ShoppingCalculator.budgetLeft(null, 500.0))
    }
}
