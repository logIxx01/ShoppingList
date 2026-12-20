package kz.baibusin.shoppinglist.ui.listdetail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kz.baibusin.shoppinglist.ui.theme.tileColors
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kz.baibusin.shoppinglist.data.local.ShoppingItemEntity
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.data.model.Category
import kz.baibusin.shoppinglist.data.model.SortOrder
import kz.baibusin.shoppinglist.domain.ShoppingCalculator
import kz.baibusin.shoppinglist.ui.AppViewModelProvider
import kz.baibusin.shoppinglist.ui.components.EmptyState
import kz.baibusin.shoppinglist.ui.components.ItemEditDialog
import kz.baibusin.shoppinglist.ui.components.LoadingState
import kz.baibusin.shoppinglist.ui.theme.LocalHighContrast
import kz.baibusin.shoppinglist.ui.util.formatMoney

/** Экран 2: товары одного списка. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailScreen(
    onBack: () -> Unit,
    onSearchProducts: (Long) -> Unit,
    viewModel: ListDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ShoppingItemEntity?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }

    val onDeleteItem: (ShoppingItemEntity) -> Unit = { item ->
        viewModel.deleteItem(item)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "«${item.name}» удалён",
                actionLabel = "Отменить",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.restoreItem(item)
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumTopAppBar(
                title = { Text(uiState.listName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { onSearchProducts(viewModel.listId) }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Найти продукт")
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Ещё")
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Удалить купленные") },
                                leadingIcon = { Icon(Icons.Rounded.DeleteSweep, contentDescription = null) },
                                enabled = uiState.purchasedCount > 0,
                                onClick = {
                                    menuExpanded = false
                                    viewModel.clearPurchased()
                                }
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = {
            TotalBar(
                total = uiState.total,
                remaining = uiState.remaining,
                currency = uiState.currency,
                onAdd = { showAddDialog = true }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        // Ручная сортировка: локальная копия порядка меняется сразу при перетаскивании,
        // а в базу (Room) новый порядок записывается, когда пользователь отпускает карточку
        val gridState = rememberLazyGridState()
        val haptic = LocalHapticFeedback.current
        var manualOrder by remember { mutableStateOf(uiState.items) }
        LaunchedEffect(uiState.items) { manualOrder = uiState.items }
        val reorderState = rememberReorderableLazyGridState(gridState) { from, to ->
            manualOrder = manualOrder.toMutableList().apply {
                val fromIndex = indexOfFirst { it.id == from.key }
                val toIndex = indexOfFirst { it.id == to.key }
                if (fromIndex >= 0 && toIndex >= 0) add(toIndex, removeAt(fromIndex))
            }
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }

        if (uiState.isLoading) {
            LoadingState(Modifier.padding(innerPadding))
            return@Scaffold
        }

        // Товары — сетка из двух колонок с крупными картинками (дизайн «Яркие плитки»)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Прогресс покупок и фильтры
            item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                ListHeader(
                    purchased = uiState.purchasedCount,
                    totalCount = uiState.totalCount,
                    sortOrder = uiState.sortOrder,
                    hidePurchased = uiState.hidePurchased,
                    budget = uiState.budget,
                    total = uiState.total,
                    currency = uiState.currency,
                    onSortChange = viewModel::setSortOrder,
                    onHidePurchasedChange = viewModel::setHidePurchased
                )
            }

            if (uiState.items.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    val isListEmpty = uiState.totalCount == 0
                    EmptyState(
                        emoji = if (isListEmpty) "📝" else "🎉",
                        title = if (isListEmpty) "Список пуст" else "Всё куплено!",
                        message = if (isListEmpty) {
                            "Добавьте товар кнопкой «+» внизу или найдите продукт через поиск"
                        } else {
                            "Купленные товары скрыты фильтром «Скрыть купленные»"
                        },
                        modifier = Modifier.height(400.dp)
                    )
                }
            } else if (uiState.sortOrder == SortOrder.CATEGORY) {
                // Группировка по категориям: заголовок на всю ширину, под ним плитки товаров
                uiState.items.groupBy { it.category }.forEach { (category, itemsInCategory) ->
                    item(key = "header_${category.name}", span = { GridItemSpan(maxLineSpan) }) {
                        CategoryHeader(category = category, count = itemsInCategory.size)
                    }
                    items(itemsInCategory, key = { it.id }) { item ->
                        ProductTile(
                            item = item,
                            currency = uiState.currency,
                            onToggle = { viewModel.togglePurchased(item) },
                            onEdit = { itemToEdit = item },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            } else if (uiState.sortOrder == SortOrder.MANUAL) {
                // Долгое нажатие поднимает карточку, её можно перетащить на новое место
                items(manualOrder, key = { it.id }) { item ->
                    ReorderableItem(reorderState, key = item.id) { isDragging ->
                        val lift by animateFloatAsState(if (isDragging) 1.05f else 1f, label = "dragScale")
                        val elevation by animateDpAsState(if (isDragging) 12.dp else 0.dp, label = "dragElevation")
                        ProductTile(
                            item = item,
                            currency = uiState.currency,
                            onToggle = { viewModel.togglePurchased(item) },
                            onEdit = { itemToEdit = item },
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = lift
                                    scaleY = lift
                                }
                                .shadow(elevation, RoundedCornerShape(22.dp))
                                .longPressDraggableHandle(
                                    onDragStarted = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                                    onDragStopped = { viewModel.saveOrder(manualOrder.map { it.id }) }
                                )
                        )
                    }
                }
            } else {
                items(uiState.items, key = { it.id }) { item ->
                    ProductTile(
                        item = item,
                        currency = uiState.currency,
                        onToggle = { viewModel.togglePurchased(item) },
                        onEdit = { itemToEdit = item },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        ItemEditDialog(
            title = "Новый товар",
            currency = uiState.currency,
            confirmText = "Добавить",
            onConfirm = { name, category, quantity, price ->
                viewModel.addItem(name, category, quantity, price)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    itemToEdit?.let { item ->
        ItemEditDialog(
            title = "Изменить товар",
            currency = uiState.currency,
            confirmText = "Сохранить",
            initialName = item.name,
            initialCategory = item.category,
            initialQuantity = item.quantity,
            initialPrice = item.price,
            onConfirm = { name, category, quantity, price ->
                viewModel.updateItem(
                    item.copy(name = name, category = category, quantity = quantity, price = price)
                )
                itemToEdit = null
            },
            onDelete = {
                itemToEdit = null
                onDeleteItem(item)
            },
            onDismiss = { itemToEdit = null }
        )
    }
}

/** Прогресс покупок + чипы сортировки и фильтра (настройки сохраняются в DataStore). */
@Composable
private fun ListHeader(
    purchased: Int,
    totalCount: Int,
    sortOrder: SortOrder,
    hidePurchased: Boolean,
    budget: Double?,
    total: Double,
    currency: AppCurrency,
    onSortChange: (SortOrder) -> Unit,
    onHidePurchasedChange: (Boolean) -> Unit
) {
    Column {
        if (budget != null) {
            BudgetBanner(budget = budget, total = total, currency = currency)
        }
        if (totalCount > 0) {
            Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Куплено $purchased из $totalCount",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${purchased * 100 / totalCount}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { purchased.toFloat() / totalCount },
                    strokeCap = StrokeCap.Round,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )
            }
        }

        if (sortOrder == SortOrder.MANUAL) {
            Text(
                text = "Удерживайте карточку и перетащите её, чтобы изменить порядок",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp)
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SortOrder.entries) { order ->
                val selected = order == sortOrder
                FilterChip(
                    selected = selected,
                    onClick = { onSortChange(order) },
                    label = { Text(order.title) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null
                )
            }
            item {
                FilterChip(
                    selected = hidePurchased,
                    onClick = { onHidePurchasedChange(!hidePurchased) },
                    label = { Text("Скрыть купленные") },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun CategoryHeader(category: Category, count: Int) {
    Row(
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = category.emoji, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.width(8.dp))
        Text(
            text = category.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}


/**
 * Плитка товара: крупная картинка на пастельном фоне категории, название, цена и количество.
 * Кружок в углу картинки отмечает товар купленным (с «пружинной» анимацией галочки),
 * нажатие на плитку открывает редактирование (там же — удаление с отменой).
 */
@Composable
private fun ProductTile(
    item: ShoppingItemEntity,
    currency: AppCurrency,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val highContrast = LocalHighContrast.current
    // В режиме для слабовидящих купленные товары не делаем полупрозрачными — только зачёркиваем
    val contentAlpha by animateFloatAsState(
        targetValue = if (item.isPurchased && !highContrast) 0.55f else 1f,
        label = "purchasedAlpha"
    )
    val tile = item.category.tileColors()

    Card(
        onClick = onEdit,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(tile.container),
                contentAlignment = Alignment.Center
            ) {
                if (item.imageUrl.isNullOrBlank()) {
                    Text(
                        text = item.category.emoji,
                        fontSize = 46.sp,
                        modifier = Modifier.alpha(contentAlpha)
                    )
                } else {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(contentAlpha)
                    )
                }
                PurchasedCheck(
                    checked = item.isPurchased,
                    itemName = item.name,
                    onToggle = onToggle,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                textDecoration = if (item.isPurchased) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.alpha(contentAlpha)
            )
            item.brand?.takeIf { it.isNotBlank() }?.let { brand ->
                Text(
                    text = brand,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.alpha(contentAlpha)
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(contentAlpha)
            ) {
                Text(
                    text = formatMoney(ShoppingCalculator.itemTotal(item), currency),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${item.quantity} шт.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Кружок «куплено» в углу картинки. Зона нажатия 48 dp, для TalkBack — флажок. */
@Composable
private fun PurchasedCheck(
    checked: Boolean,
    itemName: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "checkScale"
    )
    val background by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.inverseSurface else MaterialTheme.colorScheme.surface,
        label = "checkBackground"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = "Куплено: $itemName" },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(background)
                .border(2.dp, MaterialTheme.colorScheme.inverseSurface, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier
                    .size(18.dp)
                    .scale(checkScale)
            )
        }
    }
}

/**
 * Нижняя коралловая панель (как в макете): сколько осталось купить, общий итог
 * и круглая кнопка «добавить товар». Сумма меняется с анимацией «прокрутки».
 */
@Composable
private fun TotalBar(total: Double, remaining: Double, currency: AppCurrency, onAdd: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 20.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Осталось купить", style = MaterialTheme.typography.labelLarge)
                AnimatedContent(
                    targetState = formatMoney(remaining, currency),
                    transitionSpec = {
                        (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                    },
                    label = "remaining"
                ) { text ->
                    Text(text, style = MaterialTheme.typography.headlineSmall, maxLines = 1)
                }
            }
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 12.dp)) {
                Text("Итого", style = MaterialTheme.typography.labelMedium)
                Text(formatMoney(total, currency), style = MaterialTheme.typography.titleSmall, maxLines = 1)
            }
            Surface(
                onClick = onAdd,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onPrimary,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, contentDescription = "Добавить товар", modifier = Modifier.size(26.dp))
                }
            }
        }
    }
}

/**
 * Плашка бюджета: сколько ещё можно потратить или насколько бюджет превышен.
 * При перерасходе — цвет ошибки и значок предупреждения.
 */
@Composable
private fun BudgetBanner(budget: Double, total: Double, currency: AppCurrency) {
    val left = ShoppingCalculator.budgetLeft(budget, total) ?: return
    val over = left < 0
    Surface(
        color = if (over) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
        contentColor = if (over) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (over) Icons.Rounded.WarningAmber else Icons.Rounded.Savings,
                contentDescription = null
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (over) "Бюджет превышен" else "В рамках бюджета",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    "Бюджет ${formatMoney(budget, currency)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = if (over) "−${formatMoney(-left, currency)}" else "+${formatMoney(left, currency)}",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
