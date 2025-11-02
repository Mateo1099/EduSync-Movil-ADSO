package com.sena.adso.edusync.data.remote

import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

// Módulo Hilt: Enseña a Hilt cómo construir las dependencias relacionadas con la red (Retrofit).
@Module
@InstallIn(SingletonComponent::class) // Asegura que las instancias vivan mientras la app esté viva (Singleton)
object NetworkModule {

    // 1. Provee el cliente HTTP (OkHttpClient)
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            // Esto es crucial para el debugging: muestra el JSON de entrada/salida en la consola
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    // 2. Provee la instancia de Retrofit
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://tu.api.backend.edusync.com/v1/") // <--- CAMBIAR POR LA URL REAL DEL BACKEND
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
            .build()
    }

    // 3. Provee el AuthService (Interfaz REST)
    // Retrofit sabe cómo crear una implementación de la interfaz AuthService
    @Provides
    @Singleton
    fun provideAuthService(retrofit: Retrofit): AuthService {
        return retrofit.create(AuthService::class.java)
    }
}