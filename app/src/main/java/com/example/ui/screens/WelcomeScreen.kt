package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val WelcomeEmeraldTop = Color(0xFF0E4B33)
private val WelcomeEmeraldBottom = Color(0xFF0B3F2B)
private val WelcomeGoldGlow = Color(0xFFFFD86B)
private val WelcomeGoldSoft = Color(0xFFD4AF37)
private val WelcomeGoldWarm = Color(0xFFFFF1B8)

private data class SparkleSpec(
    val startX: Float,
    val startY: Float,
    val driftX: Float,
    val riseY: Float,
    val radiusDp: Float,
    val delayFraction: Float
)

private val quranSparkles = listOf(
    SparkleSpec(0.36f, 0.56f, -0.06f, 0.16f, 3.2f, 0.00f),
    SparkleSpec(0.42f, 0.52f, -0.04f, 0.21f, 2.6f, 0.08f),
    SparkleSpec(0.48f, 0.50f, -0.01f, 0.24f, 3.6f, 0.04f),
    SparkleSpec(0.52f, 0.51f, 0.02f, 0.23f, 2.8f, 0.12f),
    SparkleSpec(0.58f, 0.54f, 0.05f, 0.19f, 3.4f, 0.06f),
    SparkleSpec(0.64f, 0.57f, 0.07f, 0.15f, 2.4f, 0.16f),
    SparkleSpec(0.45f, 0.58f, -0.03f, 0.18f, 2.2f, 0.20f),
    SparkleSpec(0.56f, 0.58f, 0.04f, 0.20f, 2.5f, 0.18f),
    SparkleSpec(0.50f, 0.55f, 0.00f, 0.27f, 4.0f, 0.10f),
    SparkleSpec(0.39f, 0.49f, -0.05f, 0.17f, 2.0f, 0.24f),
    SparkleSpec(0.61f, 0.49f, 0.05f, 0.17f, 2.1f, 0.22f)
)

/**
 * Step 1: Welcome Screen displaying the exact provided artwork verbatim
 * (deep emerald lattice, gold arch, Urdu welcome heading, open gift box with glowing Quran,
 * and "Tap to Open" badge).
 *
 * Tapping the gift box or "Tap to Open" area triggers a ~1.35s golden Quran highlight
 * & gentle rise/zoom animation without altering the artwork or text, then cross-dissolves
 * smoothly into Step 2 (SplashScreen).
 */
@Composable
fun WelcomeScreen(
    onOpened: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isOpening by remember { mutableStateOf(false) }

    // Triggered animation values (0f -> 1f over ~1.35s)
    val openProgress = remember { Animatable(0f) }
    val glowPulse = remember { Animatable(0f) }
    val rippleProgress = remember { Animatable(0f) }

    // Subtle idle breathing pulse before tap
    val infiniteTransition = rememberInfiniteTransition(label = "welcome_idle")
    val idleGlow by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.20f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_quran_glow"
    )
    val idleBadgeAlpha by infiniteTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_badge_glow"
    )

    val triggerOpen: () -> Unit = {
        if (!isOpening) {
            isOpening = true
            scope.launch {
                launch {
                    rippleProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    glowPulse.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
                    )
                    glowPulse.animateTo(
                        targetValue = 0.72f,
                        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    openProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 1300, easing = FastOutSlowInEasing)
                    )
                }
                delay(1380L)
                onOpened()
            }
        }
    }

    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(WelcomeEmeraldTop, Color(0xFF145333), WelcomeEmeraldBottom)
                )
            )
            .testTag("welcome_screen"),
        contentAlignment = Alignment.Center
    ) {
        val containerW = with(density) { maxWidth.toPx() }
        val containerH = with(density) { maxHeight.toPx() }
        val imageAspect = 756f / 1344f // Exact 9:16 dimensions of welcome_gift_bg.jpg
        val containerAspect = if (containerH > 0f) containerW / containerH else imageAspect

        // Crop seamlessly on portrait phones close to 9:16; fit safely on wide/landscape displays so artwork is never cut off.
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
        val offsetX = (containerW - renderW) / 2f
        val offsetY = (containerH - renderH) / 2f

        val p = openProgress.value
        val subtleZoom = 1f + (p * 0.048f)
        val gentleRisePx = with(density) { (-10.dp).toPx() } * p

        Box(
            modifier = Modifier
                .size(
                    width = with(density) { renderW.toDp() },
                    height = with(density) { renderH.toDp() }
                )
                .graphicsLayer {
                    scaleX = subtleZoom
                    scaleY = subtleZoom
                    translationY = gentleRisePx * 0.35f
                    transformOrigin = TransformOrigin(0.50f, 0.54f)
                }
        ) {
            // Verbatim Step 1 artwork — zero modification to colors, layout, or Urdu wording.
            Image(
                painter = painterResource(id = R.drawable.welcome_gift_bg),
                contentDescription = "Welcome to Noor-e-Huda 2027 from Dera Shah Zubair — tap the gift box to open",
                contentScale = if (isWideViewport) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Non-destructive golden glow pulse, light rays, and rising sparkles centered on the Quran.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val quranCenter = Offset(w * 0.50f, h * (0.53f - 0.015f * p))
                val activeGlow = if (isOpening) {
                    (0.18f + glowPulse.value * 0.44f).coerceIn(0f, 0.65f)
                } else {
                    idleGlow
                }
                val glowRadius = w * (0.34f + p * 0.24f)

                // Soft radiant halo emanating from the open Holy Quran
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            WelcomeGoldWarm.copy(alpha = activeGlow),
                            WelcomeGoldGlow.copy(alpha = activeGlow * 0.55f),
                            WelcomeGoldSoft.copy(alpha = activeGlow * 0.16f),
                            Color.Transparent
                        ),
                        center = quranCenter,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = quranCenter
                )

                // Rising golden light rays during gift-open animation
                if (p > 0.01f) {
                    val rayAlpha = sin(p * PI).toFloat().coerceIn(0f, 1f) * 0.26f
                    val rayAngles = listOf(-42f, -24f, -9f, 6f, 20f, 36f)
                    rayAngles.forEachIndexed { idx, deg ->
                        val rad = Math.toRadians((deg - 90f).toDouble())
                        val rayLen = h * (0.16f + (idx % 2) * 0.07f + p * 0.09f)
                        val spread = w * 0.028f
                        val endX = quranCenter.x + (cos(rad) * rayLen).toFloat()
                        val endY = quranCenter.y + (sin(rad) * rayLen).toFloat()
                        val perpX = -sin(rad).toFloat() * spread
                        val perpY = cos(rad).toFloat() * spread
                        val path = Path().apply {
                            moveTo(quranCenter.x, quranCenter.y + h * 0.02f)
                            lineTo(endX + perpX, endY + perpY)
                            lineTo(endX - perpX, endY - perpY)
                            close()
                        }
                        drawPath(
                            path = path,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    WelcomeGoldWarm.copy(alpha = rayAlpha),
                                    Color.Transparent
                                ),
                                start = quranCenter,
                                end = Offset(endX, endY)
                            )
                        )
                    }

                    // Floating golden sparkle particles rising upward from the Quran
                    quranSparkles.forEach { sp ->
                        val localP = ((p - sp.delayFraction) / (1f - sp.delayFraction)).coerceIn(0f, 1f)
                        if (localP > 0f) {
                            val sx = w * (sp.startX + sp.driftX * localP)
                            val sy = h * (sp.startY - sp.riseY * localP)
                            val sparkAlpha = sin(localP * PI).toFloat().coerceIn(0f, 1f) * 0.9f
                            val radiusPx = with(density) { sp.radiusDp.dp.toPx() } * (0.8f + 0.45f * sparkAlpha)
                            drawCircle(
                                color = WelcomeGoldWarm.copy(alpha = sparkAlpha),
                                radius = radiusPx,
                                center = Offset(sx, sy)
                            )
                            drawCircle(
                                color = WelcomeGoldGlow.copy(alpha = sparkAlpha * 0.35f),
                                radius = radiusPx * 2.4f,
                                center = Offset(sx, sy)
                            )
                        }
                    }
                }

                // Subtle glowing border highlight around the "Tap to Open" badge
                val badgeLeft = w * 0.285f
                val badgeTop = h * 0.835f
                val badgeW = w * 0.43f
                val badgeH = h * 0.056f
                val badgeOutlineAlpha = if (isOpening) {
                    (1f - rippleProgress.value).coerceIn(0f, 1f) * 0.75f
                } else {
                    idleBadgeAlpha
                }
                drawRoundRect(
                    color = WelcomeGoldGlow.copy(alpha = badgeOutlineAlpha),
                    topLeft = Offset(badgeLeft, badgeTop),
                    size = Size(badgeW, badgeH),
                    cornerRadius = CornerRadius(badgeH / 2f, badgeH / 2f),
                    style = Stroke(width = with(density) { 1.8.dp.toPx() })
                )

                // Expanding tap ripple ring over the badge
                if (rippleProgress.value > 0f && rippleProgress.value < 1f) {
                    val rp = rippleProgress.value
                    val expand = with(density) { (20.dp * rp).toPx() }
                    drawRoundRect(
                        color = WelcomeGoldWarm.copy(alpha = (1f - rp) * 0.7f),
                        topLeft = Offset(badgeLeft - expand, badgeTop - expand * 0.55f),
                        size = Size(badgeW + expand * 2f, badgeH + expand * 1.1f),
                        cornerRadius = CornerRadius((badgeH + expand) / 2f, (badgeH + expand) / 2f),
                        style = Stroke(width = with(density) { 2.dp.toPx() })
                    )
                }
            }

            // Interactive hitbox over the gift box + glowing Quran
            val giftInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (renderW * 0.16f).roundToInt(),
                            y = (renderH * 0.36f).roundToInt()
                        )
                    }
                    .size(
                        width = with(density) { (renderW * 0.68f).toDp() },
                        height = with(density) { (renderH * 0.44f).toDp() }
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .testTag("welcome_gift_box")
                    .semantics {
                        contentDescription = "Open the gift box containing the Holy Quran"
                    }
                    .clickable(
                        indication = null,
                        interactionSource = giftInteraction,
                        role = Role.Button,
                        onClick = triggerOpen
                    )
            )

            // Interactive hitbox over the "Tap to Open" badge + double chevron area
            val badgeInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (renderW * 0.18f).roundToInt(),
                            y = (renderH * 0.80f).roundToInt()
                        )
                    }
                    .size(
                        width = with(density) { (renderW * 0.64f).toDp() },
                        height = with(density) { (renderH * 0.16f).toDp() }
                    )
                    .clip(RoundedCornerShape(32.dp))
                    .testTag("welcome_tap_to_open")
                    .semantics {
                        contentDescription = "Tap to Open"
                    }
                    .clickable(
                        indication = null,
                        interactionSource = badgeInteraction,
                        role = Role.Button,
                        onClick = triggerOpen
                    )
            )
        }

        // Also keep full-width subtle side-margin tap safe on wide screens without obstructing anything
        if (offsetX > 0f || offsetY > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = triggerOpen
                    )
            )
        }
    }
}
