package com.bombombakery.app.core.network

import com.bombombakery.app.BuildConfig
import com.bombombakery.app.core.security.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(private val tokenManager: TokenManager) {

    @Volatile
    private var cachedBaseUrl: String? = null

    @Volatile
    private var retrofit: Retrofit? = null

    private val okHttpClient: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactHeader("Authorization")
            }
            builder.addInterceptor(logging)
        }

        builder.build()
    }

    fun <T> service(serviceClass: Class<T>): T {
        val currentUrl = tokenManager.getBaseUrl()
        val instance = synchronized(this) {
            if (retrofit == null || cachedBaseUrl != currentUrl) {
                cachedBaseUrl = currentUrl
                retrofit = Retrofit.Builder()
                    .baseUrl(currentUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }
            retrofit!!
        }
        return instance.create(serviceClass)
    }
}
