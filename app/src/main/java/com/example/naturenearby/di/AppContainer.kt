package com.example.naturenearby.di

import android.content.Context
import androidx.room.Room
import com.example.naturenearby.data.NatureRepositoryImpl
import com.example.naturenearby.data.local.AppDatabase
import com.example.naturenearby.data.remote.INaturalistApi
import com.example.naturenearby.domain.repository.NatureRepository
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/** Ручной DI-контейнер: создаёт зависимости один раз на всё приложение. */
class AppContainer(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true   // API отдаёт намного больше полей, чем нам нужно
        coerceInputValues = true   // null вместо non-null поля с default -> берём default
    }

    // iNaturalist просит идентифицировать приложение в User-Agent
    private val userAgentInterceptor = Interceptor { chain ->
        chain.proceed(
            chain.request().newBuilder()
                .header("User-Agent", "NatureNearby/1.0 (Android student project)")
                .build()
        )
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(userAgentInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val api: INaturalistApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(INaturalistApi::class.java)

    private val database: AppDatabase = Room
        .databaseBuilder(context.applicationContext, AppDatabase::class.java, "nature_nearby.db")
        .build()

    val repository: NatureRepository = NatureRepositoryImpl(api, database)

    private companion object {
        const val BASE_URL = "https://api.inaturalist.org/v1/"
    }
}
