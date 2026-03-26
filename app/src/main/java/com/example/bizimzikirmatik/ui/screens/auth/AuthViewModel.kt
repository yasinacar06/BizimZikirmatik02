package com.example.bizimzikirmatik.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bizimzikirmatik.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun onGoogleSignInSuccess(idToken: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            authRepository.loginWithGoogle(idToken).collect { result ->
                result.onSuccess {
                    _authState.value = AuthState.Success
                }.onFailure {
                    _authState.value = AuthState.Error(it.message ?: "Google girişi başarısız.")
                }
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("E-posta ve şifre boş bırakılamaz.")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            authRepository.loginWithEmail(email, password).collect { result ->
                result.onSuccess {
                    _authState.value = AuthState.Success
                }.onFailure {
                    _authState.value = AuthState.Error(it.message ?: "Giriş başarısız.")
                }
            }
        }
    }

    fun register(email: String, password: String, name: String) {
        if (email.isBlank() || password.isBlank() || name.isBlank()) {
            _authState.value = AuthState.Error("Tüm alanları doldurun.")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            authRepository.registerWithEmail(email, password, name).collect { result ->
                result.onSuccess {
                    _authState.value = AuthState.Success
                }.onFailure {
                    _authState.value = AuthState.Error(it.message ?: "Kayıt başarısız.")
                }
            }
        }
    }

    fun clearError() {
        _authState.value = AuthState.Idle
    }
    
    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}
