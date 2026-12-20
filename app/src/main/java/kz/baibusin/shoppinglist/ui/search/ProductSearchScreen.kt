package kz.baibusin.shoppinglist.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kz.baibusin.shoppinglist.data.model.Product
import kz.baibusin.shoppinglist.ui.AppViewModelProvider
import kz.baibusin.shoppinglist.ui.components.EmptyState
import kz.baibusin.shoppinglist.ui.components.ErrorState
import kz.baibusin.shoppinglist.ui.components.ItemEditDialog
import kz.baibusin.shoppinglist.ui.components.LoadingState
import kz.baibusin.shoppinglist.ui.components.NutriScoreBadge
import kz.baibusin.shoppinglist.ui.components.ProductImage
import kz.baibusin.shoppinglist.ui.util.formatDateTime

/** Быстрые запросы-подсказки (латиницей Open Food Facts находит больше). */
private val quickQueries = listOf("milk", "bread", "cheese", "coca cola", "snickers", "rice", "apple juice")

/** Экран 3: поиск продуктов через Open Food Facts API. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductSearchScreen(
    onBack: () -> Unit,
    viewModel: ProductSearchViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currency by viewModel.currency.collectAsStateWithLifecycle()
    val keyboard = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    val startSearch = {
        keyboard?.hide()
        viewModel.search()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Поиск продуктов") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Строка поиска в стиле M3 Search bar: «таблетка» на тональной поверхности
            TextField(
                value = uiState.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Молоко, rice, nutella…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Очистить")
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { startSearch() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when (val result = uiState.result) {
                SearchResult.Idle -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        "Популярные запросы",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        quickQueries.forEach { query ->
                            SuggestionChip(
                                onClick = {
                                    viewModel.onQueryChange(query)
                                    startSearch()
                                },
                                label = { Text(query) }
                            )
                        }
                    }
                    EmptyState(
                        emoji = "🔎",
                        title = "Найдите продукт",
                        message = "Фото, бренд и Nutri-Score подтянутся из открытой базы Open Food Facts",
                        modifier = Modifier.weight(1f)
                    )
                }

                SearchResult.Loading -> LoadingState()

                SearchResult.Empty -> EmptyState(
                    emoji = "🤷",
                    title = "Ничего не найдено",
                    message = "Попробуйте другой запрос, например название на английском"
                )

                is SearchResult.Error -> ErrorState(message = result.message, onRetry = startSearch)

                is SearchResult.Success -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    result.savedAt?.let { savedAt ->
                        item(key = "offline") { OfflineBanner(savedAt = savedAt, onRetry = startSearch) }
                    }
                    item {
                        Text(
                            "Найдено: ${result.products.size}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                        )
                    }
                    items(result.products, key = { it.barcode }) { product ->
                        ProductCard(product = product, onAdd = { selectedProduct = product })
                    }
                    item {
                        Text(
                            "Данные: Open Food Facts (openfoodfacts.org)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }

    selectedProduct?.let { product ->
        ItemEditDialog(
            title = "Добавить в список",
            currency = currency,
            confirmText = "Добавить",
            initialName = product.name,
            initialCategory = product.category,
            onConfirm = { name, category, quantity, price ->
                viewModel.addToList(product, name, category, quantity, price)
                selectedProduct = null
                scope.launch { snackbarHostState.showSnackbar("«$name» добавлен в список") }
            },
            onDismiss = { selectedProduct = null }
        )
    }
}

/** Плашка «нет связи»: ниже показаны продукты, сохранённые при прошлом поиске. */
@Composable
private fun OfflineBanner(savedAt: Long, onRetry: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.CloudOff, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Нет связи с сервером", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Показаны данные от ${formatDateTime(savedAt)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onRetry) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Повторить")
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, onAdd: () -> Unit) {
    Card(
        onClick = onAdd,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(imageUrl = product.imageUrl, category = product.category, size = 72.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val details = listOfNotNull(product.brand, product.quantity).joinToString(" · ")
                if (details.isNotEmpty()) {
                    Text(
                        details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${product.category.emoji} ${product.category.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clipToChip()
                    )
                    product.nutriScore?.let { NutriScoreBadge(grade = it) }
                }
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalIconButton(onClick = onAdd) {
                Icon(Icons.Rounded.Add, contentDescription = "Добавить «${product.name}» в список")
            }
        }
    }
}

/** Небольшая тональная «плашка» для категории. */
@Composable
private fun Modifier.clipToChip(): Modifier = this
    .then(
        Modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
