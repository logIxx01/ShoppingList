package kz.baibusin.shoppinglist.domain

import kz.baibusin.shoppinglist.data.local.ShoppingItemEntity
import kz.baibusin.shoppinglist.data.model.SortOrder

/**
 * Чистая бизнес-логика без Android-зависимостей: расчёт сумм и сортировка.
 * Вынесена отдельно, чтобы её было удобно покрыть unit-тестами.
 */
object ShoppingCalculator {

    fun itemTotal(item: ShoppingItemEntity): Double = item.quantity * item.price

    /** Общая стоимость всего списка. */
    fun total(items: List<ShoppingItemEntity>): Double = items.sumOf(::itemTotal)

    /** Сколько ещё предстоит потратить (только некупленные товары). */
    fun remaining(items: List<ShoppingItemEntity>): Double =
        items.filterNot { it.isPurchased }.sumOf(::itemTotal)

    /**
     * Сколько осталось до бюджета: положительное — запас, отрицательное — перерасход.
     * null, если бюджет не задан.
     */
    fun budgetLeft(budget: Double?, total: Double): Double? = budget?.let { it - total }

    /**
     * Сортирует товары. Купленные опускаются вниз (кроме ручного порядка)
     * (при сортировке по категориям — вниз своей категории).
     */
    fun sort(items: List<ShoppingItemEntity>, order: SortOrder): List<ShoppingItemEntity> {
        val byName = compareBy<ShoppingItemEntity> { it.name.lowercase() }
        val comparator: Comparator<ShoppingItemEntity> = when (order) {
            SortOrder.CATEGORY ->
                compareBy<ShoppingItemEntity>({ it.category.ordinal }, { it.isPurchased })
                    .then(byName)
            SortOrder.NAME ->
                compareBy<ShoppingItemEntity> { it.isPurchased }.then(byName)
            SortOrder.PRICE ->
                compareBy<ShoppingItemEntity> { it.isPurchased }
                    .thenByDescending { itemTotal(it) }
                    .then(byName)
            SortOrder.DATE_ADDED ->
                compareBy<ShoppingItemEntity> { it.isPurchased }.thenBy { it.createdAt }
            // Ручной порядок: ровно так, как пользователь расставил товары
            SortOrder.MANUAL ->
                compareBy<ShoppingItemEntity> { it.position }.thenBy { it.id }
        }
        return items.sortedWith(comparator)
    }
}
