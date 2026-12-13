package com.serxanallahverdiyev.movieapp.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.serxanallahverdiyev.movieapp.presentation.components.AvatarImage
import com.serxanallahverdiyev.movieapp.ui.theme.AccentPurple
import com.serxanallahverdiyev.movieapp.ui.theme.BackgroundBlack
import com.serxanallahverdiyev.movieapp.ui.theme.PrimaryWhite
import com.serxanallahverdiyev.movieapp.ui.theme.SecondaryGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onLikedContentClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showSignOutDialog by remember { mutableStateOf(false) }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign Out", color = PrimaryWhite) },
            text = { Text("Are you sure you want to sign out?", color = SecondaryGray) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.signOut()
                    showSignOutDialog = false
                }) {
                    Text("Sign Out", color = AccentPurple)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel", color = SecondaryGray)
                }
            },
            containerColor = Color(0xFF1C1C1E)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", color = PrimaryWhite) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundBlack)
            )
        },
        containerColor = BackgroundBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Profile Header
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(AccentPurple.copy(alpha = 0.2f))
                    .clickable { onEditProfileClick() },
                contentAlignment = Alignment.Center
            ) {
                AvatarImage(
                    avatarId = state.user?.avatarId ?: "avatar_01",
                    size = 80.dp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = state.user?.displayName ?: "User Name",
                style = MaterialTheme.typography.headlineSmall,
                color = PrimaryWhite,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = state.user?.email ?: "email@example.com",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryGray
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onEditProfileClick,
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Edit Profile", color = PrimaryWhite)
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Profile Actions
            ProfileMenuItem(
                icon = Icons.Default.Favorite,
                label = "Liked Movies & TV Shows",
                onClick = onLikedContentClick
            )
            HorizontalDivider(color = SecondaryGray.copy(alpha = 0.1f))
            ProfileMenuItem(
                icon = Icons.Default.Bookmark,
                label = "My Favorites",
                onClick = onFavoritesClick
            )
            HorizontalDivider(color = SecondaryGray.copy(alpha = 0.1f))
            ProfileMenuItem(
                icon = Icons.AutoMirrored.Filled.Logout,
                label = "Sign Out",
                textColor = MaterialTheme.colorScheme.error,
                onClick = { showSignOutDialog = true }
            )
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    label: String,
    textColor: Color = PrimaryWhite,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (textColor == PrimaryWhite) AccentPurple else textColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = SecondaryGray,
            modifier = Modifier.size(20.dp)
        )
    }
}
