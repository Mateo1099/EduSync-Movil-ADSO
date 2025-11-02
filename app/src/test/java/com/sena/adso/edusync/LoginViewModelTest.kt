package com.sena.adso.edusync

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.sena.adso.edusync.data.model.User
import com.sena.adso.edusync.data.repository.AuthRepository
import com.sena.adso.edusync.presentation.login.LoginState
import com.sena.adso.edusync.presentation.login.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner
import java.io.IOException

// Regla para ejecutar tareas asíncronas de LiveData instantáneamente
@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class) // Corre las pruebas con Mockito
class LoginViewModelTest {

    // Regla para testear LiveData (obligatorio)
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // Dispatcher de prueba para Coroutines
    private val testDispatcher = StandardTestDispatcher()

    // Mock del Repositorio (simularemos el comportamiento de la API)
    @Mock
    private lateinit var mockAuthRepository: AuthRepository

    // El ViewModel que vamos a probar
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        // Configurar el dispatcher principal para Coroutines
        Dispatchers.setMain(testDispatcher)
        viewModel = LoginViewModel(mockAuthRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain() // Restablecer el dispatcher después de la prueba
    }

    // --- PRUEBA 1: Autenticación Exitosa (Requisito: Prueba de Lógica) ---
    @Test
    fun testSuccessfulLoginUpdatesState() = runTest {
        // 1. Configurar el Mock: Definir qué debe devolver el repositorio
        val mockUser = User(id = 1, username = "test", role = "Administrador", token = "jwt_token_123")
        `when`(mockAuthRepository.login(any())).thenReturn(Result.success(mockUser))

        // 2. Ejecutar la acción
        viewModel.authenticateUser("admin", "pass")
        advanceUntilIdle() // Ejecutar todas las Coroutines pendientes

        // 3. Verificar el resultado del LiveData
        assert(viewModel.loginState.value is LoginState.Success)
        val successState = viewModel.loginState.value as LoginState.Success
        assert(successState.role == "Administrador") // Verifica la redirección por rol

        // 4. Verificar que el repositorio fue llamado una sola vez
        verify(mockAuthRepository, times(1)).login(any())
    }

    // --- PRUEBA 2: Error de Credenciales Inválidas (Requisito: Prueba de Lógica) ---
    @Test
    fun testInvalidCredentialsShowsError() = runTest {
        // 1. Configurar el Mock: Simular un fallo
        val errorMessage = "Credenciales incorrectas"
        `when`(mockAuthRepository.login(any())).thenReturn(Result.failure(Exception(errorMessage)))

        // 2. Ejecutar la acción
        viewModel.authenticateUser("wrong", "pass")
        advanceUntilIdle()

        // 3. Verificar el resultado del LiveData
        assert(viewModel.loginState.value is LoginState.Error)
        val errorState = viewModel.loginState.value as LoginState.Error
        assert(errorState.message.contains(errorMessage)) // Verifica el mensaje de error
    }

    // --- PRUEBA 3: Error de Conexión (Requisito: Manejo de Excepciones) ---
    @Test
    fun testNetworkErrorShowsGenericError() = runTest {
        // 1. Configurar el Mock: Simular un error de red
        `when`(mockAuthRepository.login(any())).thenReturn(Result.failure(IOException("Fallo de red")))

        // 2. Ejecutar
        viewModel.authenticateUser("user", "pass")
        advanceUntilIdle()

        // 3. Verificar
        assert(viewModel.loginState.value is LoginState.Error)
        val errorState = viewModel.loginState.value as LoginState.Error
        assert(errorState.message!!.contains("Fallo de red"))
    }
}
