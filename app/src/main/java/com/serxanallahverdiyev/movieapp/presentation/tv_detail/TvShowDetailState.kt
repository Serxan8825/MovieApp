package com.serxanallahverdiyev.movieapp.presentation.tv_detail

import com.serxanallahverdiyev.movieapp.domain.repository.Comment
import com.serxanallahverdiyev.movieapp.domain.usecase.TvShowFullDetail

data class TvShowDetailState(
    val isLoading: Boolean = false,
    val tvShowDetail: TvShowFullDetail? = null,
    val error: String? = null,
    val isLiked: Boolean = false,
    val likeCount: Int = 0,
    val comments: List<Comment> = emptyList(),
    val selectedTab: Int = 0, // 0 for Details, 1 for Comments
    val commentText: String = "",
    val isPostingComment: Boolean = false
)

sealed interface TvShowDetailEvent {
    data class LoadTvShowDetail(val id: Int) : TvShowDetailEvent
    data object ToggleFavorite : TvShowDetailEvent
    data object ToggleLike : TvShowDetailEvent
    data class OnTabSelected(val index: Int) : TvShowDetailEvent
    data class OnCommentTextChanged(val text: String) : TvShowDetailEvent
    data object PostComment : TvShowDetailEvent
    data class DeleteComment(val commentId: String) : TvShowDetailEvent
}
