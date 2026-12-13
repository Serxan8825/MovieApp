package com.serxanallahverdiyev.movieapp.presentation.auth

import com.serxanallahverdiyev.movieapp.domain.model.User

data class AuthState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
