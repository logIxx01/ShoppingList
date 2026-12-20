package kz.baibusin.shoppinglist.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kz.baibusin.shoppinglist.data.local.CategoryStat
import kz.baibusin.shoppinglist.data.local.ShoppingListWithStats
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.data.repository.ShoppingRepository
import kz.baibusin.shoppinglist.data.settings.SettingsRepository

data class StatsUiState(
    /** Траты по категориям, от самой дорогой к самой дешёвой. */
    val categories: List<CategoryStat> = emptyList(),
    val lists: List<ShoppingListWithStats> = emptyList(),
    val total: Double = 0.0,
    val purchased: Double = 0.0,
    val currency: AppCurrency = AppCurrency.KZT,
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean get() = categories.isEmpty()
}

/** Экран 5: статистика трат. Данные — агрегирующие SQL-запросы Room. */
class StatsViewModel(
    repository: ShoppingRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        repository.observeCategoryStats(),
        repository.observeLists(),
        settingsRepository.settings
    ) { categories, lists, settings ->
        StatsUiState(
            categories = categories,
            lists = lists.filter { it.itemCount > 0 }.sortedByDescending { it.totalPrice },
            total = categories.sumOf { it.total },
            purchased = categories.sumOf { it.purchased },
            currency = settings.currency,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )
}
