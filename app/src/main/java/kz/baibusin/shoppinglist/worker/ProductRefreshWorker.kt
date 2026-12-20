package kz.baibusin.shoppinglist.worker

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kz.baibusin.shoppinglist.ShoppingApp
import java.util.concurrent.TimeUnit

/**
 * Фоновая задача WorkManager: обновляет сведения о сохранённых товарах
 * (бренд, фото, Nutri-Score) из Open Food Facts по их штрихкодам.
 *
 * Запускается периодически (раз в 12 часов) и вручную из экрана настроек.
 * Работает только при наличии сети; при ошибке сети делает повторные попытки.
 */
class ProductRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as ShoppingApp).container
        // Каждый этап записывается в таблицу sync_log: RUNNING → SUCCESS / WAITING (повтор) / FAILED
        val sync = container.syncRepository
        val entry = sync.markRunning(id.toString())
        return try {
            val result = container.shoppingRepository.refreshSavedProducts()
            val updated = result.updated
            sync.markSuccess(entry, result)
            container.settingsRepository.setLastSyncAt(System.currentTimeMillis())
            Log.i(TAG, "Обновлено товаров: $updated")

            // Уведомление — только если пользователь включил его в настройках и что-то обновилось
            val settings = container.settingsRepository.settings.first()
            if (settings.notificationsEnabled && updated > 0) {
                container.notifier.showProductsUpdated(updated, withSound = settings.soundEnabled)
            }
            Result.success(workDataOf(KEY_UPDATED_COUNT to updated))
        } catch (e: CancellationException) {
            // Система остановила задачу (например, пропала сеть) — WorkManager запустит её снова
            withContext(NonCancellable) { sync.markWaiting(entry, "Прервано, будет выполнено повторно") }
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Ошибка фонового обновления (попытка $runAttemptCount)", e)
            if (runAttemptCount < MAX_ATTEMPTS) {
                sync.markWaiting(entry, "Нет связи с сервером, будет повторная попытка")
                Result.retry()
            } else {
                sync.markFailed(entry, "Сервер не отвечает")
                Result.failure()
            }
        }
    }

    companion object {
        private const val TAG = "ProductRefreshWorker"
        private const val MAX_ATTEMPTS = 3

        const val PERIODIC_WORK_NAME = "product_refresh_periodic"
        const val ONE_TIME_WORK_NAME = "product_refresh_now"
        const val KEY_UPDATED_COUNT = "updated_count"

        private val networkConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        /** Периодическое обновление раз в 12 часов. */
        fun schedulePeriodic(workManager: WorkManager) {
            val request = PeriodicWorkRequestBuilder<ProductRefreshWorker>(12, TimeUnit.HOURS)
                .setConstraints(networkConstraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()
            workManager.enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        /** Разовая задача для кнопки «Обновить сейчас» (запускает SyncRepository.syncNow). */
        fun manualRequest(): OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<ProductRefreshWorker>()
                .setConstraints(networkConstraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
                .build()

        fun enqueueManual(workManager: WorkManager, request: OneTimeWorkRequest) {
            workManager.enqueueUniqueWork(ONE_TIME_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
