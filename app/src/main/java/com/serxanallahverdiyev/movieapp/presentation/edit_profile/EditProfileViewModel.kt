package com.serxanallahverdiyev.movieapp.presentation.edit_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.serxanallahverdiyev.movieapp.domain.repository.AuthRepository
import com.serxanallahverdiyev.movieapp.domain.repository.SocialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val socialRepository: SocialRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EditProfileState())
    val state = _state.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    sealed class UiEvent {
        object SaveSuccess : UiEvent()
    }

    init {
        authRepository.currentUser
            .flatMapLatest { user ->
                if (user != null) {
                    authRepository.observeProfile(user.uid)
                } else {
                    flowOf(null)
                }
            }
            .onEach { profile ->
                if (profile != null) {
                    _state.update { it.copy(
                        user = profile,
                        displayName = if (_state.value.displayName.isEmpty()) profile.displayName else _state.value.displayName,
                        selectedAvatarId = if (_state.value.selectedAvatarId == "avatar_01" && profile.avatarId != "avatar_01") profile.avatarId else _state.value.selectedAvatarId
                    ) }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onDisplayNameChange(newName: String) {
        _state.update { it.copy(displayName = newName) }
    }

    fun onAvatarSelect(avatarId: String) {
        _state.update { it.copy(selectedAvatarId = avatarId) }
    }

    fun saveProfile() {
        val currentUser = _state.value.user ?: return
        if (_state.value.displayName.isBlank()) {
            _state.update { it.copy(error = "Display name cannot be empty") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val updatedUser = currentUser.copy(
                displayName = _state.value.displayName.trim(),
                avatarId = _state.value.selectedAvatarId
            )
            
            val profileDeferred = async { authRepository.saveProfile(updatedUser) }
            val commentsDeferred = async { 
                socialRepository.updateUserInfoInComments(
                    userId = updatedUser.uid,
                    newName = updatedUser.displayName,
                    newAvatarId = updatedUser.avatarId
                )
            }

            val profileResult = profileDeferred.await()
            val commentsResult = commentsDeferred.await()

            if (profileResult.isSuccess) {
                if (commentsResult.isFailure) {
                    val commentError = commentsResult.exceptionOrNull()?.message ?: ""
                    _state.update { it.copy(error = "Profile saved, but comments update failed: $commentError", isLoading = false) }
                } else {
                    _eventFlow.emit(UiEvent.SaveSuccess)
                    _state.update { it.copy(isLoading = false) }
                }
            } else {
                val error = profileResult.exceptionOrNull()?.message ?: "An error occurred while saving profile"
                _state.update { it.copy(isLoading = false, error = error) }
            }
        }
    }
}
