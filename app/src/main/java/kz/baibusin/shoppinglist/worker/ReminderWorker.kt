package kz.baibusin.shoppinglist.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import kz.baibusin.shoppinglist.ShoppingApp
import kz.baibusin.shoppinglist.domain.ReminderSchedule
import kz.baibusin.shoppinglist.ui.util.formatMoney
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Еженедельное напоминание о покупках (вторая задача WorkManager).
 * Раз в неделю в выбранный день в 10:00 показывает уведомление:
 * сколько позиций осталось купить и на какую сумму. Если покупать нечего — молчит.
 */
class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as ShoppingApp).container
        val settings = container.settingsRepository.settings.first()
        val isManualRun = tags.contains(TAG_MANUAL)
        if (!settings.reminderEnabled && !isManualRun) return Result.success()

        val lists = container.shoppingRepository.observeLists().first()
        val itemsLeft = lists.sumOf { it.itemCount - it.purchasedCount }
        val remaining = lists.sumOf { it.remainingPrice }

        if (itemsLeft > 0 || isManualRun) {
            container.notifier.showReminder(
                itemsLeft = itemsLeft,
                remainingText = formatMoney(remaining, settings.currency),
                withSound = settings.soundEnabled
            )
        }
        return Result.success()
    }

    companion object {
        const val PERIODIC_WORK_NAME = "shopping_reminder_weekly"
        private const val ONE_TIME_WORK_NAME = "shopping_reminder_now"
        private const val TAG_MANUAL = "reminder_manual"

        /**
         * Планирует напоминание раз в 7 дней. Первая отправка — в ближайший выбранный день в 10:00.
         * CANCEL_AND_REENQUEUE: при смене дня старое расписание заменяется новым.
         */
        fun schedule(workManager: WorkManager, dayOfWeek: Int) {
            val delay = ReminderSchedule.delayUntilNext(LocalDateTime.now(), dayOfWeek)
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(delay.toMinutes(), TimeUnit.MINUTES)
                .build()
            workManager.enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                request
            )
        }

        fun cancel(workManager: WorkManager) {
            workManager.cancelUniqueWork(PERIODIC_WORK_NAME)
        }

        /** Показать напоминание прямо сейчас — для проверки и демонстрации. */
        fun runNow(workManager: WorkManager) {
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .addTag(TAG_MANUAL)
                .build()
            workManager.enqueueUniqueWork(ONE_TIME_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
