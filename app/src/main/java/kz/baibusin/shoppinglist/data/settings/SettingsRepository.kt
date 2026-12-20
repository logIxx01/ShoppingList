package kz.baibusin.shoppinglist.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.data.model.FontSize
import kz.baibusin.shoppinglist.data.model.SortOrder
import kz.baibusin.shoppinglist.data.model.ThemeMode
import kz.baibusin.shoppinglist.data.model.UserSettings
import java.io.IOException

/** Файл настроек DataStore (один экземпляр на приложение). */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Настройки пользователя в Preferences DataStore:
 * сортировка, скрытие купленных, валюта, время последней фоновой синхронизации,
 * а также доступность (контраст, размер шрифта), уведомления и звуки.
 */
class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val HIDE_PURCHASED = booleanPreferencesKey("hide_purchased")
        val CURRENCY = stringPreferencesKey("currency")
        val LAST_SYNC_AT = longPreferencesKey("last_sync_at")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_DAY = intPreferencesKey("reminder_day")
    }

    val settings: Flow<UserSettings> = dataStore.data
        .catch { e ->
            // Если файл повреждён или не читается — работаем с настройками по умолчанию
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            UserSettings(
                themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] }
                    ?: ThemeMode.SYSTEM,
                sortOrder = SortOrder.entries.firstOrNull { it.name == prefs[Keys.SORT_ORDER] }
                    ?: SortOrder.CATEGORY,
                hidePurchased = prefs[Keys.HIDE_PURCHASED] ?: false,
                currency = AppCurrency.entries.firstOrNull { it.name == prefs[Keys.CURRENCY] }
                    ?: AppCurrency.KZT,
                lastSyncAt = prefs[Keys.LAST_SYNC_AT],
                highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
                fontSize = FontSize.entries.firstOrNull { it.name == prefs[Keys.FONT_SIZE] }
                    ?: FontSize.NORMAL,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: false,
                soundEnabled = prefs[Keys.SOUND] ?: true,
                reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
                reminderDay = (prefs[Keys.REMINDER_DAY] ?: 6).coerceIn(1, 7)
            )
        }

    suspend fun setReminder(enabled: Boolean, day: Int) {
        dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_DAY] = day.coerceIn(1, 7)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setFontSize(size: FontSize) {
        dataStore.edit { it[Keys.FONT_SIZE] = size.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setSortOrder(order: SortOrder) {
        dataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }

    suspend fun setHidePurchased(hide: Boolean) {
        dataStore.edit { it[Keys.HIDE_PURCHASED] = hide }
    }

    suspend fun setCurrency(currency: AppCurrency) {
        dataStore.edit { it[Keys.CURRENCY] = currency.name }
    }

    suspend fun setLastSyncAt(timeMillis: Long) {
        dataStore.edit { it[Keys.LAST_SYNC_AT] = timeMillis }
    }
}
