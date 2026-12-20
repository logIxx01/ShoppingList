package kz.baibusin.shoppinglist.data.repository

import androidx.work.WorkManager
import kotlinx.coroutines.flow.Flow
import kz.baibusin.shoppinglist.data.local.SyncDao
import kz.baibusin.shoppinglist.data.local.SyncLogEntity
import kz.baibusin.shoppinglist.data.local.SyncStatus
import kz.baibusin.shoppinglist.worker.ProductRefreshWorker

/** Запуск синхронизации вручную и журнал всех запусков (таблица sync_log). */
class SyncRepository(
    private val dao: SyncDao,
    private val workManager: WorkManager
) {

    fun observeLog(): Flow<List<SyncLogEntity>> = dao.observeLog()

    /** Сначала пишет в таблицу «Ожидание», затем ставит задачу в очередь WorkManager. */
    suspend fun syncNow() {
        val request = ProductRefreshWorker.manualRequest()
        dao.cancelOpenManual(System.currentTimeMillis())
        dao.insert(
            SyncLogEntity(workId = request.id.toString(), isManual = true, status = SyncStatus.WAITING)
        )
        ProductRefreshWorker.enqueueManual(workManager, request)
    }

    /** Вызывается в начале doWork(). Запуск по расписанию создаёт новую строку. */
    suspend fun markRunning(workId: String): SyncLogEntity {
        val open = dao.findOpen(workId)
            ?: SyncLogEntity(workId = workId, isManual = false, status = SyncStatus.RUNNING)
                .let { it.copy(id = dao.insert(it)) }
        return open.copy(status = SyncStatus.RUNNING, message = null).also { dao.update(it) }
    }

    /** Если запись уже закрыта (задачу заменил новый запуск), оставляет её «Отменено». */
    suspend fun markWaiting(entry: SyncLogEntity, message: String) {
        if (dao.findOpen(entry.workId) == null) return
        dao.update(entry.copy(status = SyncStatus.WAITING, message = message))
    }

    suspend fun markSuccess(entry: SyncLogEntity, result: RefreshResult) = dao.update(
        entry.copy(
            status = SyncStatus.SUCCESS,
            finishedAt = System.currentTimeMillis(),
            checkedCount = result.checked,
            updatedCount = result.updated,
            message = if (result.checked == 0) "Нет товаров, добавленных через поиск" else null
        )
    )

    suspend fun markFailed(entry: SyncLogEntity, message: String) = dao.update(
        entry.copy(status = SyncStatus.FAILED, finishedAt = System.currentTimeMillis(), message = message)
    )

    suspend fun clearFinished() = dao.clearFinished()
}
