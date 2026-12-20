package kz.baibusin.shoppinglist.ui.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.baibusin.shoppinglist.data.local.ShoppingListEntity
import kz.baibusin.shoppinglist.data.local.ShoppingListWithStats
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.data.repository.ShoppingRepository
import kz.baibusin.shoppinglist.data.settings.SettingsRepository

data class ListsUiState(
    val lists: List<ShoppingListWithStats> = emptyList(),
    val currency: AppCurrency = AppCurrency.KZT,
    val isLoading: Boolean = true
)

class ListsViewModel(
    private val repository: ShoppingRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    /** Состояние экрана: списки из Room + валюта из DataStore. */
    val uiState: StateFlow<ListsUiState> = combine(
        repository.observeLists(),
        settingsRepository.settings
    ) { lists, settings ->
        ListsUiState(lists = lists, currency = settings.currency, isLoading = false)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListsUiState()
    )

    fun createList(name: String, onCreated: (Long) -> Unit) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = repository.createList(name)
            onCreated(id)
        }
    }

    fun renameList(list: ShoppingListEntity, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch { repository.renameList(list, newName) }
    }

    fun deleteList(list: ShoppingListEntity) {
        viewModelScope.launch { repository.deleteList(list) }
    }

    /** Задать бюджет списка (null — убрать). */
    fun setBudget(list: ShoppingListEntity, budget: Double?) {
        viewModelScope.launch { repository.setBudget(list.id, budget?.takeIf { it > 0 }) }
    }

    /** «Копировать как шаблон»: новый список с теми же товарами, все не куплены. */
    fun duplicateList(list: ShoppingListEntity, newName: String, onCreated: (Long) -> Unit) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            val id = repository.duplicateList(list.id, newName)
            onCreated(id)
        }
    }
}
