package kz.baibusin.shoppinglist.ui.synclog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.baibusin.shoppinglist.data.local.SyncLogEntity
import kz.baibusin.shoppinglist.data.local.SyncStatus
import kz.baibusin.shoppinglist.ui.AppViewModelProvider
import kz.baibusin.shoppinglist.ui.components.EmptyState
import kz.baibusin.shoppinglist.ui.components.LoadingState
import kz.baibusin.shoppinglist.ui.components.TonalIcon
import kz.baibusin.shoppinglist.ui.theme.tileColors
import kz.baibusin.shoppinglist.ui.util.formatDateTime

/** Экран 6: журнал синхронизаций — живое содержимое таблицы sync_log. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncLogScreen(
    onBack: () -> Unit,
    viewModel: SyncLogViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("Журнал синхронизаций") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (!entries.isNullOrEmpty()) {
                        IconButton(onClick = viewModel::clear) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Очистить журнал")
                        }
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::syncNow,
                // Подпись для TalkBack: текст расширенной кнопки сам не озвучивается
                icon = { Icon(Icons.Rounded.Sync, contentDescription = "Обновить сейчас") },
                text = { Text("Обновить сейчас") }
            )
        }
    ) { innerPadding ->
        val log = entries
        when {
            log == null -> LoadingState(Modifier.padding(innerPadding))
            log.isEmpty() -> EmptyState(
                emoji = "🔄",
                title = "Журнал пуст",
                message = "Здесь появится каждая синхронизация: ожидание, выполнение и результат",
                modifier = Modifier.padding(innerPadding)
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                // Снизу место под кнопку, чтобы она не закрывала последнюю запись
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(log, key = { it.id }) { entry ->
                    SyncLogCard(entry, modifier = Modifier.animateItem())
                }
            }
        }
    }
}

@Composable
private fun SyncLogCard(entry: SyncLogEntity, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (icon, container, content) = when (entry.status) {
        SyncStatus.WAITING -> Triple(Icons.Rounded.HourglassTop, tileColors(3).container, tileColors(3).accent)
        SyncStatus.RUNNING -> Triple(Icons.Rounded.Sync, tileColors(2).container, tileColors(2).accent)
        SyncStatus.SUCCESS -> Triple(Icons.Rounded.CheckCircle, tileColors(0).container, tileColors(0).accent)
        SyncStatus.FAILED -> Triple(Icons.Rounded.ErrorOutline, colors.errorContainer, colors.onErrorContainer)
        SyncStatus.CANCELLED -> Triple(Icons.Rounded.Block, colors.surfaceContainerHighest, colors.onSurfaceVariant)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            TonalIcon(icon = icon, containerColor = container, contentColor = content)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.status.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${formatDateTime(entry.startedAt)} · ${if (entry.isManual) "вручную" else "по расписанию"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                val details = entry.message
                    ?: if (entry.status == SyncStatus.SUCCESS) {
                        "Проверено: ${entry.checkedCount}, обновлено: ${entry.updatedCount}"
                    } else null
                if (details != null) {
                    Text(details, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}
