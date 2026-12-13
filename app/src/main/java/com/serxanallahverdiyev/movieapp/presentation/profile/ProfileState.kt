package com.serxanallahverdiyev.movieapp.presentation.profile

import com.serxanallahverdiyev.movieapp.domain.model.User

data class ProfileState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
