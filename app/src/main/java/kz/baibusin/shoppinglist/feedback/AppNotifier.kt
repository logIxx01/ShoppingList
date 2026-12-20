package kz.baibusin.shoppinglist.feedback

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kz.baibusin.shoppinglist.MainActivity
import kz.baibusin.shoppinglist.R

/**
 * Уведомления приложения.
 *
 * Звук уведомления в Android 8+ задаётся каналом и после создания канала
 * программно не меняется. Поэтому каналов два: со звуком и беззвучный —
 * настройка «Звуки» выбирает, в какой канал отправить уведомление.
 */
class AppNotifier(context: Context) {

    private val appContext = context.applicationContext
    private val manager = NotificationManagerCompat.from(appContext)

    /** Создаёт каналы уведомлений (вызывается при старте приложения, повторный вызов безопасен). */
    fun createChannels() {
        val withSound = NotificationChannel(
            CHANNEL_UPDATES,
            "Обновление товаров",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Сообщения о фоновом обновлении сведений о товарах" }

        val silent = NotificationChannel(
            CHANNEL_UPDATES_SILENT,
            "Обновление товаров (без звука)",
            NotificationManager.IMPORTANCE_LOW
        ).apply { description = "Те же сообщения, но без звукового сигнала" }

        val reminders = NotificationChannel(
            CHANNEL_REMINDERS,
            "Напоминания о покупках",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Еженедельное напоминание: что осталось купить" }

        val remindersSilent = NotificationChannel(
            CHANNEL_REMINDERS_SILENT,
            "Напоминания о покупках (без звука)",
            NotificationManager.IMPORTANCE_LOW
        ).apply { description = "Те же напоминания, но без звукового сигнала" }

        manager.createNotificationChannels(listOf(withSound, silent, reminders, remindersSilent))
    }

    /**
     * Можно ли сейчас показать уведомление: уведомления не запрещены в системе
     * и (на Android 13+) выдано разрешение POST_NOTIFICATIONS.
     */
    fun canNotify(): Boolean {
        val permissionGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        return permissionGranted && manager.areNotificationsEnabled()
    }

    /** Уведомление после фонового обновления (вызывается из WorkManager). */
    fun showProductsUpdated(updatedCount: Int, withSound: Boolean): Boolean = show(
        id = ID_PRODUCTS_UPDATED,
        title = "Сведения о товарах обновлены",
        text = "Обновлено товаров из Open Food Facts: $updatedCount",
        withSound = withSound
    )

    /** Еженедельное напоминание о покупках (вызывается из ReminderWorker). */
    fun showReminder(itemsLeft: Int, remainingText: String, withSound: Boolean): Boolean = show(
        id = ID_REMINDER,
        title = "Пора за покупками 🛒",
        text = if (itemsLeft > 0) {
            "Осталось купить позиций: $itemsLeft на $remainingText"
        } else {
            "Все списки закрыты — можно запланировать новые покупки"
        },
        withSound = withSound,
        channel = if (withSound) CHANNEL_REMINDERS else CHANNEL_REMINDERS_SILENT
    )

    /** Тестовое уведомление из экрана настроек — удобно для демонстрации. */
    fun showTest(withSound: Boolean): Boolean = show(
        id = ID_TEST,
        title = "Уведомления работают",
        text = if (withSound) "Уведомления со звуком включены" else "Уведомления включены, звук выключен",
        withSound = withSound
    )

    // Разрешение проверяется в canNotify() перед вызовом notify()
    @SuppressLint("MissingPermission")
    private fun show(
        id: Int,
        title: String,
        text: String,
        withSound: Boolean,
        channel: String = if (withSound) CHANNEL_UPDATES else CHANNEL_UPDATES_SILENT
    ): Boolean {
        if (!canNotify()) return false

        // Нажатие на уведомление открывает приложение
        val openApp = PendingIntent.getActivity(
            appContext,
            0,
            Intent(appContext, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setSilent(!withSound)
            .build()

        manager.notify(id, notification)
        return true
    }

    private companion object {
        const val CHANNEL_UPDATES = "product_updates"
        const val CHANNEL_UPDATES_SILENT = "product_updates_silent"
        const val ID_PRODUCTS_UPDATED = 1001
        const val ID_TEST = 1002
        const val ID_REMINDER = 1003
        const val CHANNEL_REMINDERS = "shopping_reminders"
        const val CHANNEL_REMINDERS_SILENT = "shopping_reminders_silent"
    }
}
