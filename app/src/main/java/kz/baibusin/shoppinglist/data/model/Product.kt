package kz.baibusin.shoppinglist.data.model

/** Продукт, найденный через Open Food Facts (доменная модель, без деталей JSON). */
data class Product(
    val barcode: String,
    val name: String,
    val brand: String?,
    val quantity: String?,
    val imageUrl: String?,
    val category: Category,
    /** Nutri-Score: "a".."e" или null, если оценки нет. */
    val nutriScore: String?
)
