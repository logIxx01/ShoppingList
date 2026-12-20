package kz.baibusin.shoppinglist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Журнал фоновых синхронизаций. */
@Dao
interface SyncDao {

    @Query("SELECT * FROM sync_log ORDER BY startedAt DESC, id DESC LIMIT 100")
    fun observeLog(): Flow<List<SyncLogEntity>>

    @Insert
    suspend fun insert(entry: SyncLogEntity): Long

    @Update
    suspend fun update(entry: SyncLogEntity)

    /** Незавершённая запись задачи: у повторных попыток WorkManager тот же workId. */
    @Query(
        """
        SELECT * FROM sync_log
        WHERE workId = :workId AND status IN ('WAITING', 'RUNNING')
        ORDER BY id DESC LIMIT 1
        """
    )
    suspend fun findOpen(workId: String): SyncLogEntity?

    /** Новый ручной запуск заменяет предыдущий (ExistingWorkPolicy.REPLACE). */
    @Query(
        """
        UPDATE sync_log SET status = 'CANCELLED', finishedAt = :now
        WHERE isManual = 1 AND status IN ('WAITING', 'RUNNING')
        """
    )
    suspend fun cancelOpenManual(now: Long)

    @Query("DELETE FROM sync_log WHERE status NOT IN ('WAITING', 'RUNNING')")
    suspend fun clearFinished()
}

/** Сохранённые результаты поиска. */
@Dao
interface ProductCacheDao {

    @Query("SELECT * FROM cached_products WHERE searchQuery = :searchQuery ORDER BY position")
    suspend fun find(searchQuery: String): List<CachedProductEntity>

    @Query("DELETE FROM cached_products WHERE searchQuery = :searchQuery")
    suspend fun delete(searchQuery: String)

    @Insert
    suspend fun insertAll(products: List<CachedProductEntity>)

    /** Заменяет старую выдачу по этому запросу свежей (одной транзакцией). */
    @Transaction
    suspend fun replace(searchQuery: String, products: List<CachedProductEntity>) {
        delete(searchQuery)
        insertAll(products)
    }
}
