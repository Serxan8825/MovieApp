package com.serxanallahverdiyev.movieapp.presentation.movie_detail

import com.serxanallahverdiyev.movieapp.domain.repository.Comment
import com.serxanallahverdiyev.movieapp.domain.usecase.MovieFullDetail

data class MovieDetailState(
    val isLoading: Boolean = false,
    val movieDetail: MovieFullDetail? = null,
    val error: String? = null,
    val isLiked: Boolean = false,
    val likeCount: Int = 0,
    val comments: List<Comment> = emptyList(),
    val selectedTab: Int = 0, // 0 for Details, 1 for Comments
    val commentText: String = "",
    val isPostingComment: Boolean = false
)

sealed interface MovieDetailEvent {
    data class LoadMovieDetail(val id: Int) : MovieDetailEvent
    data object ToggleFavorite : MovieDetailEvent
    data object ToggleLike : MovieDetailEvent
    data class OnTabSelected(val index: Int) : MovieDetailEvent
    data class OnCommentTextChanged(val text: String) : MovieDetailEvent
    data object PostComment : MovieDetailEvent
    data class DeleteComment(val commentId: String) : MovieDetailEvent
}
