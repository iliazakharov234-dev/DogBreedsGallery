package com.example.dogbreeds

import android.content.Context
import androidx.room.Room
import com.example.dogbreeds.data.local.AppDatabase
import com.example.dogbreeds.data.remote.DogApiService
import com.example.dogbreeds.data.repository.DogRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

/**
 * Manual dependency container (no DI frameworks, as required by the lab).
 *
 * One process-wide instance owns the Room database, Retrofit stack and the
 * repository. [MainActivity] receives the repository from here and creates the
 * ViewModel with an explicit factory.
 */
class AppDependencies private constructor(context: Context) {

    private val appContext: Context = context.applicationContext

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
                .newBuilder()
                .header("x-api-key", API_KEY)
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
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val api: DogApiService = retrofit.create(DogApiService::class.java)

    private val database: AppDatabase = Room.databaseBuilder(
        appContext,
        AppDatabase::class.java,
        AppDatabase.DATABASE_NAME
    ).build()

    val repository: DogRepository = DogRepository(
        api = api,
        dao = database.breedDao()
    )

    companion object {
        private const val BASE_URL = "https://api.thedogapi.com/v1/"
        private const val API_KEY = "live_dXXt8QpSZUaNeDekXmWSFcehzZhMfrC37ByDt6NtUELKLu1TgrP7bYtcS7SXdj1d"

        @Volatile
        private var instance: AppDependencies? = null

        fun getInstance(context: Context): AppDependencies =
            instance ?: synchronized(this) {
                instance ?: AppDependencies(context).also { instance = it }
            }
    }
}
