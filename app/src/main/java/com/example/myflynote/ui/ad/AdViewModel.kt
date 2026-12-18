package com.example.myflynote.ui.ad

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.myflynote.data.SimulatedAppOpenAd
import com.example.myflynote.utils.FlyNoteNetwork
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

internal enum class AdPreparationResult {
    READY,
    SKIPPED
}

internal data class AdUiState(
    val preparationResult: AdPreparationResult? = null,
    val showDetailsDialog: Boolean = false
)

internal class AdViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val adSource = SimulatedAppOpenAd(SimulatedAppOpenAd.Scenario.READY)
    private val network = FlyNoteNetwork(application)
    private var prepareJob: Job? = null

    private val _uiState = MutableStateFlow(
        AdUiState(
            showDetailsDialog = savedStateHandle.get<Boolean>(KEY_SHOW_DETAILS_DIALOG) ?: false
        )
    )
    val uiState: StateFlow<AdUiState> = _uiState.asStateFlow()

    fun prepareAd(isSplashFinished: StateFlow<Boolean>) {
        if (prepareJob?.isActive == true || _uiState.value.preparationResult != null) return

        prepareJob = viewModelScope.launch {
            val now = SystemClock.elapsedRealtime()
            val deadline = savedStateHandle.get<Long>(KEY_AD_DEADLINE) ?: (now + AD_TIMEOUT_MS)
            savedStateHandle[KEY_AD_DEADLINE] = deadline
            val remaining = (deadline - now).coerceIn(0L, AD_TIMEOUT_MS)

            val ready = withTimeoutOrNull(remaining.milliseconds) {
                val adResult = flow {
                    val loaded = adSource.load()
                    if (loaded) isSplashFinished.first { it }
                    emit(loaded)
                }
                val internetLost = network.validatedInternetChanges().filter { hasInternet ->
                    !hasInternet
                }
                merge(adResult, internetLost).first()
            } == true

            isSplashFinished.first { it }
            val canShowAd =
                ready && SystemClock.elapsedRealtime() < deadline && network.hasValidatedInternet()
            savedStateHandle.remove<Long>(KEY_AD_DEADLINE)
            _uiState.value = _uiState.value.copy(
                preparationResult = if (canShowAd) AdPreparationResult.READY else AdPreparationResult.SKIPPED
            )
        }
    }

    fun consumePreparationResult() {
        if (_uiState.value.preparationResult != null) {
            _uiState.value = _uiState.value.copy(preparationResult = null)
        }
    }

    fun openDetailsDialog() {
        if (!_uiState.value.showDetailsDialog) {
            savedStateHandle[KEY_SHOW_DETAILS_DIALOG] = true
            _uiState.value = _uiState.value.copy(showDetailsDialog = true)
        }
    }

    fun closeDetailsDialog() {
        if (_uiState.value.showDetailsDialog) {
            savedStateHandle[KEY_SHOW_DETAILS_DIALOG] = false
            _uiState.value = _uiState.value.copy(showDetailsDialog = false)
        }
    }

    private companion object {
        const val KEY_AD_DEADLINE = "startupAdDeadline"
        const val KEY_SHOW_DETAILS_DIALOG = "adShowDetailsDialog"
        const val AD_TIMEOUT_MS = 3_000L
    }
}
