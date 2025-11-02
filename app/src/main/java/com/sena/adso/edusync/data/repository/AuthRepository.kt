package com.sena.adso.edusync.data.repository

import com.sena.adso.edusync.data.model.LoginRequest
import com.sena.adso.edusync.data.model.User
import com.sena.adso.edusync.data.remote.AuthService
import com.sena.adso.edusync.utils.TokenManager
import retrofit2.HttpException
import javax.inject.Inject

// Repositorio de Autenticación. Es el punto único de acceso a los datos de Login.
// Aquí se gestionan la llamada a la API y el manejo del token.
// @Inject constructor le indica a Hilt que debe proveer las dependencias (AuthService y TokenManager).
class AuthRepository @Inject constructor(
    private val authService: AuthService,
    private val tokenManager: TokenManager // Lo crearemos en el siguiente paso (utils/TokenManager)
) {
    /**
     * Intenta autenticar al usuario usando el servicio REST.
     * @return User si el login es exitoso, o lanza una excepción.
     */
    suspend fun login(request: LoginRequest): Result<User> {
        return try {
            val response = authService.login(request)
            if (response.isSuccessful && response.body() != null) {
                val user = response.body()!!
                // Lógica CRÍTICA: Guardar token y rol del usuario
                tokenManager.saveToken(user.token)
                tokenManager.saveRole(user.role)

                Result.success(user)
            } else {
                // Manejo de errores HTTP específicos (ej. 401 Unauthorized)
                // Se lanza una excepción HTTP para que la View sepa qué pasó
                Result.failure(HttpException(response))
            }
        } catch (e: Exception) {
            // Manejo de errores de red o excepciones generales
            Result.failure(e)
        }
    }
}