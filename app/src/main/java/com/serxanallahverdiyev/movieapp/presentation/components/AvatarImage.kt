package com.serxanallahverdiyev.movieapp.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AvatarImage(
    avatarId: String,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
    ) {
        when (avatarId) {
            "avatar_01" -> AvatarOne()
            "avatar_02" -> AvatarTwo()
            "avatar_03" -> AvatarThree()
            "avatar_04" -> AvatarFour()
            "avatar_05" -> AvatarFive()
            "avatar_06" -> AvatarSix()
            else -> AvatarOne()
        }
    }
}

@Composable
private fun AvatarOne() {
    // Man - Brown Hair, Blue Shirt
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawCircle(color = Color(0xFFBBDEFB)) // Background

        // Body/Shirt
        drawPath(
            path = Path().apply {
                moveTo(w * 0.15f, h)
                lineTo(w * 0.85f, h)
                quadraticTo(w * 0.85f, h * 0.7f, w * 0.5f, h * 0.7f)
                quadraticTo(w * 0.15f, h * 0.7f, w * 0.15f, h)
            },
            color = Color(0xFF1976D2)
        )

        // Face
        drawOval(
            color = Color(0xFFFFCCBC),
            topLeft = Offset(w * 0.28f, h * 0.25f),
            size = Size(w * 0.44f, h * 0.45f)
        )

        // Hair
        drawPath(
            path = Path().apply {
                moveTo(w * 0.28f, h * 0.45f)
                quadraticTo(w * 0.25f, h * 0.2f, w * 0.5f, h * 0.18f)
                quadraticTo(w * 0.75f, h * 0.2f, w * 0.72f, h * 0.45f)
                lineTo(w * 0.75f, h * 0.35f)
                quadraticTo(w * 0.5f, h * 0.12f, w * 0.25f, h * 0.35f)
                close()
            },
            color = Color(0xFF5D4037)
        )

        // Eyes
        drawCircle(color = Color(0xFF3E2723), radius = w * 0.025f, center = Offset(w * 0.42f, h * 0.45f))
        drawCircle(color = Color(0xFF3E2723), radius = w * 0.025f, center = Offset(w * 0.58f, h * 0.45f))

        // Smile
        drawArc(
            color = Color(0xFFD84315),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.45f, h * 0.55f),
            size = Size(w * 0.1f, h * 0.05f),
            style = Stroke(width = 2f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun AvatarTwo() {
    // Woman - Long Dark Hair, Pink Shirt
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawCircle(color = Color(0xFFF8BBD0))

        // Hair Back
        drawPath(
            path = Path().apply {
                moveTo(w * 0.2f, h)
                lineTo(w * 0.8f, h)
                lineTo(w * 0.85f, h * 0.4f)
                quadraticTo(w * 0.5f, h * 0.1f, w * 0.15f, h * 0.4f)
                close()
            },
            color = Color(0xFF212121)
        )

        // Shirt
        drawPath(
            path = Path().apply {
                moveTo(w * 0.25f, h)
                lineTo(w * 0.75f, h)
                quadraticTo(w * 0.75f, h * 0.75f, w * 0.5f, h * 0.75f)
                quadraticTo(w * 0.25f, h * 0.75f, w * 0.25f, h)
            },
            color = Color(0xFFC2185B)
        )

        // Face
        drawOval(
            color = Color(0xFFFFE0B2),
            topLeft = Offset(w * 0.31f, h * 0.3f),
            size = Size(w * 0.38f, h * 0.42f)
        )

        // Bangs
        drawPath(
            path = Path().apply {
                moveTo(w * 0.31f, h * 0.45f)
                quadraticTo(w * 0.35f, h * 0.25f, w * 0.5f, h * 0.32f)
                quadraticTo(w * 0.65f, h * 0.25f, w * 0.69f, h * 0.45f)
                lineTo(w * 0.69f, h * 0.3f)
                quadraticTo(w * 0.5f, h * 0.22f, w * 0.31f, h * 0.3f)
                close()
            },
            color = Color(0xFF212121)
        )

        // Eyes
        drawCircle(color = Color(0xFF212121), radius = w * 0.025f, center = Offset(w * 0.42f, h * 0.48f))
        drawCircle(color = Color(0xFF212121), radius = w * 0.025f, center = Offset(w * 0.58f, h * 0.48f))
        
        // Smile
        drawArc(
            color = Color(0xFFC2185B),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.44f, h * 0.58f),
            size = Size(w * 0.12f, h * 0.06f),
            style = Stroke(width = 2f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun AvatarThree() {
    // Man - Glasses, Gray Hair, Green Shirt
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawCircle(color = Color(0xFFC8E6C9))

        // Shirt
        drawPath(
            path = Path().apply {
                moveTo(w * 0.2f, h)
                lineTo(w * 0.8f, h)
                quadraticTo(w * 0.8f, h * 0.75f, w * 0.5f, h * 0.75f)
                quadraticTo(w * 0.2f, h * 0.75f, w * 0.2f, h)
            },
            color = Color(0xFF388E3C)
        )

        // Face
        drawOval(
            color = Color(0xFFD7CCC8),
            topLeft = Offset(w * 0.28f, h * 0.28f),
            size = Size(w * 0.44f, h * 0.45f)
        )

        // Hair (Sides)
        drawArc(
            color = Color(0xFFBDBDBD),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.28f, h * 0.28f),
            size = Size(w * 0.44f, h * 0.2f),
            style = Stroke(width = w * 0.06f)
        )

        // Glasses
        val glassSize = w * 0.14f
        drawCircle(
            color = Color(0xFF455A64),
            radius = glassSize / 2,
            center = Offset(w * 0.4f, h * 0.46f),
            style = Stroke(width = 2f)
        )
        drawCircle(
            color = Color(0xFF455A64),
            radius = glassSize / 2,
            center = Offset(w * 0.6f, h * 0.46f),
            style = Stroke(width = 2f)
        )
        drawLine(
            color = Color(0xFF455A64),
            start = Offset(w * 0.47f, h * 0.46f),
            end = Offset(w * 0.53f, h * 0.46f),
            strokeWidth = 2f
        )

        // Eyes (inside glasses)
        drawCircle(color = Color(0xFF3E2723), radius = w * 0.02f, center = Offset(w * 0.4f, h * 0.46f))
        drawCircle(color = Color(0xFF3E2723), radius = w * 0.02f, center = Offset(w * 0.6f, h * 0.46f))

        // Mouth
        drawLine(
            color = Color(0xFF5D4037),
            start = Offset(w * 0.45f, h * 0.62f),
            end = Offset(w * 0.55f, h * 0.62f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun AvatarFour() {
    // Bearded Man - Purple Shirt
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawCircle(color = Color(0xFFE1BEE7))

        // Shirt
        drawPath(
            path = Path().apply {
                moveTo(w * 0.2f, h)
                lineTo(w * 0.8f, h)
                quadraticTo(w * 0.8f, h * 0.7f, w * 0.5f, h * 0.7f)
                quadraticTo(w * 0.2f, h * 0.7f, w * 0.2f, h)
            },
            color = Color(0xFF7B1FA2)
        )

        // Face
        drawOval(
            color = Color(0xFF8D6E63),
            topLeft = Offset(w * 0.28f, h * 0.25f),
            size = Size(w * 0.44f, h * 0.48f)
        )

        // Beard
        drawPath(
            path = Path().apply {
                moveTo(w * 0.28f, h * 0.55f)
                quadraticTo(w * 0.28f, h * 0.8f, w * 0.5f, h * 0.82f)
                quadraticTo(w * 0.72f, h * 0.8f, w * 0.72f, h * 0.55f)
                lineTo(w * 0.65f, h * 0.55f)
                quadraticTo(w * 0.5f, h * 0.68f, w * 0.35f, h * 0.55f)
                close()
            },
            color = Color(0xFF3E2723)
        )

        // Hair
        drawRoundRect(
            color = Color(0xFF3E2723),
            topLeft = Offset(w * 0.32f, h * 0.22f),
            size = Size(w * 0.36f, h * 0.12f),
            cornerRadius = CornerRadius(10f, 10f)
        )

        // Eyes
        drawCircle(color = Color.Black, radius = w * 0.025f, center = Offset(w * 0.42f, h * 0.46f))
        drawCircle(color = Color.Black, radius = w * 0.025f, center = Offset(w * 0.58f, h * 0.46f))
    }
}

@Composable
private fun AvatarFive() {
    // Blonde Woman - Bun, Orange Shirt
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawCircle(color = Color(0xFFFFE0B2))

        // Hair Bun
        drawCircle(
            color = Color(0xFFFFD54F),
            radius = w * 0.12f,
            center = Offset(w * 0.5f, h * 0.22f)
        )

        // Shirt
        drawPath(
            path = Path().apply {
                moveTo(w * 0.25f, h)
                lineTo(w * 0.75f, h)
                quadraticTo(w * 0.75f, h * 0.75f, w * 0.5f, h * 0.75f)
                quadraticTo(w * 0.25f, h * 0.75f, w * 0.25f, h)
            },
            color = Color(0xFFF57C00)
        )

        // Face
        drawOval(
            color = Color(0xFFFFF9C4),
            topLeft = Offset(w * 0.3f, h * 0.32f),
            size = Size(w * 0.4f, h * 0.42f)
        )

        // Hair Main
        drawArc(
            color = Color(0xFFFFD54F),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.3f, h * 0.28f),
            size = Size(w * 0.4f, h * 0.4f)
        )

        // Eyes
        drawCircle(color = Color(0xFF5D4037), radius = w * 0.025f, center = Offset(w * 0.42f, h * 0.48f))
        drawCircle(color = Color(0xFF5D4037), radius = w * 0.025f, center = Offset(w * 0.58f, h * 0.48f))

        // Smile
        drawArc(
            color = Color(0xFFE65100),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.46f, h * 0.58f),
            size = Size(w * 0.08f, h * 0.04f),
            style = Stroke(width = 2f, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun AvatarSix() {
    // Man - Cap, Teal Shirt
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawCircle(color = Color(0xFFB2DFDB))

        // Shirt
        drawPath(
            path = Path().apply {
                moveTo(w * 0.2f, h)
                lineTo(w * 0.8f, h)
                quadraticTo(w * 0.8f, h * 0.7f, w * 0.5f, h * 0.7f)
                quadraticTo(w * 0.2f, h * 0.7f, w * 0.2f, h)
            },
            color = Color(0xFF00796B)
        )

        // Face
        drawOval(
            color = Color(0xFFFFE0B2),
            topLeft = Offset(w * 0.32f, h * 0.3f),
            size = Size(w * 0.36f, h * 0.42f)
        )

        // Cap Top
        drawArc(
            color = Color(0xFF455A64),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.32f, h * 0.28f),
            size = Size(w * 0.36f, h * 0.3f)
        )
        // Cap Visor
        drawRoundRect(
            color = Color(0xFF37474F),
            topLeft = Offset(w * 0.5f, h * 0.38f),
            size = Size(w * 0.25f, h * 0.06f),
            cornerRadius = CornerRadius(5f, 5f)
        )

        // Eyes
        drawCircle(color = Color(0xFF263238), radius = w * 0.025f, center = Offset(w * 0.42f, h * 0.48f))
        drawCircle(color = Color(0xFF263238), radius = w * 0.025f, center = Offset(w * 0.58f, h * 0.48f))

        // Smile
        drawArc(
            color = Color(0xFF004D40),
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.46f, h * 0.58f),
            size = Size(w * 0.08f, h * 0.04f),
            style = Stroke(width = 2f, cap = StrokeCap.Round)
        )
    }
}
