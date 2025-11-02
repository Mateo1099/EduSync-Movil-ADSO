package com.sena.adso.edusync.data.model

// Clase que representa una tarea asignada en el sistema EduSync.
data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val dueDate: String, // Fecha de entrega
    val status: String   // Estado de la tarea (ej. "Pending", "Submitted", "Graded")
)
