package com.epross.app.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.epross.app.data.local.DatabaseProvider
import com.epross.app.data.local.UserEntity
import com.epross.app.data.repository.LogRepository
import com.epross.app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val showRegisterDialog: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DatabaseProvider.getDatabase(application)
    private val userRepository = UserRepository(db.userDao())
    private val logRepository = LogRepository(db.appLogDao())

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = userRepository.loggedInUser.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun onEmailChange(newEmail: String) {
        _uiState.value = _uiState.value.copy(email = newEmail, errorMessage = null)
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.value = _uiState.value.copy(password = newPassword, errorMessage = null)
    }

    fun setShowRegisterDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showRegisterDialog = show, errorMessage = null)
    }

    fun login(onSuccess: () -> Unit) {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password.trim()

        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Por favor, ingresa tu correo y contraseña.")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            val name = if (email.contains("@")) {
                email.substringBefore("@").replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
            } else "Agrónomo"

            userRepository.login(email = email, name = "Agrónomo $name")
            logRepository.log("AuthViewModel", "Sesión iniciada con éxito en Room para $email")
            _uiState.value = _uiState.value.copy(isLoading = false)
            onSuccess()
        }
    }

    fun registerUser(name: String, email: String, role: String, onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Completa todos los campos para registrarte.")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            userRepository.login(
                email = email.trim(),
                name = name.trim(),
                role = if (role.isNotBlank()) role.trim() else "Agrónomo Epross"
            )
            logRepository.log("AuthViewModel", "Nuevo usuario registrado exitosamente en Room: $email ($name)")
            _uiState.value = _uiState.value.copy(isLoading = false, showRegisterDialog = false)
            onSuccess()
        }
    }

    fun loginDemo(onSuccess: () -> Unit) {
        viewModelScope.launch {
            userRepository.login(email = "demo@epross.app", name = "Agrónomo Demo", role = "Epross Agrícola")
            logRepository.log("AuthViewModel", "Sesión iniciada como Demostración en Room")
            onSuccess()
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            userRepository.logout()
            logRepository.log("AuthViewModel", "Sesión cerrada correctamente en Room")
            onLoggedOut()
        }
    }
}
