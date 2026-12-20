package kz.baibusin.shoppinglist.data.remote

import com.google.gson.annotations.SerializedName
import kz.baibusin.shoppinglist.data.model.Category
import kz.baibusin.shoppinglist.data.model.Product

// Все поля nullable: Gson не учитывает null-безопасность Kotlin,
// а в Open Food Facts у многих продуктов часть полей отсутствует.

data class SearchResponseDto(
    @SerializedName("products") val products: List<ProductDto>?
)

data class ProductResponseDto(
    @SerializedName("status") val status: Int?,
    @SerializedName("product") val product: ProductDto?
)

data class ProductDto(
    @SerializedName("code") val code: String?,
    @SerializedName("product_name") val productName: String?,
    @SerializedName("product_name_ru") val productNameRu: String?,
    @SerializedName("brands") val brands: String?,
    @SerializedName("quantity") val quantity: String?,
    @SerializedName("image_small_url") val imageSmallUrl: String?,
    @SerializedName("image_front_small_url") val imageFrontSmallUrl: String?,
    @SerializedName("categories_tags") val categoriesTags: List<String>?,
    @SerializedName("nutriscore_grade") val nutriscoreGrade: String?
)

private val validNutriScores = setOf("a", "b", "c", "d", "e")

/** Преобразует DTO в доменную модель. Продукты без штрихкода или названия отбрасываются. */
fun ProductDto.toProduct(): Product? {
    val barcode = code?.trim().orEmpty()
    val name = listOf(productNameRu, productName)
        .firstOrNull { !it.isNullOrBlank() }
        ?.trim()
    if (barcode.isEmpty() || name == null) return null

    return Product(
        barcode = barcode,
        name = name,
        brand = brands?.split(',')?.firstOrNull()?.trim()?.takeIf { it.isNotEmpty() },
        quantity = quantity?.trim()?.takeIf { it.isNotEmpty() },
        imageUrl = listOf(imageFrontSmallUrl, imageSmallUrl).firstOrNull { !it.isNullOrBlank() },
        category = Category.fromOffTags(categoriesTags),
        nutriScore = nutriscoreGrade?.lowercase()?.takeIf { it in validNutriScores }
    )
}
