package com.example.myflynote.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myflynote.R
import com.example.myflynote.ui.theme.FlyNoteBadgeTitle
import com.example.myflynote.ui.theme.FlyNoteBlue
import com.example.myflynote.ui.theme.FlyNoteStarGold
import com.example.myflynote.ui.theme.FlyNoteTheme
import com.example.myflynote.ui.theme.TrialBottomRightGlow
import com.example.myflynote.ui.theme.TrialThumbOff
import com.example.myflynote.ui.theme.TrialThumbOn
import com.example.myflynote.ui.theme.TrialTopLeftGlow
import com.example.myflynote.ui.theme.TrialTrackOff
import com.example.myflynote.ui.theme.TrialTrackOn
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
internal fun TrialTransitionScreen(
    onFinished: () -> Unit = {},
    previewSwitchProgress: Float? = null
) {
    var showSwitch by remember { mutableStateOf(previewSwitchProgress != null) }
    val switchProgress = remember { Animatable(previewSwitchProgress ?: 0f) }

    LaunchedEffect(previewSwitchProgress) {
        if (previewSwitchProgress != null) {
            showSwitch = true
            switchProgress.snapTo(previewSwitchProgress)
            return@LaunchedEffect
        }
        delay(450L)
        showSwitch = true
        delay(560L)
        switchProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1_100, easing = FastOutSlowInEasing)
        )
        delay(900L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .drawBehind {
                val glowRadius = size.minDimension * 0.9f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(TrialTopLeftGlow, Color.Transparent),
                        center = Offset(0f, size.height * 0.25f),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(0f, size.height * 0.25f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(TrialBottomRightGlow, Color.Transparent),
                        center = Offset(size.width, size.height * 0.65f),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(size.width, size.height * 0.65f)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = showSwitch,
            transitionSpec = {
                fadeIn(
                    animationSpec = tween(
                        durationMillis = 420,
                        delayMillis = 120,
                        easing = FastOutSlowInEasing
                    )
                ) togetherWith fadeOut(
                    animationSpec = tween(
                        durationMillis = 280,
                        easing = FastOutSlowInEasing
                    )
                ) using SizeTransform(clip = false)
            },
            label = "trial_transition_phase"
        ) { isSwitchVisible ->
            if (!isSwitchVisible) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(38.dp),
                        color = FlyNoteBlue,
                        strokeWidth = 3.5.dp,
                        strokeCap = StrokeCap.Round
                    )
                }
            } else {
                // Nội dung đã kích hoạt dùng thử
                TrialActivatedContent(progress = switchProgress.value)
            }
        }
    }
}

@Composable
private fun TrialActivatedContent(progress: Float) {
    val titleText = buildAnnotatedString {
        append(stringResource(R.string.trial_transition_prefix))
        append(" ")
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
            append(stringResource(R.string.trial_transition_duration))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // khoi hinh sao lap lanh
        TrialSparkles(
            progress = progress,
            modifier = Modifier
                .width(148.dp)
                .height(34.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        TrialRollingSwitch(progress = progress)

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = titleText,
            color = FlyNoteBadgeTitle,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.trial_transition_activated),
            color = FlyNoteBlue,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TrialRollingSwitch(progress: Float) {
    val trackWidth = 148.dp
    val trackHeight = 68.dp
    val thumbSize = 56.dp
    val horizontalPadding = 6.dp
    val travelDistance = trackWidth - thumbSize - horizontalPadding * 2

    val trackColor = lerp(TrialTrackOff, TrialTrackOn, progress)
    val thumbColor = lerp(TrialThumbOff, TrialThumbOn, progress)
    val displayedNumber = if (progress < 0.5f) "1" else "3"

    Box(
        modifier = Modifier
            .width(trackWidth)
            .height(trackHeight)
            .clip(CircleShape)
            .background(trackColor)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (travelDistance.toPx() * progress).roundToInt(),
                        y = 0
                    )
                }
                .size(thumbSize)
                .graphicsLayer {
                    rotationZ = 360f * progress
                }
                .clip(CircleShape)
                .background(thumbColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayedNumber,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TrialSparkles(
    progress: Float,
    modifier: Modifier = Modifier
) {
    // Visible softly while the thumb rolls across (progress ~0.12..0.92), peaking near the middle.
    val sparkleAlpha = if (progress in 0.12f..0.92f) {
        val normalized = (progress - 0.12f) / 0.80f
        sin(normalized * Math.PI).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    Canvas(modifier = modifier.alpha(sparkleAlpha)) {
        val baseX = size.width * (0.28f + 0.50f * progress)
        val baseY = size.height * 0.55f

        drawFourPointStar(
            center = Offset(baseX - 10.dp.toPx(), baseY + 2.dp.toPx()),
            radius = 10.dp.toPx(),
            color = FlyNoteStarGold
        )
        drawFourPointStar(
            center = Offset(baseX + 12.dp.toPx(), baseY - 2.dp.toPx()),
            radius = 8.dp.toPx(),
            color = FlyNoteStarGold
        )
        drawFourPointStar(
            center = Offset(baseX + 2.dp.toPx(), baseY - 10.dp.toPx()),
            radius = 4.5.dp.toPx(),
            color = Color(0xFFFFC947)
        )
    }
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.24f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y - inner, center.x + radius, center.y)
        quadraticTo(center.x + inner, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y + inner, center.x - radius, center.y)
        quadraticTo(center.x - inner, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}


@Preview(name = "Trial - Start (1)", showBackground = true, showSystemUi = true)
@Composable
private fun TrialTransitionStartPreview() {
    FlyNoteTheme {
        TrialTransitionScreen(previewSwitchProgress = 0f)
    }
}

@Preview(name = "Trial - Rolling", showBackground = true, showSystemUi = true)
@Composable
private fun TrialTransitionRollingPreview() {
    FlyNoteTheme {
        TrialTransitionScreen(previewSwitchProgress = 0.55f)
    }
}

@Preview(name = "Trial - Activated (3)", showBackground = true, showSystemUi = true)
@Composable
private fun TrialTransitionActivatedPreview() {
    FlyNoteTheme {
        TrialTransitionScreen(previewSwitchProgress = 1f)
    }
}
