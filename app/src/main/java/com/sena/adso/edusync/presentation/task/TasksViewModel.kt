package com.sena.adso.edusync.presentation.tasks

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sena.adso.edusync.data.model.Task
import com.sena.adso.edusync.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

// Clase sellada para representar los estados de la lista de Tareas
sealed class TaskListState {
    object Loading : TaskListState()
    data class Success(val tasks: List<Task>) : TaskListState()
    data class Error(val message: String) : TaskListState()
}

// @HiltViewModel: Inyecta automáticamente el TaskRepository.
@HiltViewModel
class TasksViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    // LiveData que la UI observará para actualizar la lista de tareas
    private val _tasksState = MutableLiveData<TaskListState>()
    val tasksState: LiveData<TaskListState> = _tasksState

    // LiveData para manejar el estado de la subida de archivos (Entregas)
    private val _uploadStatus = MutableLiveData<String>()
    val uploadStatus: LiveData<String> = _uploadStatus

    init {
        // Cargar las tareas automáticamente al inicializar el ViewModel
        loadTasks()
    }

    /**
     * Carga la lista de tareas desde el repositorio (API).
     */
    fun loadTasks() {
        _tasksState.value = TaskListState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val result = taskRepository.getTasks()
            result.onSuccess { tasks ->
                _tasksState.postValue(TaskListState.Success(tasks))
            }.onFailure { exception ->
                _tasksState.postValue(TaskListState.Error(exception.message ?: "Error al cargar tareas."))
            }
        }
    }

    /**
     * Lógica para simular la entrega de una tarea (subida de archivo).
     * Esta es la lógica de negocio central del Módulo de Entregas.
     */
    fun deliverTask(taskId: Int, fileUri: String) {
        _uploadStatus.value = "Subiendo archivo..."
        viewModelScope.launch(Dispatchers.IO) {
            val result = taskRepository.uploadFile(taskId, fileUri)
            result.onSuccess { message ->
                _uploadStatus.postValue(message)
                // Opcional: Recargar la lista de tareas para reflejar el estado "Submitted"
                loadTasks()
            }.onFailure { exception ->
                _uploadStatus.postValue("Fallo en la entrega: ${exception.message}")
            }
        }
    }
}