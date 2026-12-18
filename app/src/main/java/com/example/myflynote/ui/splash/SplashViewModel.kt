package com.example.myflynote.ui.splash

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.myflynote.ui.navigation.SPLASH_PROGRESS_DURATION_MS
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration.Companion.milliseconds

internal class SplashViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    val splashStartedAtMillis = SystemClock.elapsedRealtime().let { now ->
        savedStateHandle.get<Long>(KEY_SPLASH_START)?.coerceAtMost(now) ?: now
    }

    private val _uiState = MutableStateFlow(splashStartedAtMillis)
    val uiState: StateFlow<Long> = _uiState.asStateFlow()

    private suspend fun waitForMinimumSplash() {
        val elapsed = SystemClock.elapsedRealtime() - splashStartedAtMillis
        val remaining = (MIN_SPLASH_DURATION_MS - elapsed).coerceIn(0L, MIN_SPLASH_DURATION_MS)
        delay(remaining.milliseconds)
    }

    private companion object {
        const val KEY_SPLASH_START = "startupSplashStart"
        const val MIN_SPLASH_DURATION_MS = SPLASH_PROGRESS_DURATION_MS + 200L
    }
}
