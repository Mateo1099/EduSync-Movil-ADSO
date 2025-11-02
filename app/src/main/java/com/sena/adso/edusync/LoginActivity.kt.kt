package com.sena.adso.edusync

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.sena.adso.edusync.databinding.ActivityMainBinding
import com.sena.adso.edusync.presentation.login.LoginState
import com.sena.adso.edusync.presentation.login.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint

// @AndroidEntryPoint le dice a Hilt que inyecte dependencias aquí (ej. el LoginViewModel)
@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    // Inicialización perezosa del Binding para acceder a las vistas (et_username, btn_login, etc.)
    // NOTA: Si esta línea sale roja, es un error de Gradle, debemos sincronizar.
    private lateinit var binding: ActivityMainBinding

    // Inyecta el LoginViewModel usando el delegado de Hilt
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inflar el layout usando ViewBinding (mejor práctica que findViewById)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ** 1. Configuración del Listener de Botón **
        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()

            // Llamar al ViewModel para iniciar la autenticación
            loginViewModel.authenticateUser(username, password)
        }

        // ** 2. Observación del Estado del Login (Patrón Observer) **
        // Observamos los cambios en el LiveData (loginState) del ViewModel
        loginViewModel.loginState.observe(this) { state ->
            when (state) {
                is LoginState.Idle -> {
                    // Estado inicial: Ocultar carga y mensaje
                    showLoading(false)
                    binding.tvMessage.text = ""
                }
                is LoginState.Loading -> {
                    // Estado de carga: Mostrar spinner y bloquear botón
                    showLoading(true)
                    binding.tvMessage.text = "Iniciando sesión..."
                }
                is LoginState.Success -> {
                    showLoading(false)
                    // ** Lógica CRÍTICA: Navegación basada en Rol (Paso 5.2) **
                    handleSuccessfulLogin(state.role)
                    // Restablecer el estado para permitir otro intento o evitar doble navegación
                    loginViewModel.resetState()
                }
                is LoginState.Error -> {
                    // Estado de Error: Ocultar carga y mostrar mensaje de error
                    showLoading(false)
                    binding.tvMessage.text = "ERROR: ${state.message}"
                    loginViewModel.resetState()
                }
            }
        }
    }

    /**
     * Alterna la visibilidad del spinner de carga y el botón.
     */
    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !isLoading
    }

    /**
     * Determina la siguiente pantalla a mostrar basada en el rol.
     * Aquí es donde el Mapa de Navegación (evidencia) toma acción.
     */
    private fun handleSuccessfulLogin(role: String) {
        // En el proyecto final, estas Activities deben ser Fragments o Activities reales
        when (role.lowercase()) {
            "administrador" -> {
                Toast.makeText(this, "Bienvenido Administrador", Toast.LENGTH_SHORT).show()
                // TODO: Reemplazar con la navegación real a AdminActivity
            }
            "docente" -> {
                Toast.makeText(this, "Bienvenido Docente", Toast.LENGTH_SHORT).show()
                // TODO: Reemplazar con la navegación real a TeacherActivity
            }
            "alumno" -> {
                Toast.makeText(this, "Bienvenido Alumno", Toast.LENGTH_SHORT).show()
                // TODO: Reemplazar con la navegación real a TasksActivity
            }
            else -> {
                Toast.makeText(this, "Login exitoso, pero rol desconocido: $role", Toast.LENGTH_LONG).show()
            }
        }
    }
}