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
import kotlinx.coroutines.flow.collectLatest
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
        observeLikedContent()
    }

    fun onEvent(event: LikedContentEvent) {
        when (event) {
            LikedContentEvent.LoadLikedContent -> { /* observed automatically */ }
        }
    }

    private fun observeLikedContent() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            authRepository.currentUser.collectLatest { user ->
                if (user == null) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "User not logged in",
                            likedMovies = emptyList(),
                            likedTvShows = emptyList()
                        )
                    }
                    return@collectLatest
                }

                val movieCache = mutableMapOf<Int, Movie>()
                val tvCache = mutableMapOf<Int, TvShow>()

                socialRepository.getLikedMediaIds(user.uid).collect { likedIds ->
                    val movieIds = likedIds.filter { it.first == "movie" }.map { it.second }
                    val tvIds = likedIds.filter { it.first == "tv" }.map { it.second }

                    val (movieDetails, tvDetails) = kotlinx.coroutines.coroutineScope {
                        val movieTasks = movieIds.map { id ->
                            async {
                                movieCache[id] ?: runCatching { movieRepository.getMovieDetails(id) }.getOrNull()?.let { d ->
                                    Movie(d.id, d.title, d.overview, d.posterPath, d.backdropPath, d.voteAverage, d.releaseDate, emptyList()).also { movieCache[id] = it }
                                }
                            }
                        }

                        val tvTasks = tvIds.map { id ->
                            async {
                                tvCache[id] ?: runCatching { movieRepository.getTvShowDetails(id) }.getOrNull()?.let { d ->
                                    TvShow(d.id, d.name, d.overview, d.posterPath, d.backdropPath, d.voteAverage, d.firstAirDate, emptyList()).also { tvCache[id] = it }
                                }
                            }
                        }

                        movieTasks.awaitAll().filterNotNull() to tvTasks.awaitAll().filterNotNull()
                    }

                    _state.update {
                        it.copy(
                            isLoading = false,
                            likedMovies = movieDetails,
                            likedTvShows = tvDetails,
                            error = null
                        )
                    }
                }
            }
        }
    }
}

