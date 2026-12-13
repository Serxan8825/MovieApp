package com.serxanallahverdiyev.movieapp.presentation.tv_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.serxanallahverdiyev.movieapp.core.common.Resource
import com.serxanallahverdiyev.movieapp.domain.model.Favorite
import com.serxanallahverdiyev.movieapp.domain.repository.AuthRepository
import com.serxanallahverdiyev.movieapp.domain.repository.SocialRepository
import com.serxanallahverdiyev.movieapp.domain.usecase.GetTvShowDetailsUseCase
import com.serxanallahverdiyev.movieapp.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TvShowDetailViewModel @Inject constructor(
    private val getTvShowDetailsUseCase: GetTvShowDetailsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val socialRepository: SocialRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TvShowDetailState())
    val state = _state.asStateFlow()

    private var currentTvShowId: Int? = null

    fun onEvent(event: TvShowDetailEvent) {
        when (event) {
            is TvShowDetailEvent.LoadTvShowDetail -> {
                currentTvShowId = event.id
                getTvShowDetail(event.id)
                observeSocialData(event.id)
            }
            TvShowDetailEvent.ToggleFavorite -> toggleFavorite()
            TvShowDetailEvent.ToggleLike -> toggleLike()
            is TvShowDetailEvent.OnTabSelected -> _state.update { it.copy(selectedTab = event.index) }
            is TvShowDetailEvent.OnCommentTextChanged -> _state.update { it.copy(commentText = event.text) }
            TvShowDetailEvent.PostComment -> postComment()
            is TvShowDetailEvent.DeleteComment -> deleteComment(event.commentId)
        }
    }

    private fun observeSocialData(id: Int) {
        val mediaId = "tv_$id"

        socialRepository.getLikeCount(mediaId)
            .onEach { count -> _state.update { it.copy(likeCount = count) } }
            .launchIn(viewModelScope)

        socialRepository.getComments(mediaId)
            .onEach { comments -> _state.update { it.copy(comments = comments) } }
            .launchIn(viewModelScope)

        authRepository.currentUser.onEach { user ->
            if (user != null) {
                socialRepository.isLiked(user.uid, mediaId)
                    .onEach { isLiked -> _state.update { it.copy(isLiked = isLiked) } }
                    .launchIn(viewModelScope)
            } else {
                _state.update { it.copy(isLiked = false) }
            }
        }.launchIn(viewModelScope)
    }

    private fun toggleLike() {
        val tvShowId = currentTvShowId ?: return
        viewModelScope.launch {
            val user = authRepository.currentUser.first()
            if (user != null) {
                socialRepository.toggleLike(user.uid, "tv_$tvShowId", "tv", tvShowId)
            }
        }
    }

    private fun postComment() {
        val tvShowId = currentTvShowId ?: return
        val text = _state.value.commentText
        if (text.isBlank()) return

        viewModelScope.launch {
            authRepository.currentUser.firstOrNull()?.let { user ->
                _state.update { it.copy(isPostingComment = true) }
                authRepository.getProfile(user.uid).onSuccess { profile ->
                    socialRepository.addComment(
                        mediaId = "tv_$tvShowId",
                        userId = user.uid,
                        userName = profile?.displayName ?: user.displayName,
                        avatarId = profile?.avatarId ?: "avatar_01",
                        text = text
                    )
                    _state.update { it.copy(commentText = "", isPostingComment = false) }
                }
            }
        }
    }

    private fun deleteComment(commentId: String) {
        val tvShowId = currentTvShowId ?: return
        viewModelScope.launch {
            authRepository.currentUser.firstOrNull()?.let { user ->
                socialRepository.deleteComment("tv_$tvShowId", commentId, user.uid)
            }
        }
    }

    private fun getTvShowDetail(id: Int) {
        getTvShowDetailsUseCase(id).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.update {
                        it.copy(
                            tvShowDetail = result.data,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                is Resource.Error -> {
                    _state.update {
                        it.copy(
                            error = result.message,
                            isLoading = false
                        )
                    }
                }
                is Resource.Loading -> {
                    _state.update { it.copy(isLoading = true) }
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun toggleFavorite() {
        val detail = _state.value.tvShowDetail?.detail ?: return
        val favorite = Favorite(
            id = detail.id,
            title = detail.name,
            posterPath = detail.posterPath,
            releaseDate = detail.firstAirDate,
            voteAverage = detail.voteAverage,
            mediaType = "tv"
        )
        viewModelScope.launch {
            toggleFavoriteUseCase(favorite)
            _state.update {
                it.copy(
                    tvShowDetail = it.tvShowDetail?.copy(
                        isFavorite = !it.tvShowDetail.isFavorite
                    )
                )
            }
        }
    }
}
