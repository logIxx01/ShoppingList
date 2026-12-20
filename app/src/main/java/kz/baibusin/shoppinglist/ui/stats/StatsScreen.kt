package kz.baibusin.shoppinglist.ui.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.baibusin.shoppinglist.data.local.CategoryStat
import kz.baibusin.shoppinglist.data.local.ShoppingListWithStats
import kz.baibusin.shoppinglist.data.model.AppCurrency
import kz.baibusin.shoppinglist.data.model.Category
import kz.baibusin.shoppinglist.ui.AppViewModelProvider
import kz.baibusin.shoppinglist.ui.components.EmptyState
import kz.baibusin.shoppinglist.ui.components.LoadingState
import kz.baibusin.shoppinglist.ui.util.formatMoney

/** Экран 5: статистика трат — кольцевая диаграмма по категориям и сравнение списков. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    onBack: () -> Unit,
    viewModel: StatsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("Траты") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> LoadingState(Modifier.padding(innerPadding))
            uiState.isEmpty -> EmptyState(
                emoji = "📊",
                title = "Пока нечего считать",
                message = "Добавьте товары с ценами — здесь появится статистика трат по категориям",
                modifier = Modifier.padding(innerPadding)
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "summary") { SummaryRow(uiState) }
                item(key = "chart") { CategoryChartCard(uiState.categories, uiState.total, uiState.currency) }
                if (uiState.lists.isNotEmpty()) {
                    item(key = "lists") { ListsComparisonCard(uiState.lists, uiState.currency) }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(state: StatsUiState) {
    val percent = if (state.total > 0) (state.purchased / state.total * 100).toInt() else 0
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatPill(
            label = "Запланировано",
            value = formatMoney(state.total, state.currency),
            container = MaterialTheme.colorScheme.primaryContainer,
            content = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f)
        )
        StatPill(
            label = "Куплено · $percent%",
            value = formatMoney(state.purchased, state.currency),
            container = MaterialTheme.colorScheme.secondaryContainer,
            content = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatPill(label: String, value: String, container: Color, content: Color, modifier: Modifier) {
    Surface(color = container, contentColor = content, shape = MaterialTheme.shapes.large, modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Кольцевая диаграмма (рисуется на Canvas) с легендой. Сектора «разворачиваются» при открытии. */
@Composable
private fun CategoryChartCard(categories: List<CategoryStat>, total: Double, currency: AppCurrency) {
    // Если цены не указаны, считаем доли по количеству позиций
    val useCount = total <= 0.0
    val values = categories.map { if (useCount) it.itemCount.toDouble() else it.total }
    val sum = values.sum().takeIf { it > 0 } ?: 1.0
    val colors = categories.map { chartColor(it.category) }
    val track = MaterialTheme.colorScheme.surfaceContainerHighest

    val sweep = remember { Animatable(0f) }
    LaunchedEffect(categories) {
        sweep.snapTo(0f)
        sweep.animateTo(1f, tween(durationMillis = 1100, easing = FastOutSlowInEasing))
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("По категориям", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(200.dp)
                    .semantics {
                        contentDescription = "Диаграмма трат по категориям: " +
                            categories.joinToString { "${it.category.title} ${formatMoney(it.total, currency)}" }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 28.dp.toPx()
                    val inset = strokeWidth / 2
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)
                    drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(strokeWidth))
                    var start = -90f
                    val gap = if (values.size > 1) 2f else 0f
                    values.forEachIndexed { index, value ->
                        val angle = (value / sum * 360f).toFloat() * sweep.value
                        if (angle > gap) {
                            drawArc(
                                color = colors[index],
                                startAngle = start + gap / 2,
                                sweepAngle = angle - gap,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(strokeWidth, cap = StrokeCap.Butt)
                            )
                        }
                        start += angle
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (useCount) "${categories.sumOf { it.itemCount }} поз." else formatMoney(total, currency),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        "${categories.size} категорий",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            categories.forEachIndexed { index, stat ->
                LegendRow(stat, colors[index], percent = (values[index] / sum * 100).toInt(), currency = currency)
            }
        }
    }
}

@Composable
private fun LegendRow(stat: CategoryStat, color: Color, percent: Int, currency: AppCurrency) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(12.dp))
        Text(stat.category.emoji)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(stat.category.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "${stat.itemCount} поз. · $percent%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(formatMoney(stat.total, currency), style = MaterialTheme.typography.titleSmall)
    }
}

/**
 * Сравнение списков: длина полосы — стоимость списка относительно самого дорогого,
 * тёмная часть — уже купленное, вертикальная черта — бюджет (если задан).
 */
@Composable
private fun ListsComparisonCard(lists: List<ShoppingListWithStats>, currency: AppCurrency) {
    val maxValue = lists.maxOf { maxOf(it.totalPrice, it.list.budget ?: 0.0) }.takeIf { it > 0 } ?: 1.0
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("По спискам", style = MaterialTheme.typography.titleMedium)
            lists.forEach { stats -> ListBar(stats, maxValue, currency) }
        }
    }
}

@Composable
private fun ListBar(stats: ShoppingListWithStats, maxValue: Double, currency: AppCurrency) {
    val budget = stats.list.budget
    val over = budget != null && stats.totalPrice > budget
    val barColor = if (over) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val grow = remember { Animatable(0f) }
    LaunchedEffect(stats.totalPrice) { grow.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stats.list.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(formatMoney(stats.totalPrice, currency), style = MaterialTheme.typography.titleSmall)
        }
        Spacer(Modifier.height(6.dp))
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
        ) {
            val full = maxWidth
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            )
            val totalFraction = (stats.totalPrice / maxValue).toFloat() * grow.value
            val boughtFraction = ((stats.totalPrice - stats.remainingPrice) / maxValue).toFloat() * grow.value
            Box(
                Modifier
                    .width(full * totalFraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(barColor.copy(alpha = 0.4f))
            )
            Box(
                Modifier
                    .width(full * boughtFraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(barColor)
            )
            if (budget != null) {
                Box(
                    Modifier
                        .padding(start = (full * (budget / maxValue).toFloat() - 2.dp).coerceAtLeast(0.dp))
                        .width(3.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.onSurface)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = buildString {
                append("Куплено ${stats.purchasedCount} из ${stats.itemCount}")
                if (budget != null) {
                    append(" · бюджет ${formatMoney(budget, currency)}")
                    if (over) append(" — превышен")
                }
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (over) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Цвета секторов диаграммы: у каждой категории свой; на тёмном фоне — светлее. */
@Composable
private fun chartColor(category: Category): Color {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val light = listOf(
        0xFF2E9E4F, 0xFF3B6FE0, 0xFFD63E1E, 0xFFD49A00, 0xFF8D6E63,
        0xFF00A3B4, 0xFF7C4DDB, 0xFFE0558A, 0xFF5B6070, 0xFF9AA0AE
    )
    val darkColors = listOf(
        0xFF6FD58E, 0xFF8FB0FF, 0xFFFF8A6B, 0xFFFFD45C, 0xFFC9A79A,
        0xFF5FDDEB, 0xFFB79CFF, 0xFFFF94BB, 0xFFB4B8C4, 0xFFE2E4EA
    )
    return Color((if (dark) darkColors else light)[category.ordinal % light.size])
}
