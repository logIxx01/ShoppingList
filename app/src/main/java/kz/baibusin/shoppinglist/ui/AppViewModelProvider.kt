package kz.baibusin.shoppinglist.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kz.baibusin.shoppinglist.ShoppingApp
import kz.baibusin.shoppinglist.ui.listdetail.ListDetailViewModel
import kz.baibusin.shoppinglist.ui.lists.ListsViewModel
import kz.baibusin.shoppinglist.ui.search.ProductSearchViewModel
import kz.baibusin.shoppinglist.ui.settings.SettingsViewModel
import kz.baibusin.shoppinglist.ui.stats.StatsViewModel
import kz.baibusin.shoppinglist.ui.synclog.SyncLogViewModel

/**
 * Фабрика всех ViewModel приложения.
 * Передаёт в них репозитории из AppContainer и SavedStateHandle с аргументами навигации.
 */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            MainViewModel(shoppingApp().container.settingsRepository)
        }
        initializer {
            val c = shoppingApp().container
            ListsViewModel(c.shoppingRepository, c.settingsRepository)
        }
        initializer {
            val c = shoppingApp().container
            ListDetailViewModel(
                createSavedStateHandle(),
                c.shoppingRepository,
                c.settingsRepository,
                c.soundPlayer
            )
        }
        initializer {
            val c = shoppingApp().container
            ProductSearchViewModel(createSavedStateHandle(), c.shoppingRepository, c.settingsRepository)
        }
        initializer {
            val c = shoppingApp().container
            StatsViewModel(c.shoppingRepository, c.settingsRepository)
        }
        initializer {
            val c = shoppingApp().container
            SettingsViewModel(c.settingsRepository, c.syncRepository, c.workManager, c.notifier, c.soundPlayer)
        }
        initializer {
            SyncLogViewModel(shoppingApp().container.syncRepository)
        }
    }
}

private fun CreationExtras.shoppingApp(): ShoppingApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ShoppingApp
