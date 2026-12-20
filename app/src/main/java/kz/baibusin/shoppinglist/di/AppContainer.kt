package kz.baibusin.shoppinglist.di

import android.content.Context
import androidx.work.WorkManager
import kz.baibusin.shoppinglist.BuildConfig
import kz.baibusin.shoppinglist.data.local.AppDatabase
import kz.baibusin.shoppinglist.data.remote.OpenFoodFactsApi
import kz.baibusin.shoppinglist.data.repository.ShoppingRepository
import kz.baibusin.shoppinglist.data.repository.SyncRepository
import kz.baibusin.shoppinglist.data.settings.SettingsRepository
import kz.baibusin.shoppinglist.data.settings.settingsDataStore
import kz.baibusin.shoppinglist.feedback.AppNotifier
import kz.baibusin.shoppinglist.feedback.SoundPlayer
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Ручное внедрение зависимостей (manual DI).
 * Создаёт все «тяжёлые» объекты один раз и раздаёт их ViewModel и Worker.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            // Open Food Facts просит указывать User-Agent с названием приложения
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BASIC
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                }
            )
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val api: OpenFoodFactsApi by lazy {
        Retrofit.Builder()
            .baseUrl(OpenFoodFactsApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsApi::class.java)
    }

    private val database: AppDatabase by lazy { AppDatabase.getInstance(appContext) }

    val shoppingRepository: ShoppingRepository by lazy {
        ShoppingRepository(database.shoppingDao(), api, database.productCacheDao())
    }

    val syncRepository: SyncRepository by lazy { SyncRepository(database.syncDao(), workManager) }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(appContext.settingsDataStore)
    }

    val workManager: WorkManager by lazy { WorkManager.getInstance(appContext) }

    val notifier: AppNotifier by lazy { AppNotifier(appContext) }

    val soundPlayer: SoundPlayer by lazy { SoundPlayer() }

    private companion object {
        const val USER_AGENT = "ShoppingListStudentApp/1.0 (Android; educational project)"
    }
}
