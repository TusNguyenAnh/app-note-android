package com.example.myflynote.ui.splash

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration.Companion.milliseconds

internal class SplashViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(restoreOrNow())
    val uiState: StateFlow<Long> = _uiState.asStateFlow()

    val splashStartedAtMillis: Long
        get() = _uiState.value

    // Ghi nhận mốc thời gian đúng lúc màn hình Splash hiển thị (chỉ ghi 1 lần cho mỗi phiên).
    fun onSplashShown() {
        if (savedStateHandle.contains(KEY_SPLASH_START)) return
        val now = SystemClock.elapsedRealtime()
        savedStateHandle[KEY_SPLASH_START] = now
        _uiState.value = now
    }

    // Thời gian (ms) đã trôi qua tính từ lúc màn hình Splash hiển thị (bắt đầu từ 0L).
    fun elapsedSinceShownMillis(): Long =
        (SystemClock.elapsedRealtime() - splashStartedAtMillis).coerceAtLeast(0L)

    private fun restoreOrNow(): Long {
        val now = SystemClock.elapsedRealtime()
        return savedStateHandle.get<Long>(KEY_SPLASH_START)?.coerceAtMost(now) ?: now
    }

    private suspend fun waitForMinimumSplash() {
        val elapsed = elapsedSinceShownMillis()
        val remaining = (MIN_SPLASH_DURATION_MS - elapsed).coerceIn(0L, MIN_SPLASH_DURATION_MS)
        delay(remaining.milliseconds)
    }

    private companion object {
        const val KEY_SPLASH_START = "startupSplashStart"
        const val MIN_SPLASH_DURATION_MS = SPLASH_PROGRESS_DURATION_MS + 200L
    }
}
internal const val SPLASH_PROGRESS_DURATION_MS = 2_000L

