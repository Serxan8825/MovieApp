package com.serxanallahverdiyev.movieapp.presentation.movie_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.serxanallahverdiyev.movieapp.core.common.Resource
import com.serxanallahverdiyev.movieapp.domain.model.Favorite
import com.serxanallahverdiyev.movieapp.domain.repository.AuthRepository
import com.serxanallahverdiyev.movieapp.domain.repository.SocialRepository
import com.serxanallahverdiyev.movieapp.domain.usecase.GetMovieDetailsUseCase
import com.serxanallahverdiyev.movieapp.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    private val getMovieDetailsUseCase: GetMovieDetailsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val socialRepository: SocialRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MovieDetailState())
    val state = _state.asStateFlow()

    private var currentMovieId: Int? = null

    fun onEvent(event: MovieDetailEvent) {
        when (event) {
            is MovieDetailEvent.LoadMovieDetail -> {
                currentMovieId = event.id
                getMovieDetail(event.id)
                observeSocialData(event.id)
            }
            MovieDetailEvent.ToggleFavorite -> toggleFavorite()
            MovieDetailEvent.ToggleLike -> toggleLike()
            is MovieDetailEvent.OnTabSelected -> _state.update { it.copy(selectedTab = event.index) }
            is MovieDetailEvent.OnCommentTextChanged -> _state.update { it.copy(commentText = event.text) }
            MovieDetailEvent.PostComment -> postComment()
            is MovieDetailEvent.DeleteComment -> deleteComment(event.commentId)
        }
    }

    private fun observeSocialData(id: Int) {
        val mediaId = "movie_$id"
        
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
        val movieId = currentMovieId ?: return
        viewModelScope.launch {
            val user = authRepository.currentUser.first()
            if (user != null) {
                socialRepository.toggleLike(user.uid, "movie_$movieId", "movie", movieId)
            }
        }
    }

    private fun postComment() {
        val movieId = currentMovieId ?: return
        val text = _state.value.commentText
        if (text.isBlank()) return

        viewModelScope.launch {
            authRepository.currentUser.firstOrNull()?.let { user ->
                _state.update { it.copy(isPostingComment = true) }
                // We need the full profile for avatarId and userName
                authRepository.getProfile(user.uid).onSuccess { profile ->
                    socialRepository.addComment(
                        mediaId = "movie_$movieId",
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
        val movieId = currentMovieId ?: return
        viewModelScope.launch {
            authRepository.currentUser.firstOrNull()?.let { user ->
                socialRepository.deleteComment("movie_$movieId", commentId, user.uid)
            }
        }
    }

    private fun getMovieDetail(id: Int) {
        getMovieDetailsUseCase(id).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.update {
                        it.copy(
                            movieDetail = result.data,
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
        val detail = _state.value.movieDetail?.detail ?: return
        val favorite = Favorite(
            id = detail.id,
            title = detail.title,
            posterPath = detail.posterPath,
            releaseDate = detail.releaseDate,
            voteAverage = detail.voteAverage,
            mediaType = "movie"
        )
        viewModelScope.launch {
            toggleFavoriteUseCase(favorite)
            _state.update {
                it.copy(
                    movieDetail = it.movieDetail?.copy(
                        isFavorite = !it.movieDetail.isFavorite
                    )
                )
            }
        }
    }
}
