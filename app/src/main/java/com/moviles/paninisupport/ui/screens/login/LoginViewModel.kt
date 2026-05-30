package com.moviles.paninisupport.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.moviles.paninisupport.data.repository.ApiResult
import com.moviles.paninisupport.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val email: String = "soporte@panini.com",
    val password: String = "demo123",
    val isLoading: Boolean = false,
    val message: String? = null,
    val isLoggedIn: Boolean = false
)

class LoginViewModel(
    private val repository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, message = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, message = null) }
    }

    fun login() {
        _uiState.update { it.copy(isLoading = true, message = null) }
        when (val result = repository.login(_uiState.value.email, _uiState.value.password)) {
            is ApiResult.Success -> _uiState.update {
                it.copy(isLoading = false, message = result.data, isLoggedIn = true)
            }
            is ApiResult.Error -> _uiState.update {
                it.copy(isLoading = false, message = result.message)
            }
        }
    }
}

class LoginViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return LoginViewModel(repository) as T
    }
}
