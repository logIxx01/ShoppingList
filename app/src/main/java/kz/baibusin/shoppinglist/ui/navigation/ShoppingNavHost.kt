package kz.baibusin.shoppinglist.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kz.baibusin.shoppinglist.ui.listdetail.ListDetailScreen
import kz.baibusin.shoppinglist.ui.lists.ListsScreen
import kz.baibusin.shoppinglist.ui.search.ProductSearchScreen
import kz.baibusin.shoppinglist.ui.settings.SettingsScreen
import kz.baibusin.shoppinglist.ui.stats.StatsScreen
import kz.baibusin.shoppinglist.ui.synclog.SyncLogScreen

/** Маршруты навигации между шестью экранами. */
object Routes {
    const val ARG_LIST_ID = "listId"

    const val LISTS = "lists"
    const val LIST_DETAIL = "list/{$ARG_LIST_ID}"
    const val SEARCH = "search/{$ARG_LIST_ID}"
    const val SETTINGS = "settings"
    const val STATS = "stats"
    const val SYNC_LOG = "sync_log"

    fun listDetail(listId: Long) = "list/$listId"
    fun search(listId: Long) = "search/$listId"
}

@Composable
fun ShoppingNavHost(navController: NavHostController = rememberNavController()) {
    val listIdArgument = listOf(navArgument(Routes.ARG_LIST_ID) { type = NavType.LongType })

    NavHost(navController = navController, startDestination = Routes.LISTS) {

        composable(Routes.LISTS) {
            ListsScreen(
                onOpenList = { listId -> navController.navigate(Routes.listDetail(listId)) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenStats = { navController.navigate(Routes.STATS) }
            )
        }

        composable(Routes.LIST_DETAIL, arguments = listIdArgument) {
            ListDetailScreen(
                onBack = { navController.navigateUp() },
                onSearchProducts = { listId -> navController.navigate(Routes.search(listId)) }
            )
        }

        composable(Routes.SEARCH, arguments = listIdArgument) {
            ProductSearchScreen(onBack = { navController.navigateUp() })
        }

        composable(Routes.STATS) {
            StatsScreen(onBack = { navController.navigateUp() })
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.navigateUp() },
                onOpenSyncLog = { navController.navigate(Routes.SYNC_LOG) }
            )
        }

        composable(Routes.SYNC_LOG) {
            SyncLogScreen(onBack = { navController.navigateUp() })
        }
    }
}
