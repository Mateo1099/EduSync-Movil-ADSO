package com.sena.adso.edusync.presentation.tasks

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sena.adso.edusync.R
import com.sena.adso.edusync.data.model.Task
import com.sena.adso.edusync.databinding.ItemTaskBinding // Usado para el binding de la fila

// Define el contrato para manejar el evento de "Subir Entrega"
class TaskAdapter(
    private val onTaskSubmit: (taskId: Int, title: String) -> Unit // Función callback para el ViewModel
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    // Lista mutable que contiene las tareas a mostrar
    private var tasks: List<Task> = emptyList()

    /**
     * Clase interna que implementa el Patrón ViewHolder.
     * Almacena las referencias a las vistas para que no tengan que ser buscadas repetidamente.
     */
    inner class TaskViewHolder(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            // Enlazar los datos del objeto Task a las vistas
            binding.tvTaskTitle.text = task.title
            binding.tvTaskDueDate.text = "Vence: ${task.dueDate}"
            binding.tvTaskDescription.text = task.description
            binding.tvTaskStatus.text = task.status.uppercase()

            // ** Lógica para el Módulo de Entregas **
            if (task.status.equals("Submitted", ignoreCase = true)) {
                binding.btnSubmitTask.visibility = View.GONE
                binding.tvTaskStatus.setBackgroundResource(R.color.material_dynamic_primary40) // Cambia color a ÉXITO
            } else {
                binding.btnSubmitTask.visibility = View.VISIBLE
                binding.tvTaskStatus.setBackgroundResource(R.color.design_default_color_error) // Cambia color a ERROR/PENDIENTE

                // Configurar el listener del botón para la entrega
                binding.btnSubmitTask.setOnClickListener {
                    onTaskSubmit(task.id, task.title) // Llamar a la función callback
                }
            }
        }
    }

    /**
     * Infla el diseño de la fila (item_task.xml) y crea el ViewHolder.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        // Inflar el layout usando ViewBinding (mejor práctica)
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    /**
     * Enlaza los datos en una posición específica del RecyclerView.
     */
    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    /**
     * Retorna la cantidad total de elementos en la lista.
     */
    override fun getItemCount(): Int = tasks.size

    /**
     * Método público para actualizar la lista de tareas y notificar al RecyclerView.
     */
    fun updateTasks(newTasks: List<Task>) {
        this.tasks = newTasks
        notifyDataSetChanged() // Notificar al RecyclerView que los datos han cambiado
    }
}