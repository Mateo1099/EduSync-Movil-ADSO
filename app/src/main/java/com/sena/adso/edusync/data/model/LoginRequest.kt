package com.sena.adso.edusync.data.model

// Clase que representa la estructura de la petición de Login que se envía al API.
data class LoginRequest(
    val username: String, // Nombre de usuario o email
    val password: String  // Contraseña
)
