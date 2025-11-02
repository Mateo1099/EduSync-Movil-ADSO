package com.sena.adso.edusync.data.remote

import com.sena.adso.edusync.data.model.Task
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

// Interfaz de Retrofit para el Módulo de Tareas.
interface TaskService {

    // Función suspendida para obtener la lista de tareas asignadas.
    // Requiere el token JWT en el header (Autorización) para acceder a los datos.
    @GET("api/tasks/list") // <--- RECUERDE: Reemplazar con el endpoint real de su proyecto
    suspend fun getTasks(
        // Se añade el header de autorización para enviar el token que guardamos
        @Header("Authorization") token: String
    ): Response<List<Task>>

    // Nota: La subida de archivos (entrega) se implementará después para simplificar el paso.
}
