package com.example.stayease.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stayease.ui.components.StayEaseWordmark
import com.example.stayease.ui.theme.BackgroundLight
import com.example.stayease.ui.theme.CoralContainerLight
import com.example.stayease.ui.theme.InkSecondary
import com.example.stayease.ui.theme.NavyContainerLight
import com.example.stayease.ui.theme.StayCoral
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.StayNavy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StayEaseSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoDismissMillis: Long = 2000L,
    previewCompleted: Boolean = false,
) {
    val coroutineScope = rememberCoroutineScope()

    val badgeScale = remember { Animatable(if (previewCompleted) 1f else 0.72f) }
    val archProgress = remember { Animatable(if (previewCompleted) 1f else 0f) }
    val checkProgress = remember { Animatable(if (previewCompleted) 1f else 0f) }
    val wordmarkAlpha = remember { Animatable(if (previewCompleted) 1f else 0f) }
    val wordmarkOffsetY = remember { Animatable(if (previewCompleted) 0f else 26f) }
    val taglineAlpha = remember { Animatable(if (previewCompleted) 1f else 0f) }
    val loadingProgress = remember { Animatable(if (previewCompleted) 0.78f else 0f) }

    val pulseTransition = rememberInfiniteTransition(label = "splashPulse")
    val haloScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "haloScale",
    )
    val haloAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "haloAlpha",
    )

    LaunchedEffect(previewCompleted) {
        if (previewCompleted) return@LaunchedEffect

        // Smooth linear progress bar spanning the full launch sequence
        launch {
            loadingProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = autoDismissMillis.toInt(), easing = LinearEasing),
            )
        }

        // 1. Logo squircle springs in
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )

        // 2. White arch draws smoothly
        archProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        )

        // 3. Coral checkmark snaps in while app name rises underneath
        launch {
            checkProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            )
        }
        launch {
            wordmarkAlpha.animateTo(1f, animationSpec = tween(380))
        }
        launch {
            wordmarkOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }

        delay(220)
        taglineAlpha.animateTo(1f, animationSpec = tween(340))

        delay((autoDismissMillis - 1150L).coerceAtLeast(450L))
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BackgroundLight,
                        Color(0xFFFDFBF7),
                        BackgroundLight,
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                onFinished()
            }
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Centerpiece: Interactive Animated Logo + App Name + Tagline
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(164.dp),
            ) {
                // Soft Breathing Ambient Rings
                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .scale(haloScale)
                        .alpha(haloAlpha)
                        .clip(CircleShape)
                        .background(CoralContainerLight)
                )
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .scale(1f + (haloScale - 1f) * 0.6f)
                        .alpha(0.55f)
                        .clip(CircleShape)
                        .background(NavyContainerLight)
                )

                // Interactive Drawn Quiet Threshold Logo Badge
                Surface(
                    modifier = Modifier
                        .size(108.dp)
                        .scale(badgeScale.value)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            coroutineScope.launch {
                                badgeScale.animateTo(
                                    0.9f,
                                    animationSpec = tween(90),
                                )
                                badgeScale.animateTo(
                                    1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                )
                            }
                        },
                    shape = RoundedCornerShape(26.dp),
                    color = StayNavy,
                    shadowElevation = 10.dp,
                ) {
                    AnimatedQuietThresholdMark(
                        archProgress = archProgress.value,
                        checkProgress = checkProgress.value,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // App Name Under Logo ("Stayease")
            Box(
                modifier = Modifier.graphicsLayer {
                    alpha = wordmarkAlpha.value
                    translationY = wordmarkOffsetY.value
                },
            ) {
                StayEaseWordmark(
                    fontSize = 36.sp,
                    onDarkSurface = false,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Brand Tagline
            Text(
                text = "BOOK YOUR STAY WITH EASE",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = StayNavy.copy(alpha = 0.72f),
                letterSpacing = 2.4.sp,
                modifier = Modifier.alpha(taglineAlpha.value),
            )
        }

        // Bottom Interactive Loading Indicator & Skip Cue
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Sleek Warm Coral Loading Bar
            Box(
                modifier = Modifier
                    .width(140.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(NavyContainerLight),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(loadingProgress.value.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(StayCoral),
                )
            }

            Text(
                text = "Tap anywhere to continue",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = InkSecondary.copy(alpha = 0.8f),
                modifier = Modifier.alpha(taglineAlpha.value),
            )
        }
    }
}

@Composable
private fun AnimatedQuietThresholdMark(
    archProgress: Float,
    checkProgress: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 512f
        val sy = size.height / 512f

        // Background squircle fill
        drawRoundRect(
            color = StayNavy,
            cornerRadius = CornerRadius(116f * sx, 116f * sy),
        )

        // Exact Quiet Threshold Arch: M140 392 V232 A116 116 0 0 1 372 232 V392
        if (archProgress > 0f) {
            val fullArch = Path().apply {
                moveTo(140f * sx, 392f * sy)
                lineTo(140f * sx, 232f * sy)
                arcTo(
                    rect = Rect(
                        left = 140f * sx,
                        top = 116f * sy,
                        right = 372f * sx,
                        bottom = 348f * sy,
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false,
                )
                lineTo(372f * sx, 392f * sy)
            }
            val drawnArch = Path()
            val measure = PathMeasure().apply { setPath(fullArch, false) }
            measure.getSegment(0f, measure.length * archProgress.coerceIn(0f, 1f), drawnArch, true)

            drawPath(
                path = drawnArch,
                color = Color.White,
                style = Stroke(
                    width = 46f * sx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        // Exact Quiet Threshold Coral Checkmark: M208 292 l36 36 l62 -70
        if (checkProgress > 0f) {
            val fullCheck = Path().apply {
                moveTo(208f * sx, 292f * sy)
                lineTo(244f * sx, 328f * sy)
                lineTo(306f * sx, 258f * sy)
            }
            val drawnCheck = Path()
            val measure = PathMeasure().apply { setPath(fullCheck, false) }
            measure.getSegment(0f, measure.length * checkProgress.coerceIn(0f, 1f), drawnCheck, true)

            drawPath(
                path = drawnCheck,
                color = StayCoral,
                style = Stroke(
                    width = 42f * sx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun StayEaseSplashScreenPreview() {
    StayEaseTheme {
        StayEaseSplashScreen(
            onFinished = {},
            previewCompleted = true,
        )
    }
}
