package kz.baibusin.shoppinglist.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import kz.baibusin.shoppinglist.ui.theme.tileColors
import kz.baibusin.shoppinglist.domain.ReminderSchedule
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.data.model.FontSize
import kz.baibusin.shoppinglist.data.model.SortOrder
import kz.baibusin.shoppinglist.data.model.ThemeMode
import kz.baibusin.shoppinglist.ui.AppViewModelProvider
import kz.baibusin.shoppinglist.ui.components.SegmentedSelector
import kz.baibusin.shoppinglist.ui.components.TonalIcon
import kz.baibusin.shoppinglist.ui.util.formatDateTime

/** Экран 4: настройки (DataStore) и управление фоновой задачей (WorkManager). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenSyncLog: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    fun showMessage(text: String) {
        scope.launch { snackbarHostState.showSnackbar(text) }
    }

    // Android 13+: разрешение на уведомления запрашивается во время работы приложения
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setNotificationsEnabled(granted)
        if (!granted) showMessage("Без разрешения уведомления показываться не будут")
    }

    val onNotificationsToggle: (Boolean) -> Unit = { enabled ->
        val needsPermission = enabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.setNotificationsEnabled(enabled)
        }
    }

    // То же разрешение нужно и для напоминания о покупках
    val reminderPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setReminder(granted)
        if (!granted) showMessage("Без разрешения напоминания показываться не будут")
    }

    val onReminderToggle: (Boolean) -> Unit = { enabled ->
        val needsPermission = enabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            reminderPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.setReminder(enabled)
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ---------- Оформление ----------
            SettingsGroup("Оформление") {
                GroupHeaderItem(
                    colorIndex = 2,
                    icon = Icons.Rounded.Palette,
                    title = "Тема",
                    description = when (settings.themeMode) {
                        ThemeMode.SYSTEM -> "Как в настройках телефона"
                        ThemeMode.LIGHT -> "Всегда светлая"
                        ThemeMode.DARK -> "Всегда тёмная"
                    }
                )
                SegmentedSelector(
                    options = ThemeMode.entries,
                    selected = settings.themeMode,
                    onSelect = viewModel::setThemeMode,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) { mode ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (mode) {
                                ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                                ThemeMode.DARK -> Icons.Rounded.DarkMode
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(mode.title, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // ---------- Список ----------
            SettingsGroup("Список покупок") {
                GroupHeaderItem(colorIndex = 0, icon = Icons.AutoMirrored.Rounded.Sort, title = "Сортировка товаров")
                SortOrder.entries.forEach { order ->
                    RadioItem(
                        text = order.title,
                        selected = settings.sortOrder == order,
                        onClick = { viewModel.setSortOrder(order) }
                    )
                }
                GroupDivider()
                SwitchItem(
                    colorIndex = 4,
                    icon = Icons.Rounded.VisibilityOff,
                    title = "Скрывать купленные",
                    description = "Купленные позиции не показываются в списке",
                    checked = settings.hidePurchased,
                    onCheckedChange = viewModel::setHidePurchased
                )
                GroupDivider()
                GroupHeaderItem(
                    colorIndex = 3,
                    icon = Icons.Rounded.Payments,
                    title = "Валюта",
                    description = settings.currency.title
                )
                SegmentedSelector(
                    options = AppCurrency.entries,
                    selected = settings.currency,
                    onSelect = viewModel::setCurrency,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) { currency ->
                    Text(currency.symbol, style = MaterialTheme.typography.titleMedium)
                }
            }

            // ---------- Доступность ----------
            SettingsGroup("Доступность") {
                SwitchItem(
                    colorIndex = 3,
                    icon = Icons.Rounded.Contrast,
                    title = "Высокий контраст",
                    description = "Чёрно-белый фон и максимально чёткий текст для слабовидящих",
                    checked = settings.highContrast,
                    onCheckedChange = viewModel::setHighContrast
                )
                GroupDivider()
                GroupHeaderItem(
                    colorIndex = 1,
                    icon = Icons.Rounded.FormatSize,
                    title = "Размер шрифта",
                    description = settings.fontSize.title
                )
                SegmentedSelector(
                    options = FontSize.entries,
                    selected = settings.fontSize,
                    onSelect = viewModel::setFontSize,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) { size ->
                    // Буква «А» растёт вместе с размером — наглядно и без длинных подписей
                    Text("А", fontSize = (16 * size.scale).sp, fontWeight = FontWeight.SemiBold)
                }
                FontPreview(currencySymbol = settings.currency.symbol)
            }

            // ---------- Уведомления и звуки ----------
            SettingsGroup("Уведомления и звуки") {
                SwitchItem(
                    colorIndex = 0,
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Уведомления",
                    description = "Сообщать, когда фоновая задача обновила товары",
                    checked = settings.notificationsEnabled,
                    onCheckedChange = onNotificationsToggle
                )
                GroupDivider()
                SwitchItem(
                    colorIndex = 1,
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    title = "Звуки",
                    description = "Сигнал при отметке «куплено» и звук уведомлений",
                    checked = settings.soundEnabled,
                    onCheckedChange = viewModel::setSoundEnabled
                )
                OutlinedButton(
                    onClick = {
                        if (!viewModel.sendTestNotification()) {
                            showMessage("Уведомления запрещены в настройках Android")
                        }
                    },
                    enabled = settings.notificationsEnabled,
                    modifier = Modifier.padding(start = 72.dp, bottom = 16.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsNone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Проверить уведомление")
                }
            }

            // ---------- Напоминание о покупках ----------
            SettingsGroup("Напоминание о покупках") {
                SwitchItem(
                    colorIndex = 4,
                    icon = Icons.Rounded.EventRepeat,
                    title = "Раз в неделю",
                    description = if (settings.reminderEnabled) {
                        "${ReminderSchedule.dayInAccusative(settings.reminderDay).replaceFirstChar { it.uppercase() }} " +
                            "в ${ReminderSchedule.REMINDER_HOUR}:00 — что осталось купить"
                    } else {
                        "Уведомление о некупленных товарах в выбранный день"
                    },
                    checked = settings.reminderEnabled,
                    onCheckedChange = onReminderToggle
                )
                if (settings.reminderEnabled) {
                    SegmentedSelector(
                        options = (1..7).toList(),
                        selected = settings.reminderDay,
                        onSelect = { day -> viewModel.setReminder(true, day) },
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                    ) { day ->
                        Text(ReminderSchedule.shortDayNames[day - 1], style = MaterialTheme.typography.labelLarge)
                    }
                }
                OutlinedButton(
                    onClick = {
                        if (!viewModel.sendReminderNow()) {
                            showMessage("Уведомления запрещены в настройках Android")
                        }
                    },
                    modifier = Modifier.padding(start = 72.dp, bottom = 16.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsNone, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Напомнить сейчас")
                }
            }

            // ---------- Фоновое обновление ----------
            SettingsGroup("Фоновое обновление") {
                GroupHeaderItem(
                    colorIndex = 2,
                    icon = Icons.Rounded.Sync,
                    title = "Обновление товаров",
                    description = "Раз в 12 часов WorkManager обновляет бренд, фото и Nutri-Score " +
                        "товаров из Open Food Facts. Только при наличии интернета."
                )
                Column(
                    modifier = Modifier.padding(start = 72.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Последнее обновление: " +
                            (settings.lastSyncAt?.let(::formatDateTime) ?: "ещё не выполнялось"),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    val isBusy = uiState.syncState is SyncState.Running ||
                        uiState.syncState is SyncState.WaitingForNetwork
                    FilledTonalButton(onClick = viewModel::refreshNow, enabled = !isBusy) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Обновить сейчас")
                    }
                    SyncStatusText(uiState.syncState)
                    OutlinedButton(onClick = onOpenSyncLog) {
                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Журнал синхронизаций")
                    }
                }
            }

            // ---------- О приложении ----------
            SettingsGroup("О приложении") {
                GroupHeaderItem(
                    colorIndex = 4,
                    icon = Icons.Rounded.Info,
                    title = "Список покупок 1.0",
                    description = "Экзаменационный проект по Kotlin\nБайбусин Кайдар, группа ИС24Б-1"
                )
            }
        }
    }
}

/** Группа настроек: подпись + карточка на тональной поверхности (как в настройках Android 14+). */
@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        modifier = Modifier.padding(start = 72.dp)
    )
}

/** Строка-заголовок с иконкой (для групп с вариантами выбора). */
@Composable
private fun GroupHeaderItem(
    icon: ImageVector,
    title: String,
    description: String? = null,
    /** Номер пастельного цвета значка (см. tileColors). */
    colorIndex: Int = 0
) {
    val tile = tileColors(colorIndex)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TonalIcon(icon = icon, containerColor = tile.container, contentColor = tile.accent)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (description != null) {
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Строка с переключателем: нажатие на всю строку меняет значение. */
@Composable
private fun SwitchItem(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    colorIndex: Int = 0
) {
    val tile = tileColors(colorIndex)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onCheckedChange, role = Role.Switch)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TonalIcon(icon = icon, containerColor = tile.container, contentColor = tile.accent)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            // Галочка на «бегунке» включённого переключателя — деталь из гайдлайнов M3
            thumbContent = if (checked) {
                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(SwitchDefaults.IconSize)) }
            } else null
        )
    }
}

@Composable
private fun RadioItem(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(start = 60.dp, end = 16.dp)
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun SyncStatusText(state: SyncState) {
    val text = when (state) {
        SyncState.Idle -> return
        SyncState.WaitingForNetwork -> "Ожидание подключения к сети…"
        SyncState.Running -> "Обновление…"
        is SyncState.Success -> "Готово. Обновлено товаров: ${state.updatedCount}"
        SyncState.Failed -> "Не удалось обновить данные. Попробуйте позже"
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = if (state is SyncState.Failed) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    )
}

/**
 * Предпросмотр (как в макете): строка товара, нарисованная текущим шрифтом и контрастом.
 * Пользователь сразу видит, как будет выглядеть список, не выходя из настроек.
 */
@Composable
private fun FontPreview(currencySymbol: String) {
    val tile = tileColors(1)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tile.container),
                contentAlignment = Alignment.Center
            ) {
                Text("🍎", fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Яблоки", style = MaterialTheme.typography.titleMedium)
                Text(
                    "1 кг × 890 $currencySymbol",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text("890 $currencySymbol", style = MaterialTheme.typography.titleMedium)
        }
    }
}
