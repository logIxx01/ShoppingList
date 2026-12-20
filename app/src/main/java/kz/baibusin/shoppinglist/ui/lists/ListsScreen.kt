package kz.baibusin.shoppinglist.ui.lists

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.baibusin.shoppinglist.data.local.ShoppingListEntity
import kz.baibusin.shoppinglist.data.local.ShoppingListWithStats
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.ui.AppViewModelProvider
import kz.baibusin.shoppinglist.domain.ShoppingCalculator
import kz.baibusin.shoppinglist.ui.components.BudgetDialog
import kz.baibusin.shoppinglist.ui.components.ConfirmDialog
import kz.baibusin.shoppinglist.ui.components.EmptyState
import kz.baibusin.shoppinglist.ui.components.LoadingState
import kz.baibusin.shoppinglist.ui.components.NameInputDialog
import kz.baibusin.shoppinglist.ui.theme.LocalHighContrast
import kz.baibusin.shoppinglist.ui.theme.TileColors
import kz.baibusin.shoppinglist.ui.theme.tileColors
import kz.baibusin.shoppinglist.ui.util.formatMoney

/** Иконки плиток списков — подбираются по номеру списка, чтобы плитки различались. */
private val TileIcons: List<ImageVector> = listOf(
    Icons.Rounded.ShoppingBasket,
    Icons.Rounded.Eco,
    Icons.Rounded.LocalCafe,
    Icons.Rounded.Celebration,
    Icons.Rounded.Restaurant,
    Icons.Rounded.LocalGroceryStore
)

/**
 * Экран 1: все списки покупок (дизайн «Яркие плитки»).
 * Сверху — приветствие и сводка, ниже — поиск по спискам и сетка цветных плиток,
 * внизу — плавающая панель навигации.
 */
@Composable
fun ListsScreen(
    onOpenList: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit,
    viewModel: ListsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var listToRename by remember { mutableStateOf<ShoppingListEntity?>(null) }
    var listToDelete by remember { mutableStateOf<ShoppingListEntity?>(null) }
    var listForBudget by remember { mutableStateOf<ShoppingListWithStats?>(null) }
    var listToCopy by remember { mutableStateOf<ShoppingListEntity?>(null) }
    var query by rememberSaveable { mutableStateOf("") }

    Scaffold(
        bottomBar = {
            HomeBottomBar(
                onNewList = { showCreateDialog = true },
                onOpenStats = onOpenStats,
                onOpenSettings = onOpenSettings
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            LoadingState(Modifier.padding(innerPadding))
            return@Scaffold
        }

        val filtered = uiState.lists.filter { it.list.name.contains(query.trim(), ignoreCase = true) }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                HomeHeader(lists = uiState.lists, currency = uiState.currency)
            }

            if (uiState.lists.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState(
                        emoji = "🛒",
                        title = "Списков пока нет",
                        message = "Нажмите «Новый» внизу и запланируйте первые покупки",
                        modifier = Modifier.height(380.dp)
                    )
                }
            } else {
                item(key = "search", span = { GridItemSpan(maxLineSpan) }) {
                    ListSearchField(query = query, onQueryChange = { query = it })
                }
                if (filtered.isEmpty()) {
                    item(key = "nothing", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Списков с таким названием нет",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                itemsIndexed(filtered, key = { _, stats -> stats.list.id }) { index, stats ->
                    // Цвет и иконка привязаны к id списка, поэтому не «прыгают» при поиске
                    val colorIndex = stats.list.id.toInt()
                    ListTile(
                        stats = stats,
                        currency = uiState.currency,
                        colors = tileColors(colorIndex),
                        icon = TileIcons[Math.floorMod(colorIndex, TileIcons.size)],
                        animationIndex = index,
                        onClick = { onOpenList(stats.list.id) },
                        onRename = { listToRename = stats.list },
                        onDelete = { listToDelete = stats.list },
                        onBudget = { listForBudget = stats },
                        onCopy = { listToCopy = stats.list },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        NameInputDialog(
            title = "Новый список",
            label = "Например: «Продукты на неделю»",
            confirmText = "Создать",
            icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
            onConfirm = { name ->
                showCreateDialog = false
                viewModel.createList(name, onCreated = onOpenList)
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    listToRename?.let { list ->
        NameInputDialog(
            title = "Переименовать список",
            label = "Название",
            confirmText = "Сохранить",
            icon = Icons.Rounded.DriveFileRenameOutline,
            initialValue = list.name,
            onConfirm = { newName ->
                viewModel.renameList(list, newName)
                listToRename = null
            },
            onDismiss = { listToRename = null }
        )
    }

    listForBudget?.let { stats ->
        BudgetDialog(
            listName = stats.list.name,
            currentBudget = stats.list.budget,
            currentTotal = stats.totalPrice,
            currency = uiState.currency,
            onSave = { budget ->
                viewModel.setBudget(stats.list, budget)
                listForBudget = null
            },
            onDismiss = { listForBudget = null }
        )
    }

    listToCopy?.let { list ->
        NameInputDialog(
            title = "Копировать как шаблон",
            label = "Название нового списка",
            confirmText = "Создать копию",
            icon = Icons.Rounded.ContentCopy,
            initialValue = "${list.name} (копия)",
            onConfirm = { name ->
                listToCopy = null
                viewModel.duplicateList(list, name, onCreated = onOpenList)
            },
            onDismiss = { listToCopy = null }
        )
    }

    listToDelete?.let { list ->
        ConfirmDialog(
            title = "Удалить список?",
            message = "Список «${list.name}» и все товары в нём будут удалены без возможности восстановления.",
            confirmText = "Удалить",
            icon = Icons.Rounded.DeleteOutline,
            onConfirm = {
                viewModel.deleteList(list)
                listToDelete = null
            },
            onDismiss = { listToDelete = null }
        )
    }
}

/** Приветствие и две «таблетки» со сводкой по всем спискам. */
@Composable
private fun HomeHeader(lists: List<ShoppingListWithStats>, currency: AppCurrency) {
    val remaining = lists.sumOf { it.remainingPrice }
    val itemsLeft = lists.sumOf { it.itemCount - it.purchasedCount }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Что купим\nсегодня?",
            style = MaterialTheme.typography.displaySmall
        )
        if (lists.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryPill(
                    label = "Осталось потратить",
                    value = formatMoney(remaining, currency),
                    container = MaterialTheme.colorScheme.primaryContainer,
                    content = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1.4f)
                )
                SummaryPill(
                    label = "Купить",
                    value = "$itemsLeft поз.",
                    container = MaterialTheme.colorScheme.surfaceContainerHigh,
                    content = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryPill(
    label: String,
    value: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier
) {
    Surface(color = container, contentColor = content, shape = MaterialTheme.shapes.large, modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Поле поиска по названиям списков: без обводки, на тональной поверхности. */
@Composable
private fun ListSearchField(query: String, onQueryChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Найти список") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Очистить поиск")
                }
            }
        } else null,
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Цветная плитка списка: покачивающаяся иконка, название, прогресс и сумма.
 * В режиме для слабовидящих иконка не двигается (меньше отвлекающей анимации).
 */
@Composable
private fun ListTile(
    stats: ShoppingListWithStats,
    currency: AppCurrency,
    colors: TileColors,
    icon: ImageVector,
    animationIndex: Int,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onBudget: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val highContrast = LocalHighContrast.current
    val budget = stats.list.budget
    val budgetLeft = ShoppingCalculator.budgetLeft(budget, stats.totalPrice)
    val overBudget = budgetLeft != null && budgetLeft < 0
    // Перерасход: плитка окрашивается в цвет ошибки (во всех темах, включая контрастную)
    val tile = if (overBudget) {
        TileColors(
            container = MaterialTheme.colorScheme.errorContainer,
            accent = MaterialTheme.colorScheme.onErrorContainer,
            content = MaterialTheme.colorScheme.onErrorContainer
        )
    } else {
        colors
    }
    val progress = if (stats.itemCount == 0) 0f else stats.purchasedCount.toFloat() / stats.itemCount
    val isDone = stats.itemCount > 0 && stats.purchasedCount == stats.itemCount

    // Полоса прогресса плавно «наполняется» при появлении плитки и при изменениях
    val animatedProgress = remember { Animatable(0f) }
    LaunchedEffect(progress) {
        animatedProgress.animateTo(progress, tween(durationMillis = 900, easing = FastOutSlowInEasing))
    }

    // Лёгкое покачивание иконки; у соседних плиток со сдвигом по времени
    val bob = rememberInfiniteTransition(label = "bob")
    val offsetY by bob.animateFloat(
        initialValue = 0f,
        targetValue = if (highContrast) 0f else -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(animationIndex * 350)
        ),
        label = "bobOffset"
    )

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = tile.container, contentColor = tile.content),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .heightIn(min = 176.dp)
                .padding(start = 16.dp, top = 16.dp, end = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tile.accent,
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer { translationY = offsetY.dp.toPx() }
                )
                Spacer(Modifier.weight(1f))
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Действия со списком «${stats.list.name}»")
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Переименовать") },
                            leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onRename()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (budget == null) "Задать бюджет" else "Изменить бюджет") },
                            leadingIcon = { Icon(Icons.Rounded.Savings, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onBudget()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Копировать как шаблон") },
                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onCopy()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Удалить") },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(end = 12.dp)) {
                Text(
                    text = stats.list.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = when {
                        stats.itemCount == 0 -> "Пока пусто"
                        isDone -> "Всё куплено"
                        else -> "${stats.purchasedCount} из ${stats.itemCount}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tile.content.copy(alpha = if (highContrast) 1f else 0.75f)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (budget == null) {
                        formatMoney(stats.totalPrice, currency)
                    } else {
                        "${formatMoney(stats.totalPrice, currency)} из ${formatMoney(budget, currency)}"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
                if (overBudget) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Перерасход ${formatMoney(-budgetLeft!!, currency)}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress.value },
                    color = tile.content,
                    trackColor = tile.content.copy(alpha = 0.15f),
                    strokeCap = StrokeCap.Round,
                    drawStopIndicator = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
            }
        }
    }
}

/**
 * Плавающая панель навигации внизу (как в макете): тёмная «капсула»,
 * активный раздел выделен коралловой таблеткой с подписью.
 */
@Composable
private fun HomeBottomBar(onNewList: () -> Unit, onOpenStats: () -> Unit, onOpenSettings: () -> Unit) {
    // На светлой теме панель тёмная (как в макете); на тёмной — тёмно-серая, чтобы не слепила.
    // В режиме высокого контраста — всегда инверсная (максимальный контраст с фоном).
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    val useInverse = !isDark || LocalHighContrast.current
    Surface(
        color = if (useInverse) scheme.inverseSurface else scheme.surfaceContainerHighest,
        contentColor = if (useInverse) scheme.inverseOnSurface else scheme.onSurface,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ViewList, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Списки", style = MaterialTheme.typography.labelLarge)
                }
            }
            BarAction(icon = Icons.Rounded.Add, label = "Новый", onClick = onNewList)
            BarAction(icon = Icons.Rounded.PieChart, label = "Траты", onClick = onOpenStats)
            BarAction(icon = Icons.Rounded.Settings, label = "Настройки", onClick = onOpenSettings)
        }
    }
}

@Composable
private fun BarAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.Transparent, shape = RoundedCornerShape(20.dp)) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
