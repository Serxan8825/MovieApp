package com.serxanallahverdiyev.movieapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.serxanallahverdiyev.movieapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state = _state.asStateFlow()

    init {
        authRepository.currentUser
            .onEach { user ->
                _state.update { it.copy(user = user) }
            }
            .launchIn(viewModelScope)
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            authRepository.signInWithGoogle(idToken)
                .onSuccess { user ->
                    _state.update { it.copy(user = user, isLoading = false) }
                }
                .onFailure { error ->
                    val errorMessage = when {
                        error.message?.contains("10") == true -> "SHA-1 xətası! Firebase Console-da SHA-1 kodunu yoxlayın."
                        error.message?.contains("7") == true -> "Network xətası! İnterneti yoxlayın."
                        else -> error.localizedMessage ?: error.message ?: "Naməlum xəta"
                    }
                    _state.update { it.copy(error = errorMessage, isLoading = false) }
                }
        }
    }

    fun setError(message: String) {
        _state.update { it.copy(error = message, isLoading = false) }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _state.update { it.copy(user = null) }
        }
    }
}
