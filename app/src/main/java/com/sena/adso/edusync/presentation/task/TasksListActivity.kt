package com.sena.adso.edusync.presentation.tasks

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.sena.adso.edusync.databinding.ActivityTasksListBinding
import dagger.hilt.android.AndroidEntryPoint

// Actividad principal para listar las tareas y gestionar la entrega.
@AndroidEntryPoint
class TasksListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTasksListBinding
    private val tasksViewModel: TasksViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inicialización de ViewBinding
        binding = ActivityTasksListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeViewModel()
    }

    /**
     * Configura el RecyclerView con el adaptador y el layout manager.
     */
    private fun setupRecyclerView() {
        // Inicializa el adaptador con una función lambda que maneja el evento de entrega
        taskAdapter = TaskAdapter { taskId, taskTitle ->
            // Al presionar "Subir Entrega", se llama a esta función
            confirmSubmission(taskId, taskTitle)
        }

        binding.rvTasks.apply {
            layoutManager = LinearLayoutManager(this@TasksListActivity)
            adapter = taskAdapter
        }
    }

    /**
     * Observa los LiveData del ViewModel para actualizar la UI (Patrón Observer).
     */
    private fun observeViewModel() {
        // Observar el estado de la lista de tareas
        tasksViewModel.tasksState.observe(this) { state ->
            when (state) {
                is TaskListState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.rvTasks.visibility = View.GONE
                    binding.tvErrorMessage.visibility = View.GONE
                }
                is TaskListState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    if (state.tasks.isEmpty()) {
                        binding.tvErrorMessage.visibility = View.VISIBLE
                        binding.tvErrorMessage.text = "No hay tareas asignadas."
                        binding.rvTasks.visibility = View.GONE
                    } else {
                        binding.rvTasks.visibility = View.VISIBLE
                        binding.tvErrorMessage.visibility = View.GONE
                        taskAdapter.updateTasks(state.tasks)
                    }
                }
                is TaskListState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.rvTasks.visibility = View.GONE
                    binding.tvErrorMessage.visibility = View.VISIBLE
                    binding.tvErrorMessage.text = "Error de API: ${state.message}"
                }
            }
        }

        // Observar el estado de la subida de archivos
        tasksViewModel.uploadStatus.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                Log.d("TasksListActivity", "Upload Status: $message")
            }
        }
    }

    /**
     * Muestra un diálogo de confirmación para simular la subida de un archivo.
     */
    private fun confirmSubmission(taskId: Int, taskTitle: String) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Entrega")
            .setMessage("¿Estás seguro de que deseas simular la entrega de '$taskTitle'? (Se simulará la subida de un archivo).")
            .setPositiveButton("Sí, Entregar") { dialog, _ ->
                // Llama a la lógica de negocio en el ViewModel para simular la subida.
                // Aquí, 'fileUri' es un placeholder. En un proyecto real, se usaría un selector de archivos.
                tasksViewModel.deliverTask(taskId, "file://path/to/submission_$taskId.pdf")
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}