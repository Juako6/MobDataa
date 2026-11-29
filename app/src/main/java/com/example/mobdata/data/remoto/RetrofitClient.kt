package com.example.mobdata.data.remoto

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Cliente HTTP Retrofit (singleton)
object RetrofitClient {

    // URL base del backend
    private const val BASE_URL = "https://api.npoint.io/"

    // Logger de red para depuración en Logcat
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Cliente OkHttp con timeouts explícitos y el interceptor de logging.

    private val cliente = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // Cliente Retrofit
    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(cliente)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Instancia de los servicios API
    val usuariosApiService: UsuariosApiService by lazy {
        retrofit.create(UsuariosApiService::class.java)
    }

    val registrosApiService: RegistrosApiService by lazy {
        retrofit.create(RegistrosApiService::class.java)
    }
}