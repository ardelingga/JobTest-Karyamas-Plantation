package com.gis.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gis.core.network.ApiResponse
import com.gis.features.auth.domain.usecase.LoginUseCase
import com.gis.features.auth.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthNavEvent {
    data object NavigateToMap : AuthNavEvent()
    data object NavigateToRegister : AuthNavEvent()
    data object NavigateToLogin : AuthNavEvent()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _navEvent = MutableSharedFlow<AuthNavEvent>()
    val navEvent: SharedFlow<AuthNavEvent> = _navEvent.asSharedFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Email and password cannot be empty")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = loginUseCase(email, password)) {
                is ApiResponse.Success -> {
                    _uiState.value = AuthUiState.Success(result.data)
                    _navEvent.emit(AuthNavEvent.NavigateToMap)
                }
                is ApiResponse.Error -> {
                    val msg = if (result.code == 401) "Invalid credentials" else result.message
                    _uiState.value = AuthUiState.Error(msg)
                }
                is ApiResponse.Loading -> Unit
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("All fields are required")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = registerUseCase(name, email, password)) {
                is ApiResponse.Success -> {
                    _uiState.value = AuthUiState.Success(result.data)
                    _navEvent.emit(AuthNavEvent.NavigateToMap)
                }
                is ApiResponse.Error -> {
                    _uiState.value = AuthUiState.Error(result.message)
                }
                is ApiResponse.Loading -> Unit
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
