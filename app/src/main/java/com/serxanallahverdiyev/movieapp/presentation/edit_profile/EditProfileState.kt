package com.serxanallahverdiyev.movieapp.presentation.edit_profile

import com.serxanallahverdiyev.movieapp.domain.model.User

data class EditProfileState(
    val user: User? = null,
    val displayName: String = "",
    val selectedAvatarId: String = "avatar_01",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)
