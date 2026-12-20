package kz.baibusin.shoppinglist

import android.app.Application
import kz.baibusin.shoppinglist.di.AppContainer
import kz.baibusin.shoppinglist.worker.ProductRefreshWorker

class ShoppingApp : Application() {

    /** Контейнер зависимостей, доступный из любой части приложения. */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.notifier.createChannels()
        // Регистрируем периодическую фоновую задачу (KEEP — не дублируется при каждом запуске)
        ProductRefreshWorker.schedulePeriodic(container.workManager)
    }
}
