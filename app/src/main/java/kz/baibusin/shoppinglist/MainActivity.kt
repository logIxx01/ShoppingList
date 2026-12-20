package kz.baibusin.shoppinglist

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.baibusin.shoppinglist.data.model.ThemeMode
import kz.baibusin.shoppinglist.ui.AppViewModelProvider
import kz.baibusin.shoppinglist.ui.MainViewModel
import kz.baibusin.shoppinglist.ui.navigation.ShoppingNavHost
import kz.baibusin.shoppinglist.ui.theme.ShoppingListTheme

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels { AppViewModelProvider.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by mainViewModel.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()

            // Ждём первого чтения DataStore (доли секунды), затем применяем сохранённую тему
            settings?.let { s ->
                val darkTheme = when (s.themeMode) {
                    ThemeMode.SYSTEM -> systemDark
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }

                // Иконки строки состояния и панели навигации подстраиваются под тему приложения,
                // а не под системную: тёмные иконки на светлой теме и светлые — на тёмной
                DisposableEffect(darkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                        navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                    )
                    onDispose {}
                }

                ShoppingListTheme(
                    darkTheme = darkTheme,
                    highContrast = s.highContrast,
                    fontSize = s.fontSize
                ) {
                    ShoppingNavHost()
                }
            }
        }
    }
}
