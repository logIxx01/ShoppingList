package kz.baibusin.shoppinglist

import kz.baibusin.shoppinglist.data.model.Category
import kz.baibusin.shoppinglist.data.remote.ProductDto
import kz.baibusin.shoppinglist.data.remote.toProduct
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductMappingTest {

    private fun dto(
        code: String? = "4870001234567",
        name: String? = "Milk 3.2%",
        nameRu: String? = null,
        brands: String? = "Food Master, Other",
        tags: List<String>? = listOf("en:dairies", "en:milks"),
        nutriScore: String? = "B"
    ) = ProductDto(
        code = code,
        productName = name,
        productNameRu = nameRu,
        brands = brands,
        quantity = "1 l",
        imageSmallUrl = null,
        imageFrontSmallUrl = "https://example.org/milk.jpg",
        categoriesTags = tags,
        nutriscoreGrade = nutriScore
    )

    @Test
    fun mapsAllFields() {
        val product = dto().toProduct()!!
        assertEquals("4870001234567", product.barcode)
        assertEquals("Milk 3.2%", product.name)
        assertEquals("Food Master", product.brand) // берётся первый бренд
        assertEquals(Category.DAIRY, product.category)
        assertEquals("b", product.nutriScore)
        assertEquals("https://example.org/milk.jpg", product.imageUrl)
    }

    @Test
    fun prefersRussianName() {
        assertEquals("Молоко", dto(nameRu = "Молоко").toProduct()!!.name)
    }

    @Test
    fun productWithoutNameOrBarcode_isSkipped() {
        assertNull(dto(name = null).toProduct())
        assertNull(dto(code = "").toProduct())
    }

    @Test
    fun unknownNutriScore_becomesNull() {
        assertNull(dto(nutriScore = "unknown").toProduct()!!.nutriScore)
    }

    @Test
    fun categoryMapping() {
        assertEquals(Category.DRINKS, Category.fromOffTags(listOf("en:beverages", "en:sodas")))
        assertEquals(Category.FROZEN, Category.fromOffTags(listOf("en:frozen-foods", "en:meats")))
        assertEquals(Category.SWEETS, Category.fromOffTags(listOf("en:snacks", "en:chocolates")))
        assertEquals(Category.GROCERY, Category.fromOffTags(listOf("en:cereals-and-potatoes", "en:pastas")))
        assertEquals(Category.OTHER, Category.fromOffTags(emptyList()))
        assertEquals(Category.OTHER, Category.fromOffTags(null))
    }
}
