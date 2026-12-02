package me.flamewall.maddookie.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import me.flamewall.maddookie.app.ui.MaddookieIcon
import me.flamewall.maddookie.app.ui.appTween

@Composable
fun IntroOverlay(homeReady: Boolean, onFinished: () -> Unit) {
    val currentHomeReady by rememberUpdatedState(homeReady)
    val logo = remember { MaddookieIcon.load(INTRO_LOGO_PIXELS) }
    var visible by remember { mutableStateOf(false) }

    val logoAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = appTween(550),
        label = "intro-logo-alpha",
    )
    val logoScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.92f,
        animationSpec = appTween(550),
        label = "intro-logo-scale",
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(INTRO_MIN_VISIBLE_MILLIS)
        withTimeoutOrNull(HOME_READY_TIMEOUT_MILLIS) {
            snapshotFlow { currentHomeReady }.first { it }
        }
        visible = false
        delay(550)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        logo?.let { bitmap ->
            Image(
                bitmap = bitmap,
                contentDescription = "Maddookie",
                modifier = Modifier
                    .size(220.dp)
                    .graphicsLayer {
                        alpha = logoAlpha
                        scaleX = logoScale
                        scaleY = logoScale
                    },
                contentScale = ContentScale.Fit,
            )
        }
    }
}

private const val INTRO_LOGO_PIXELS = 512
private const val INTRO_MIN_VISIBLE_MILLIS = 1_100L
private const val HOME_READY_TIMEOUT_MILLIS = 15_000L
