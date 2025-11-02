package com.sena.adso.edusync.data.remote

import com.sena.adso.edusync.data.model.LoginRequest
import com.sena.adso.edusync.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Interfaz de Retrofit para el módulo de Autenticación.
// Define el contrato para comunicarse con la API REST del backend de EduSync.
interface AuthService {

    // Función suspendida (Coroutines) para el inicio de sesión.
    // Utiliza POST para enviar el cuerpo de la petición (LoginRequest).
    @POST("api/auth/login") // <--- RECUERDE: Reemplazar con el endpoint real de su proyecto
    suspend fun login(@Body request: LoginRequest): Response<User>

    // Nota: El 'suspend' es crucial para que Retrofit funcione con Coroutines.
    // El 'Response<User>' envuelve el objeto User para manejar los códigos de estado HTTP (200, 401, 500).
}
