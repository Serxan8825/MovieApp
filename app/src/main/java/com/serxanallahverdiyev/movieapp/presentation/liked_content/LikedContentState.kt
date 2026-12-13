package com.serxanallahverdiyev.movieapp.presentation.liked_content

import com.serxanallahverdiyev.movieapp.domain.model.Movie
import com.serxanallahverdiyev.movieapp.domain.model.TvShow

data class LikedContentState(
    val isLoading: Boolean = false,
    val likedMovies: List<Movie> = emptyList(),
    val likedTvShows: List<TvShow> = emptyList(),
    val error: String? = null
)

sealed interface LikedContentEvent {
    data object LoadLikedContent : LikedContentEvent
}
