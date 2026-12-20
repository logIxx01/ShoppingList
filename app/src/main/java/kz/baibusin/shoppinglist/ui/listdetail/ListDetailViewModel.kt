package kz.baibusin.shoppinglist.ui.listdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.baibusin.shoppinglist.data.local.ShoppingItemEntity
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.data.model.Category
import kz.baibusin.shoppinglist.data.model.SortOrder
import kz.baibusin.shoppinglist.data.repository.ShoppingRepository
import kz.baibusin.shoppinglist.data.settings.SettingsRepository
import kz.baibusin.shoppinglist.domain.ShoppingCalculator
import kz.baibusin.shoppinglist.feedback.SoundPlayer
import kz.baibusin.shoppinglist.ui.navigation.Routes

data class ListDetailUiState(
    val listName: String = "",
    /** Отсортированные и отфильтрованные товары для показа. */
    val items: List<ShoppingItemEntity> = emptyList(),
    val totalCount: Int = 0,
    val purchasedCount: Int = 0,
    val total: Double = 0.0,
    val remaining: Double = 0.0,
    /** Бюджет списка; null — не задан. */
    val budget: Double? = null,
    val sortOrder: SortOrder = SortOrder.CATEGORY,
    val hidePurchased: Boolean = false,
    val currency: AppCurrency = AppCurrency.KZT,
    val soundEnabled: Boolean = true,
    val isLoading: Boolean = true
)

class ListDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ShoppingRepository,
    private val settingsRepository: SettingsRepository,
    private val soundPlayer: SoundPlayer
) : ViewModel() {

    /** id списка приходит из аргумента навигации "list/{listId}". */
    val listId: Long = checkNotNull(savedStateHandle[Routes.ARG_LIST_ID])

    val uiState: StateFlow<ListDetailUiState> = combine(
        repository.observeList(listId),
        repository.observeItems(listId),
        settingsRepository.settings
    ) { list, items, settings ->
        val visible = if (settings.hidePurchased) items.filterNot { it.isPurchased } else items
        ListDetailUiState(
            listName = list?.name.orEmpty(),
            items = ShoppingCalculator.sort(visible, settings.sortOrder),
            totalCount = items.size,
            purchasedCount = items.count { it.isPurchased },
            total = ShoppingCalculator.total(items),
            remaining = ShoppingCalculator.remaining(items),
            budget = list?.budget,
            sortOrder = settings.sortOrder,
            hidePurchased = settings.hidePurchased,
            currency = settings.currency,
            soundEnabled = settings.soundEnabled,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListDetailUiState()
    )

    fun addItem(name: String, category: Category, quantity: Int, price: Double) {
        viewModelScope.launch {
            repository.addItem(
                ShoppingItemEntity(
                    listId = listId,
                    name = name,
                    category = category,
                    quantity = quantity,
                    price = price
                )
            )
        }
    }

    fun updateItem(item: ShoppingItemEntity) {
        viewModelScope.launch { repository.updateItem(item) }
    }

    fun togglePurchased(item: ShoppingItemEntity) {
        val nowPurchased = !item.isPurchased
        // Звуковой сигнал только при отметке «куплено» и если звук включён в настройках
        if (nowPurchased && uiState.value.soundEnabled) soundPlayer.playPurchased()
        viewModelScope.launch { repository.setPurchased(item, nowPurchased) }
    }

    fun deleteItem(item: ShoppingItemEntity) {
        viewModelScope.launch { repository.deleteItem(item) }
    }

    fun restoreItem(item: ShoppingItemEntity) {
        viewModelScope.launch { repository.restoreItem(item) }
    }

    /** Сохраняет порядок товаров после перетаскивания (ручная сортировка). */
    fun saveOrder(itemIdsInOrder: List<Long>) {
        viewModelScope.launch { repository.saveOrder(itemIdsInOrder) }
    }

    fun clearPurchased() {
        viewModelScope.launch { repository.clearPurchased(listId) }
    }

    fun setSortOrder(order: SortOrder) {
        viewModelScope.launch { settingsRepository.setSortOrder(order) }
    }

    fun setHidePurchased(hide: Boolean) {
        viewModelScope.launch { settingsRepository.setHidePurchased(hide) }
    }
}
