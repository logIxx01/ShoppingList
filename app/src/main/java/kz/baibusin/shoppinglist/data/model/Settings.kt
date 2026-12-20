package kz.baibusin.shoppinglist.data.model

/** Способ сортировки товаров внутри списка (сохраняется в DataStore). */
enum class SortOrder(val title: String) {
    CATEGORY("По категориям"),
    NAME("По названию"),
    PRICE("По стоимости"),
    DATE_ADDED("По дате добавления"),
    /** Свой порядок: товары переставляются перетаскиванием. */
    MANUAL("Вручную")
}

/** Валюта для отображения цен (сохраняется в DataStore). */
enum class AppCurrency(val symbol: String, val title: String) {
    KZT("₸", "Казахстанский тенге"),
    RUB("₽", "Российский рубль"),
    USD("$", "Доллар США"),
    EUR("€", "Евро")
}

/**
 * Размер шрифта в приложении (сохраняется в DataStore).
 * [scale] умножается на системный масштаб шрифта, поэтому настройка Android тоже учитывается.
 */
enum class FontSize(val title: String, val scale: Float) {
    SMALL("Мелкий", 0.85f),
    NORMAL("Обычный", 1.0f),
    LARGE("Крупный", 1.15f),
    EXTRA_LARGE("Очень крупный", 1.3f)
}

/** Тема оформления (сохраняется в DataStore и применяется при каждом запуске). */
enum class ThemeMode(val title: String) {
    SYSTEM("Авто"),
    LIGHT("Светлая"),
    DARK("Тёмная")
}

/** Все пользовательские настройки приложения одним объектом. */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val sortOrder: SortOrder = SortOrder.CATEGORY,
    val hidePurchased: Boolean = false,
    val currency: AppCurrency = AppCurrency.KZT,
    val lastSyncAt: Long? = null,
    /** Высококонтрастная тема для слабовидящих. */
    val highContrast: Boolean = false,
    val fontSize: FontSize = FontSize.NORMAL,
    /** Уведомление после фонового обновления товаров. */
    val notificationsEnabled: Boolean = false,
    /** Звук при отметке товара купленным и звук уведомлений. */
    val soundEnabled: Boolean = true,
    /** Еженедельное напоминание о покупках (WorkManager). */
    val reminderEnabled: Boolean = false,
    /** День недели напоминания: 1 — понедельник … 7 — воскресенье (как java.time.DayOfWeek). */
    val reminderDay: Int = 6
)
