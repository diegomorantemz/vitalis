package com.vitalis.mobile.data

import android.content.Context
import androidx.room.Room
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.vitalis.mobile.BuildConfig
import com.vitalis.mobile.data.api.VitalisApi
import com.vitalis.mobile.data.local.VitalisDatabase
import com.vitalis.mobile.data.repository.AuthRepository
import com.vitalis.mobile.data.repository.SessionRepository
import com.vitalis.mobile.data.sync.SyncScheduler
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

class AppContainer(context: Context) {

    private val tokenStore = TokenStore(context)

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
            val token = tokenStore.token
            val authorized = if (token != null && request.header("Authorization") == null) {
                request.newBuilder().header("Authorization", "Bearer $token").build()
            } else {
                request
            }
            chain.proceed(authorized)
        }
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    private val api: VitalisApi = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(httpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(VitalisApi::class.java)

    private val database: VitalisDatabase = Room.databaseBuilder(
        context,
        VitalisDatabase::class.java,
        "vitalis.db",
    ).build()

    val authRepository = AuthRepository(api, tokenStore)
    val sessionRepository = SessionRepository(api, tokenStore, database)
    val syncScheduler = SyncScheduler(context)

    suspend fun logout() {
        authRepository.logout()
        sessionRepository.clearLocalData()
    }
}
