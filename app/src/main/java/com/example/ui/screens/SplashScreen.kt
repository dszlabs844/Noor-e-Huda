package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SplashEmeraldTop = Color(0xFF0E4B33)
private val SplashEmeraldBottom = Color(0xFF0B3F2B)
private val SplashGold = Color(0xFFD4AF37)
private val SplashGoldBright = Color(0xFFFFE082)

/**
 * Step 2: Logo / Splash Screen displaying the exact provided Noor-e-Huda artwork verbatim
 * (geometric lattice border, gold octagonal mosque emblem, ornate divider, "نُورُ الْهُدَى",
 * "NOOR-E-HUDA", "Your Islamic Companion", and "Powered by DSZ Labs" footer).
 *
 * Includes a thin, subtle gold progress shimmer beneath the footer while app data initializes.
 * Auto-advances after ~2.5s OR tap anywhere to continue immediately to the Home Page.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val contentAlpha = remember { Animatable(0.85f) }
    val contentScale = remember { Animatable(0.985f) }
    val progress = remember { Animatable(0f) }

    val shimmerTransition = rememberInfiniteTransition(label = "splash_shimmer")
    val shimmerOffset by shimmerTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    LaunchedEffect(Unit) {
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        launch {
            contentScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
        launch {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2450, easing = LinearEasing)
            )
        }
        delay(2500L)
        onFinished()
    }

    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SplashEmeraldTop, Color(0xFF145333), SplashEmeraldBottom)
                )
            )
            .testTag("splash_screen")
            .semantics {
                contentDescription = "Noor-e-Huda splash screen. Tap anywhere to continue."
            }
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        val containerW = with(density) { maxWidth.toPx() }
        val containerH = with(density) { maxHeight.toPx() }
        val imageAspect = 756f / 1344f
        val containerAspect = if (containerH > 0f) containerW / containerH else imageAspect
        val isWideViewport = containerAspect > 0.72f

        val renderW: Float
        val renderH: Float
        if (isWideViewport) {
            renderH = containerH
            renderW = containerH * imageAspect
        } else {
            if (containerAspect > imageAspect) {
                renderW = containerW
                renderH = containerW / imageAspect
            } else {
                renderH = containerH
                renderW = containerH * imageAspect
            }
        }

        Box(
            modifier = Modifier
                .size(
                    width = with(density) { renderW.toDp() },
                    height = with(density) { renderH.toDp() }
                )
                .graphicsLayer {
                    alpha = contentAlpha.value
                    scaleX = contentScale.value
                    scaleY = contentScale.value
                }
        ) {
            // Verbatim Step 2 artwork — zero edits to colors, layout, emblem, Arabic/English text, or footer.
            Image(
                painter = painterResource(id = R.drawable.splash_emblem_bg),
                contentDescription = "Noor-e-Huda — Your Islamic Companion — Powered by DSZ Labs",
                contentScale = if (isWideViewport) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Subtle thin gold loading progress bar beneath the "Powered by DSZ Labs" footer
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 14.dp, start = 48.dp, end = 48.dp)
                .widthIn(max = 220.dp)
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(50))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackColor = SplashGold.copy(alpha = 0.22f)
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                )
                val filledW = (size.width * progress.value).coerceIn(0f, size.width)
                if (filledW > 0f) {
                    val shimmerCenter = filledW * shimmerOffset
                    val shimmerSpan = (size.width * 0.35f).coerceAtLeast(16f)
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                SplashGold,
                                SplashGoldBright,
                                SplashGold
                            ),
                            start = Offset(shimmerCenter - shimmerSpan, 0f),
                            end = Offset(shimmerCenter + shimmerSpan, 0f)
                        ),
                        topLeft = Offset.Zero,
                        size = Size(filledW, size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                    )
                }
            }
        }
    }
}
