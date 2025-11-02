package com.sena.adso.edusync.presentation.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sena.adso.edusync.data.model.LoginRequest
import com.sena.adso.edusync.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

// Clase sellada para representar los posibles estados del Login
sealed class LoginState {
    object Idle : LoginState() // Estado inicial
    object Loading : LoginState() // Estado de carga (spinner)
    data class Success(val role: String) : LoginState() // Éxito con el rol del usuario
    data class Error(val message: String) : LoginState() // Error con mensaje
}

// @HiltViewModel: Le dice a Hilt que esta es la clase ViewModel
// @Inject constructor: Pide a Hilt que inyecte el AuthRepository
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository // Hilt inyecta el repositorio aquí
) : ViewModel() {

    // LiveData que expone el estado actual del login a la UI (Activity/Fragment)
    private val _loginState = MutableLiveData<LoginState>(LoginState.Idle)
    val loginState: LiveData<LoginState> = _loginState

    /**
     * Función principal para iniciar la autenticación.
     */
    fun authenticateUser(username: String, password: String) {
        // Validación de campos vacíos simple
        if (username.isEmpty() || password.isEmpty()) {
            _loginState.value = LoginState.Error("Usuario y/o contraseña no pueden estar vacíos.")
            return
        }

        _loginState.value = LoginState.Loading // Mostrar spinner en la UI

        // Usamos viewModelScope y Dispatchers.IO para ejecutar la llamada a la API en un hilo secundario
        viewModelScope.launch(Dispatchers.IO) {
            val request = LoginRequest(username, password)
            val result = authRepository.login(request)

            result.onSuccess { user ->
                // Login exitoso: enviar el rol para la navegación
                _loginState.postValue(LoginState.Success(user.role))
            }.onFailure { exception ->
                // Login fallido: enviar el mensaje de error
                val errorMessage = exception.message ?: "Error desconocido en la autenticación."
                _loginState.postValue(LoginState.Error(errorMessage))
            }
        }
    }

    /**
     * Restablece el estado del login.
     */
    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}