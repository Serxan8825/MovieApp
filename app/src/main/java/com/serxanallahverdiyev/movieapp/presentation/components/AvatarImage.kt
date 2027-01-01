package com.serxanallahverdiyev.movieapp.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.serxanallahverdiyev.movieapp.R

@Composable
fun AvatarImage(
    avatarId: String,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp
) {
    val drawableRes = when (avatarId) {
        "man1", "avatar_01" -> R.drawable.man1
        "woman1", "avatar_02" -> R.drawable.woman1
        "man2", "avatar_03" -> R.drawable.man2
        "woman2", "avatar_04" -> R.drawable.woman2
        "man3", "avatar_05" -> R.drawable.man3
        "woman3", "avatar_06" -> R.drawable.woman3
        else -> R.drawable.man1
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "Avatar",
            modifier = Modifier.fillMaxSize().clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}
