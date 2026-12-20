package kz.baibusin.shoppinglist.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.data.model.FontSize
import kz.baibusin.shoppinglist.data.model.SortOrder
import kz.baibusin.shoppinglist.data.model.ThemeMode
import kz.baibusin.shoppinglist.data.model.UserSettings
import kz.baibusin.shoppinglist.data.repository.SyncRepository
import kz.baibusin.shoppinglist.data.settings.SettingsRepository
import kz.baibusin.shoppinglist.feedback.AppNotifier
import kz.baibusin.shoppinglist.feedback.SoundPlayer
import kz.baibusin.shoppinglist.worker.ProductRefreshWorker
import kz.baibusin.shoppinglist.worker.ReminderWorker

/** Состояние ручного запуска фоновой задачи. */
sealed interface SyncState {
    data object Idle : SyncState
    data object WaitingForNetwork : SyncState
    data object Running : SyncState
    data class Success(val updatedCount: Int) : SyncState
    data object Failed : SyncState
}

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val syncState: SyncState = SyncState.Idle
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val syncRepository: SyncRepository,
    private val workManager: WorkManager,
    private val notifier: AppNotifier,
    private val soundPlayer: SoundPlayer
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        // WorkManager сам сообщает о статусе задачи через Flow
        workManager.getWorkInfosForUniqueWorkFlow(ProductRefreshWorker.ONE_TIME_WORK_NAME)
    ) { settings, workInfos ->
        SettingsUiState(settings = settings, syncState = workInfos.firstOrNull().toSyncState())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setSortOrder(order: SortOrder) {
        viewModelScope.launch { settingsRepository.setSortOrder(order) }
    }

    fun setHidePurchased(hide: Boolean) {
        viewModelScope.launch { settingsRepository.setHidePurchased(hide) }
    }

    fun setCurrency(currency: AppCurrency) {
        viewModelScope.launch { settingsRepository.setCurrency(currency) }
    }

    // ---------- Доступность ----------

    // ---------- Напоминание о покупках ----------

    /** Включает/выключает еженедельное напоминание и (пере)планирует задачу WorkManager. */
    fun setReminder(enabled: Boolean, day: Int = uiState.value.settings.reminderDay) {
        viewModelScope.launch {
            settingsRepository.setReminder(enabled, day)
            if (enabled) ReminderWorker.schedule(workManager, day) else ReminderWorker.cancel(workManager)
        }
    }

    /** Показать напоминание сейчас. false — уведомления запрещены в системе. */
    fun sendReminderNow(): Boolean {
        if (!notifier.canNotify()) return false
        ReminderWorker.runNow(workManager)
        return true
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHighContrast(enabled) }
    }

    fun setFontSize(size: FontSize) {
        viewModelScope.launch { settingsRepository.setFontSize(size) }
    }

    // ---------- Уведомления и звуки ----------

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setNotificationsEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        if (enabled) soundPlayer.playPurchased() // сразу даём услышать, как звучит сигнал
        viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    }

    /** Отправляет тестовое уведомление. false — уведомления запрещены в системе. */
    fun sendTestNotification(): Boolean =
        notifier.showTest(withSound = uiState.value.settings.soundEnabled)

    fun refreshNow() {
        viewModelScope.launch { syncRepository.syncNow() }
    }

    private fun WorkInfo?.toSyncState(): SyncState = when (this?.state) {
        null -> SyncState.Idle
        WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> SyncState.WaitingForNetwork
        WorkInfo.State.RUNNING -> SyncState.Running
        WorkInfo.State.SUCCEEDED ->
            SyncState.Success(outputData.getInt(ProductRefreshWorker.KEY_UPDATED_COUNT, 0))
        WorkInfo.State.FAILED, WorkInfo.State.CANCELLED -> SyncState.Failed
    }
}
