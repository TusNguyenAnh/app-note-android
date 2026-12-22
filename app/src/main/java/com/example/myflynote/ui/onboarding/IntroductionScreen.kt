package com.example.myflynote.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myflynote.R
import com.example.myflynote.ui.theme.FlyNoteBadgeTitle
import com.example.myflynote.ui.theme.FlyNoteBlue
import com.example.myflynote.ui.theme.FlyNoteIntroBackground
import com.example.myflynote.ui.theme.FlyNoteIntroGlow
import com.example.myflynote.ui.theme.FlyNoteTheme
import kotlinx.coroutines.delay

internal enum class IntroStage {
    WELCOME,
    YEARS_DEVELOPMENT,
    SUMMARY
}

private const val INTRO_WELCOME_DURATION_MS = 2_000L
private const val INTRO_YEARS_DURATION_MS = 1_800L

@Composable
internal fun IntroductionScreen(
    onStart: () -> Unit,
    initialStage: IntroStage = IntroStage.WELCOME
) {
    var stage by rememberSaveable { mutableStateOf(initialStage) }

    LaunchedEffect(stage) {
        when (stage) {
            IntroStage.WELCOME -> {
                delay(INTRO_WELCOME_DURATION_MS)
                stage = IntroStage.YEARS_DEVELOPMENT
            }

            IntroStage.YEARS_DEVELOPMENT -> {
                delay(INTRO_YEARS_DURATION_MS)
                stage = IntroStage.SUMMARY
            }

            IntroStage.SUMMARY -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FlyNoteIntroBackground)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FlyNoteIntroGlow, Color.Transparent),
                        center = center,
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = center
                )
            }
    ) {
        AnimatedContent(
            targetState = stage,
            transitionSpec = {
                if (targetState == IntroStage.SUMMARY) {
                    fadeIn(animationSpec = tween(450)) togetherWith
                            fadeOut(animationSpec = tween(350))
                } else {
                    (fadeIn(animationSpec = tween(450)) +
                            slideInVertically(animationSpec = tween(450)) { it / 6 }) togetherWith
                            fadeOut(animationSpec = tween(350))
                }
            },
            label = "intro_stage_transition"
        ) { currentStage ->
            when (currentStage) {
                IntroStage.WELCOME -> IntroWelcomeSlide()
                IntroStage.YEARS_DEVELOPMENT -> IntroYearsSlide()
                IntroStage.SUMMARY -> IntroSummaryContent(onStart = onStart)
            }
        }
    }
}

@Composable
private fun IntroWelcomeSlide() {
    val brandText = buildAnnotatedString {
        withStyle(
            SpanStyle(
                color = FlyNoteBadgeTitle,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic
            )
        ) {
            append(stringResource(R.string.intro_slide_welcome_brand_first))
        }
        append(" ")
        withStyle(
            SpanStyle(
                color = FlyNoteBlue,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic
            )
        ) {
            append(stringResource(R.string.intro_slide_welcome_brand_second))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.intro_slide_welcome_prefix),
                color = FlyNoteBadgeTitle,
                fontSize = 20.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Text(
                text = brandText,
                fontSize = 40.sp,
                lineHeight = 48.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun IntroYearsSlide() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.intro_slide_years_title),
                color = FlyNoteBadgeTitle,
                fontSize = 28.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.intro_slide_years_subtitle),
                color = FlyNoteBlue,
                fontSize = 18.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "Intro Slide 1 - Welcome", showBackground = true, showSystemUi = true)
@Composable
private fun IntroSlideWelcomePreview() {
    FlyNoteTheme {
        IntroductionScreen(onStart = {}, initialStage = IntroStage.WELCOME)
    }
}

@Preview(name = "Intro Slide 2 - Years", showBackground = true, showSystemUi = true)
@Composable
private fun IntroSlideYearsPreview() {
    FlyNoteTheme {
        IntroductionScreen(onStart = {}, initialStage = IntroStage.YEARS_DEVELOPMENT)
    }
}
