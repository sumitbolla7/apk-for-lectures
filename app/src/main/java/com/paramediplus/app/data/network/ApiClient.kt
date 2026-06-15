package com.paramediplus.app.data.network

import com.paramediplus.app.BuildConfig
import com.paramediplus.app.data.local.SessionStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private lateinit var sessionStore: SessionStore
    lateinit var api: ApiService
        private set

    fun init(store: SessionStore) {
        sessionStore = store
        val authInterceptor = Interceptor { chain ->
            val token = runBlocking { sessionStore.getAccessToken() }
            val deviceId = sessionStore.deviceId()
            val request = chain.request().newBuilder()
                .apply {
                    if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
                    header("X-Device-Id", deviceId)
                }
                .build()
            chain.proceed(request)
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()
        api = Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL.trimEnd('/') + "/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
