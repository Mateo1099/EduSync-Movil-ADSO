package com.sena.adso.edusync.data.model

// Clase que representa al usuario que retorna la API después de un login exitoso.
data class User(
    val id: Int,
    val username: String,
    val role: String,     // CRÍTICO para la validación de roles (Admin/Docente/Alumno)
    val token: String     // Token de autenticación JWT para futuras peticiones
)
