package com.sena.adso.edusync.data.repository

import com.sena.adso.edusync.data.model.Task
import com.sena.adso.edusync.data.remote.TaskService
import com.sena.adso.edusync.utils.TokenManager
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

// Repositorio para la gestión de Tareas y Entregas.
// @Singleton y @Inject le dicen a Hilt que maneje esta instancia.
@Singleton
class TaskRepository @Inject constructor(
    private val taskService: TaskService,
    private val tokenManager: TokenManager
) {
    /**
     * Obtiene la lista de tareas del usuario actual desde la API.
     */
    suspend fun getTasks(): Result<List<Task>> {
        return try {
            val token = tokenManager.getToken() ?: throw IllegalStateException("Token no encontrado.")
            // Llama al servicio, pasando el token JWT para la autorización
            val response = taskService.getTasks("Bearer $token")

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(HttpException(response))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Función para simular la subida de un archivo de entrega (Parte Crítica del módulo).
     * Nota: Retrofit requiere un tratamiento especial para archivos (MultipartBody), aquí solo se simula la lógica de negocio.
     */
    suspend fun uploadFile(taskId: Int, fileUri: String): Result<String> {
        // En un proyecto real, aquí se usaría OkHttpClient o Firebase Storage.
        // Simulamos un retraso de red y éxito/fallo.
        kotlinx.coroutines.delay(2000)

        return if (fileUri.isNotEmpty()) {
            Result.success("Archivo para Tarea $taskId subido con éxito.")
        } else {
            Result.failure(Exception("Fallo en la subida del archivo."))
        }
    }
}