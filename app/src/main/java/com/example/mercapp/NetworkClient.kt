package com.example.mercapp

import android.content.Context
import okhttp3.Cache
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

object NetworkClient {
    @Volatile
    private var clientWithCache: OkHttpClient? = null

    fun init(context: Context) {
        if (clientWithCache == null) {
            synchronized(this) {
                if (clientWithCache == null) {
                    val cacheDir = File(context.applicationContext.cacheDir, "http_cache")
                    clientWithCache = OkHttpClient.Builder()
                        .cache(Cache(cacheDir, 20L * 1024L * 1024L)) // 20 MB en disco
                        .connectTimeout(10, TimeUnit.SECONDS)
                        .readTimeout(10, TimeUnit.SECONDS)
                        .writeTimeout(10, TimeUnit.SECONDS)
                        .connectionPool(ConnectionPool(10, 5, TimeUnit.MINUTES))
                        .retryOnConnectionFailure(true)
                        .build()
                }
            }
        }
    }

    val instance: OkHttpClient
        get() = clientWithCache ?: fallbackClient

    private val fallbackClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .connectionPool(ConnectionPool(8, 5, TimeUnit.MINUTES))
            .retryOnConnectionFailure(true)
            .build()
    }
}