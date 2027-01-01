package com.serxanallahverdiyev.movieapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.serxanallahverdiyev.movieapp.presentation.actor_detail.ActorDetailScreen
import com.serxanallahverdiyev.movieapp.presentation.auth.AuthViewModel
import com.serxanallahverdiyev.movieapp.presentation.auth.LoginScreen
import com.serxanallahverdiyev.movieapp.presentation.discover.DiscoverScreen
import com.serxanallahverdiyev.movieapp.presentation.edit_profile.EditProfileScreen
import com.serxanallahverdiyev.movieapp.presentation.favorites.FavoritesScreen
import com.serxanallahverdiyev.movieapp.presentation.genre_results.GenreResultsScreen
import com.serxanallahverdiyev.movieapp.presentation.home.HomeScreen
import com.serxanallahverdiyev.movieapp.presentation.liked_content.LikedContentScreen
import com.serxanallahverdiyev.movieapp.presentation.movie_detail.MovieDetailScreen
import com.serxanallahverdiyev.movieapp.presentation.navigation.MovieNavKey
import com.serxanallahverdiyev.movieapp.presentation.profile.ProfileScreen
import com.serxanallahverdiyev.movieapp.presentation.search.SearchScreen
import com.serxanallahverdiyev.movieapp.presentation.tv_detail.TvShowDetailScreen
import com.serxanallahverdiyev.movieapp.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val key: MovieNavKey
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovieAppTheme {
                val authViewModel: AuthViewModel = hiltViewModel()
                val authState by authViewModel.state.collectAsState()
                
                val backStack = rememberNavBackStack(MovieNavKey.Home)
                
                LaunchedEffect(authState.user) {
                    if (authState.user == null) {
                        val currentKey = backStack.lastOrNull()
                        if (currentKey != null && currentKey !in listOf(MovieNavKey.Home, MovieNavKey.Discover, MovieNavKey.Search, MovieNavKey.Login)) {
                            backStack.removeAll { it !in listOf(MovieNavKey.Home, MovieNavKey.Discover, MovieNavKey.Search) }
                            if (backStack.none { it is MovieNavKey.Login }) {
                                backStack.add(MovieNavKey.Login)
                            }
                        }
                    }
                }
                
                fun popBack() {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.size - 1)
                    }
                }

                fun navigateTo(key: MovieNavKey) {
                    if (backStack.lastOrNull() == key) return
                    
                    backStack.removeAll { it == key }
                    backStack.add(key)
                }

                fun onBottomNavClick(key: MovieNavKey) {
                    val currentKey = backStack.lastOrNull()
                    if (currentKey == key) return
                    
                    if (key == MovieNavKey.Home) {
                        backStack.clear()
                        backStack.add(MovieNavKey.Home)
                    } else {
                        backStack.clear()
                        backStack.add(MovieNavKey.Home)
                        if (key == MovieNavKey.Favorites && authState.user == null) {
                            backStack.add(MovieNavKey.Login)
                        } else {
                            backStack.add(key)
                        }
                    }
                }

                val entryProvider = remember {
                    entryProvider<NavKey> {
                        entry<MovieNavKey.Home> {
                            HomeScreen(
                                onMovieClick = { id -> navigateTo(MovieNavKey.MovieDetail(id)) },
                                onTvShowClick = { id -> navigateTo(MovieNavKey.TvShowDetail(id)) },
                                onSearchClick = { navigateTo(MovieNavKey.Search) },
                                onProfileClick = { navigateTo(MovieNavKey.Profile) }
                            )
                        }
                        entry<MovieNavKey.Discover> {
                            DiscoverScreen(
                                onGenreClick = { genre, isMovie ->
                                    navigateTo(MovieNavKey.GenreResults(genre.id, genre.name, isMovie))
                                }
                            )
                        }
                        entry<MovieNavKey.Favorites> {
                            if (authState.user == null) {
                                SideEffect {
                                    backStack.removeAll { it == MovieNavKey.Favorites }
                                    if (backStack.none { it is MovieNavKey.Login }) {
                                        backStack.add(MovieNavKey.Login)
                                    }
                                }
                                Box(modifier = Modifier.fillMaxSize())
                            } else {
                                FavoritesScreen(
                                    onMovieClick = { id -> navigateTo(MovieNavKey.MovieDetail(id)) },
                                    onTvShowClick = { id -> navigateTo(MovieNavKey.TvShowDetail(id)) }
                                )
                            }
                        }
                        entry<MovieNavKey.Search> {
                            SearchScreen(
                                onMovieClick = { id -> navigateTo(MovieNavKey.MovieDetail(id)) },
                                onTvShowClick = { id -> navigateTo(MovieNavKey.TvShowDetail(id)) },
                                onActorClick = { id -> navigateTo(MovieNavKey.ActorDetail(id)) }
                            )
                        }
                        entry<MovieNavKey.MovieDetail> { key ->
                            MovieDetailScreen(
                                movieId = key.id,
                                onBackClick = { popBack() },
                                onActorClick = { id -> navigateTo(MovieNavKey.ActorDetail(id)) },
                                onNavigateToLogin = { navigateTo(MovieNavKey.Login) }
                            )
                        }
                        entry<MovieNavKey.TvShowDetail> { key ->
                            TvShowDetailScreen(
                                tvShowId = key.id,
                                onBackClick = { popBack() },
                                onActorClick = { id -> navigateTo(MovieNavKey.ActorDetail(id)) },
                                onNavigateToLogin = { navigateTo(MovieNavKey.Login) }
                            )
                        }
                        entry<MovieNavKey.ActorDetail> { key ->
                            ActorDetailScreen(
                                actorId = key.id,
                                onBackClick = { popBack() },
                                onMovieClick = { id -> navigateTo(MovieNavKey.MovieDetail(id)) },
                                onTvShowClick = { id -> navigateTo(MovieNavKey.TvShowDetail(id)) }
                            )
                        }
                        entry<MovieNavKey.GenreResults> { key ->
                            GenreResultsScreen(
                                genreId = key.genreId,
                                genreName = key.genreName,
                                isMovie = key.isMovie,
                                onBackClick = { popBack() },
                                onMovieClick = { id -> navigateTo(MovieNavKey.MovieDetail(id)) },
                                onTvShowClick = { id -> navigateTo(MovieNavKey.TvShowDetail(id)) }
                            )
                        }
                        entry<MovieNavKey.Login> {
                            LoginScreen(
                                onLoginSuccess = { 
                                    backStack.removeAll { it is MovieNavKey.Login }
                                }
                            )
                        }
                        entry<MovieNavKey.Profile> {
                            if (authState.user == null) {
                                SideEffect {
                                    backStack.removeAll { it == MovieNavKey.Profile }
                                    if (backStack.none { it is MovieNavKey.Login }) {
                                        backStack.add(MovieNavKey.Login)
                                    }
                                }
                                Box(modifier = Modifier.fillMaxSize())
                            } else {
                                ProfileScreen(
                                    onBackClick = { popBack() },
                                    onEditProfileClick = { navigateTo(MovieNavKey.EditProfile) },
                                    onLikedContentClick = { navigateTo(MovieNavKey.LikedContent) },
                                    onFavoritesClick = { navigateTo(MovieNavKey.Favorites) },
                                    onNavigateToLogin = { navigateTo(MovieNavKey.Login) }
                                )
                            }
                        }
                        entry<MovieNavKey.LikedContent> {
                            LikedContentScreen(
                                onBackClick = { popBack() },
                                onMovieClick = { id -> navigateTo(MovieNavKey.MovieDetail(id)) },
                                onTvShowClick = { id -> navigateTo(MovieNavKey.TvShowDetail(id)) }
                            )
                        }
                        entry<MovieNavKey.EditProfile> {
                            EditProfileScreen(
                                onBackClick = { popBack() }
                            )
                        }
                    }
                }

                Scaffold(
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        val currentKey = backStack.lastOrNull()
                        if (currentKey is MovieNavKey && currentKey.isBottomBarScreen) {
                            NavigationBar(
                                containerColor = BackgroundBlack,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .border(1.dp, AccentPurple, RoundedCornerShape(20.dp))
                                    .clip(RoundedCornerShape(20.dp))
                            ) {
                                val items = listOf(
                                    BottomNavItem("Home", Icons.Default.Home, MovieNavKey.Home),
                                    BottomNavItem("Discover", Icons.Default.Explore, MovieNavKey.Discover),
                                    BottomNavItem("Favorites", Icons.Default.Favorite, MovieNavKey.Favorites),
                                    BottomNavItem("Search", Icons.Default.Search, MovieNavKey.Search)
                                )
                                
                                items.forEach { item ->
                                    NavigationBarItem(
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label) },
                                        selected = currentKey == item.key,
                                        onClick = { onBottomNavClick(item.key) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = AccentPurple,
                                            selectedTextColor = AccentPurple,
                                            unselectedIconColor = SecondaryGray,
                                            unselectedTextColor = SecondaryGray,
                                            indicatorColor = Color.Transparent
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavDisplay(
                            entries = rememberDecoratedNavEntries(
                                backStack = backStack,
                                entryProvider = entryProvider
                            ),
                            onBack = { popBack() }
                        )
                    }
                }
            }
        }
    }
}

