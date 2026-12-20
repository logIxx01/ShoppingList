package kz.baibusin.shoppinglist.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.baibusin.shoppinglist.data.local.ShoppingItemEntity
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.data.model.Category
import kz.baibusin.shoppinglist.data.model.Product
import kz.baibusin.shoppinglist.data.repository.ShoppingRepository
import kz.baibusin.shoppinglist.data.settings.SettingsRepository
import kz.baibusin.shoppinglist.ui.navigation.Routes
import retrofit2.HttpException
import java.io.IOException

/** Состояния результата поиска (sealed — компилятор проверяет, что обработаны все варианты). */
sealed interface SearchResult {
    data object Idle : SearchResult
    data object Loading : SearchResult
    data object Empty : SearchResult
    /** [savedAt] не null — показана сохранённая ранее выдача (нет сети или сервер недоступен). */
    data class Success(val products: List<Product>, val savedAt: Long? = null) : SearchResult
    data class Error(val message: String) : SearchResult
}

data class ProductSearchUiState(
    val query: String = "",
    val result: SearchResult = SearchResult.Idle
)

class ProductSearchViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ShoppingRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val listId: Long = checkNotNull(savedStateHandle[Routes.ARG_LIST_ID])

    private val _uiState = MutableStateFlow(ProductSearchUiState())
    val uiState: StateFlow<ProductSearchUiState> = _uiState.asStateFlow()

    val currency: StateFlow<AppCurrency> = settingsRepository.settings
        .map { it.currency }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppCurrency.KZT)

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun search() {
        val query = _uiState.value.query.trim()
        if (query.length < MIN_QUERY_LENGTH) {
            _uiState.update { it.copy(result = SearchResult.Error("Введите минимум $MIN_QUERY_LENGTH символа")) }
            return
        }

        searchJob?.cancel() // отменяем предыдущий запрос, если он ещё идёт
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(result = SearchResult.Loading) }
            val result = try {
                val response = repository.searchProducts(query)
                if (response.products.isEmpty()) {
                    SearchResult.Empty
                } else {
                    SearchResult.Success(response.products, response.savedAt)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                SearchResult.Error("Нет подключения к интернету или сервер не отвечает")
            } catch (e: HttpException) {
                val message = if (e.code() == 429 || e.code() == 503) {
                    "Сервер Open Food Facts перегружен. Подождите минуту и повторите"
                } else {
                    "Ошибка сервера (${e.code()})"
                }
                SearchResult.Error(message)
            } catch (e: Exception) {
                SearchResult.Error("Не удалось обработать ответ сервера")
            }
            _uiState.update { it.copy(result = result) }
        }
    }

    /** Сохраняет найденный продукт в текущий список (Room). */
    fun addToList(product: Product, name: String, category: Category, quantity: Int, price: Double) {
        viewModelScope.launch {
            repository.addItem(
                ShoppingItemEntity(
                    listId = listId,
                    name = name,
                    category = category,
                    quantity = quantity,
                    price = price,
                    barcode = product.barcode,
                    brand = product.brand,
                    imageUrl = product.imageUrl,
                    nutriScore = product.nutriScore,
                    syncedAt = System.currentTimeMillis()
                )
            )
        }
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}
