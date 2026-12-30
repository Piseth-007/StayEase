package com.example.stayease.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stayease.ui.components.StayEaseWordmark
import com.example.stayease.ui.theme.AppBackground
import com.example.stayease.ui.theme.ForestGreen
import com.example.stayease.ui.theme.SoftSage
import com.example.stayease.ui.theme.StayEaseTheme
import com.example.stayease.ui.theme.TextSecondary
import com.example.stayease.ui.theme.WarmOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StayEaseSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoDismissMillis: Long = 1600L,
    previewCompleted: Boolean = false,
) {
    val coroutineScope = rememberCoroutineScope()

    val badgeScale = remember { Animatable(if (previewCompleted) 1f else 0.8f) }
    val archProgress = remember { Animatable(if (previewCompleted) 1f else 0f) }
    val checkProgress = remember { Animatable(if (previewCompleted) 1f else 0f) }
    val wordmarkAlpha = remember { Animatable(if (previewCompleted) 1f else 0f) }
    val wordmarkOffsetY = remember { Animatable(if (previewCompleted) 0f else 16f) }
    val loadingProgress = remember { Animatable(if (previewCompleted) 0.78f else 0f) }

    LaunchedEffect(previewCompleted) {
        if (previewCompleted) return@LaunchedEffect

        launch {
            loadingProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = autoDismissMillis.toInt(), easing = LinearEasing),
            )
        }
        launch {
            badgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }

        delay(120)
        archProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        )
        checkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        )
        launch {
            wordmarkAlpha.animateTo(1f, tween(320))
        }
        launch {
            wordmarkOffsetY.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
        }

        delay((autoDismissMillis - 960L).coerceAtLeast(350L))
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                coroutineScope.launch { onFinished() }
            },
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier
                    .size(92.dp)
                    .scale(badgeScale.value),
                shape = RoundedCornerShape(22.dp),
                color = ForestGreen,
            ) {
                AnimatedStayEaseMark(
                    archProgress = archProgress.value,
                    checkProgress = checkProgress.value,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier.graphicsLayer {
                    alpha = wordmarkAlpha.value
                    translationY = wordmarkOffsetY.value
                },
            ) {
                StayEaseWordmark(
                    fontSize = 32.sp,
                    onDarkSurface = false,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Simple room booking in Cambodia",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.alpha(wordmarkAlpha.value),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(SoftSage),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(loadingProgress.value.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(ForestGreen),
                )
            }
        }
    }
}

@Composable
private fun AnimatedStayEaseMark(
    archProgress: Float,
    checkProgress: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 512f
        val sy = size.height / 512f

        drawRoundRect(
            color = ForestGreen,
            cornerRadius = CornerRadius(116f * sx, 116f * sy),
        )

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
                color = WarmOrange,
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
