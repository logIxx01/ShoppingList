package kz.baibusin.shoppinglist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kz.baibusin.shoppinglist.data.model.UserSettings
import kz.baibusin.shoppinglist.data.settings.SettingsRepository

/**
 * ViewModel уровня Activity: отдаёт настройки, влияющие на всё приложение
 * (высокий контраст и размер шрифта применяются к теме сразу на всех экранах).
 *
 * Пока DataStore не прочитан, значение — null: экран не рисуется,
 * чтобы не было «мигания» обычной темы перед контрастной.
 */
class MainViewModel(settingsRepository: SettingsRepository) : ViewModel() {

    val settings: StateFlow<UserSettings?> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )
}
