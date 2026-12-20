package kz.baibusin.shoppinglist.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Open Food Facts — открытая база продуктов питания (https://world.openfoodfacts.org).
 * Ключ API не нужен, но сервис просит передавать свой User-Agent (см. AppContainer).
 */
interface OpenFoodFactsApi {

    /** Полнотекстовый поиск продуктов по названию. */
    @GET("cgi/search.pl")
    suspend fun searchProducts(
        @Query("search_terms") query: String,
        @Query("search_simple") searchSimple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") pageSize: Int = 24,
        @Query("fields") fields: String = FIELDS
    ): SearchResponseDto

    /** Карточка продукта по штрихкоду (используется фоновой задачей). */
    @GET("api/v2/product/{barcode}")
    suspend fun getProduct(
        @Path("barcode") barcode: String,
        @Query("fields") fields: String = FIELDS
    ): ProductResponseDto

    companion object {
        const val BASE_URL = "https://world.openfoodfacts.org/"

        /** Запрашиваем только нужные поля — ответ получается в разы меньше. */
        const val FIELDS =
            "code,product_name,product_name_ru,brands,quantity," +
                "image_small_url,image_front_small_url,categories_tags,nutriscore_grade"
    }
}
