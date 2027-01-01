package com.serxanallahverdiyev.movieapp.presentation.movie_detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.serxanallahverdiyev.movieapp.core.common.Constants
import com.serxanallahverdiyev.movieapp.domain.model.Cast
import com.serxanallahverdiyev.movieapp.domain.repository.Comment
import com.serxanallahverdiyev.movieapp.presentation.auth.AuthViewModel
import com.serxanallahverdiyev.movieapp.presentation.components.AvatarImage
import com.serxanallahverdiyev.movieapp.ui.theme.AccentPurple
import com.serxanallahverdiyev.movieapp.ui.theme.PrimaryWhite
import com.serxanallahverdiyev.movieapp.ui.theme.RatingYellow
import com.serxanallahverdiyev.movieapp.ui.theme.SecondaryGray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MovieDetailScreen(
    movieId: Int,
    onBackClick: () -> Unit,
    onActorClick: (Int) -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: MovieDetailViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val authState by authViewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(movieId) {
        viewModel.onEvent(MovieDetailEvent.LoadMovieDetail(movieId))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }

        state.error?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Center).padding(16.dp),
                textAlign = TextAlign.Center
            )
        }

        state.movieDetail?.let { fullDetail ->
            val movie = fullDetail.detail
            
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    ) {
                        AsyncImage(
                            model = Constants.IMAGE_BASE_URL + Constants.BACKDROP_SIZE_ORIGINAL + movie.backdropPath,
                            contentDescription = movie.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            MaterialTheme.colorScheme.background
                                        ),
                                        startY = 400f
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = PrimaryWhite
                                )
                            }
                            
                            IconButton(
                                onClick = { viewModel.onEvent(MovieDetailEvent.ToggleFavorite) },
                                modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (fullDetail.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Favorite",
                                    tint = if (fullDetail.isFavorite) AccentPurple else PrimaryWhite
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .offset(y = (-40).dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .width(120.dp)
                                .height(180.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            AsyncImage(
                                model = Constants.IMAGE_BASE_URL + Constants.POSTER_SIZE_W500 + movie.posterPath,
                                contentDescription = movie.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = movie.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = PrimaryWhite,
                                fontWeight = FontWeight.Bold
                            )
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = RatingYellow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format("%.1f", movie.voteAverage),
                                    color = PrimaryWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                IconButton(
                                    onClick = {
                                        if (authState.user == null) onNavigateToLogin()
                                        else viewModel.onEvent(MovieDetailEvent.ToggleLike)
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = if (state.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Like",
                                        tint = if (state.isLiked) Color.Red else PrimaryWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${state.likeCount}",
                                    color = PrimaryWhite,
                                    fontSize = 14.sp
                                )
                            }
                            
                            Text(
                                text = "${movie.releaseDate?.take(4)} • ${movie.runtime ?: 0} min",
                                color = SecondaryGray,
                                fontSize = 14.sp
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Button(
                                onClick = {
                                    fullDetail.trailerUrl?.let { key ->
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(Constants.YOUTUBE_URL + key))
                                        context.startActivity(intent)
                                    }
                                },
                                enabled = fullDetail.trailerUrl != null,
                                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Watch Trailer", color = PrimaryWhite)
                            }
                        }
                    }
                }

                item {
                    TabRow(
                        selectedTabIndex = state.selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = AccentPurple,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[state.selectedTab]),
                                color = AccentPurple
                            )
                        },
                        divider = {},
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Tab(
                            selected = state.selectedTab == 0,
                            onClick = { viewModel.onEvent(MovieDetailEvent.OnTabSelected(0)) },
                            text = { Text("Details", color = if (state.selectedTab == 0) PrimaryWhite else SecondaryGray) }
                        )
                        Tab(
                            selected = state.selectedTab == 1,
                            onClick = { viewModel.onEvent(MovieDetailEvent.OnTabSelected(1)) },
                            text = { Text("Comments", color = if (state.selectedTab == 1) PrimaryWhite else SecondaryGray) }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (state.selectedTab == 0) {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                text = "Overview",
                                style = MaterialTheme.typography.titleLarge,
                                color = PrimaryWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = movie.overview,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryGray,
                                lineHeight = 20.sp
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Cast",
                            style = MaterialTheme.typography.titleLarge,
                            color = PrimaryWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(fullDetail.cast) { actor ->
                                ActorItem(
                                    actor = actor,
                                    onClick = { onActorClick(actor.id) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                } else {
                    if (state.comments.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                Text("No comments yet. Be the first to share your thoughts!", color = SecondaryGray, textAlign = TextAlign.Center)
                            }
                        }
                    } else {
                        items(state.comments) { comment ->
                            CommentItem(
                                comment = comment,
                                currentUserId = authState.user?.uid,
                                onDeleteClick = { viewModel.onEvent(MovieDetailEvent.DeleteComment(comment.id)) }
                            )
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }

            if (state.selectedTab == 1) {
                CommentInputArea(
                    text = state.commentText,
                    onTextChange = { viewModel.onEvent(MovieDetailEvent.OnCommentTextChanged(it)) },
                    onPostClick = {
                        if (authState.user == null) onNavigateToLogin()
                        else viewModel.onEvent(MovieDetailEvent.PostComment)
                    },
                    isLoading = state.isPostingComment,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                )
            }
        }
    }
}

@Composable
fun CommentItem(
    comment: Comment,
    currentUserId: String?,
    onDeleteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(Color(0xFF1C1C1E), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarImage(
                avatarId = comment.avatarId,
                size = 32.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = comment.userName, color = PrimaryWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(comment.createdAt)),
                    color = SecondaryGray,
                    fontSize = 10.sp
                )
            }
            if (comment.userId == currentUserId) {
                IconButton(onClick = onDeleteClick, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = comment.text, color = PrimaryWhite, fontSize = 14.sp)
    }
}

@Composable
fun CommentInputArea(
    text: String,
    onTextChange: (String) -> Unit,
    onPostClick: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF08090D),
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text("Write a comment...", color = SecondaryGray) },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF1C1C1E),
                    unfocusedContainerColor = Color(0xFF1C1C1E),
                    focusedTextColor = PrimaryWhite,
                    unfocusedTextColor = PrimaryWhite,
                    cursorColor = AccentPurple,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(24.dp),
                maxLines = 4
            )
            Spacer(modifier = Modifier.width(8.dp))
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AccentPurple)
            } else {
                IconButton(
                    onClick = onPostClick,
                    enabled = text.isNotBlank(),
                    colors = IconButtonDefaults.iconButtonColors(contentColor = AccentPurple)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Post")
                }
            }
        }
    }
}

@Composable
fun ActorItem(
    actor: Cast,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = Constants.IMAGE_BASE_URL + Constants.PROFILE_SIZE_W185 + actor.profilePath,
            contentDescription = actor.name,
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = actor.name,
            style = MaterialTheme.typography.bodySmall,
            color = PrimaryWhite,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Text(
            text = actor.character,
            style = MaterialTheme.typography.labelSmall,
            color = SecondaryGray,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}
