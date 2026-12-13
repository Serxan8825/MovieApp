package com.serxanallahverdiyev.movieapp.presentation.liked_content

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.serxanallahverdiyev.movieapp.domain.model.Movie
import com.serxanallahverdiyev.movieapp.domain.model.TvShow
import com.serxanallahverdiyev.movieapp.domain.repository.AuthRepository
import com.serxanallahverdiyev.movieapp.domain.repository.MovieRepository
import com.serxanallahverdiyev.movieapp.domain.repository.SocialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LikedContentViewModel @Inject constructor(
    private val socialRepository: SocialRepository,
    private val movieRepository: MovieRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LikedContentState())
    val state = _state.asStateFlow()

    init {
        onEvent(LikedContentEvent.LoadLikedContent)
    }

    fun onEvent(event: LikedContentEvent) {
        when (event) {
            LikedContentEvent.LoadLikedContent -> loadLikedContent()
        }
    }

    private fun loadLikedContent() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val user = authRepository.currentUser.first()
            if (user == null) {
                _state.update { it.copy(isLoading = false, error = "User not logged in") }
                return@launch
            }

            socialRepository.getLikedMediaIds(user.uid).onSuccess { likedIds ->
                val movieTasks = likedIds.filter { it.first == "movie" }.map { (_, id) ->
                    async { runCatching { movieRepository.getMovieDetails(id) }.getOrNull() }
                }
                val tvTasks = likedIds.filter { it.first == "tv" }.map { (_, id) ->
                    async { runCatching { movieRepository.getTvShowDetails(id) }.getOrNull() }
                }

                val movieDetails = movieTasks.awaitAll().filterNotNull()
                val tvDetails = tvTasks.awaitAll().filterNotNull()

                _state.update {
                    it.copy(
                        isLoading = false,
                        likedMovies = movieDetails.map { d ->
                            Movie(d.id, d.title, d.overview, d.posterPath, d.backdropPath, d.voteAverage, d.releaseDate, emptyList())
                        },
                        likedTvShows = tvDetails.map { d ->
                            TvShow(d.id, d.name, d.overview, d.posterPath, d.backdropPath, d.voteAverage, d.firstAirDate, emptyList())
                        }
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, error = e.localizedMessage) }
            }
        }
    }
}
