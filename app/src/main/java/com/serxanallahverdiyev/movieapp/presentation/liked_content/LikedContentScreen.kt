package com.serxanallahverdiyev.movieapp.presentation.liked_content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.serxanallahverdiyev.movieapp.core.ui.MoviePosterCard
import com.serxanallahverdiyev.movieapp.ui.theme.AccentPurple
import com.serxanallahverdiyev.movieapp.ui.theme.PrimaryWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LikedContentScreen(
    onBackClick: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
    viewModel: LikedContentViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Liked Content", color = PrimaryWhite, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = AccentPurple)
            } else if (state.likedMovies.isEmpty() && state.likedTvShows.isEmpty()) {
                Text(
                    text = "No liked content yet.",
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (state.likedMovies.isNotEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            Text("Movies", style = MaterialTheme.typography.titleMedium, color = PrimaryWhite, fontWeight = FontWeight.Bold)
                        }
                        items(state.likedMovies) { movie ->
                            MoviePosterCard(
                                posterPath = movie.posterPath,
                                title = movie.title,
                                rating = movie.voteAverage,
                                releaseDate = movie.releaseDate,
                                onClick = { onMovieClick(movie.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (state.likedTvShows.isNotEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("TV Shows", style = MaterialTheme.typography.titleMedium, color = PrimaryWhite, fontWeight = FontWeight.Bold)
                        }
                        items(state.likedTvShows) { tvShow ->
                            MoviePosterCard(
                                posterPath = tvShow.posterPath,
                                title = tvShow.name,
                                rating = tvShow.voteAverage,
                                releaseDate = tvShow.firstAirDate,
                                onClick = { onTvShowClick(tvShow.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
