package com.example.myflynote.ui.navigation

import android.app.Application
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.myflynote.data.FlyNoteStore
import com.example.myflynote.model.StartupCase
import com.example.myflynote.utils.FlyNoteNetwork
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

internal class FlyNoteViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    init {

    }

    private val store = FlyNoteStore(application)
    private val network = FlyNoteNetwork(application)
    private val sessionId: String = savedStateHandle[KEY_SESSION_ID] ?: UUID.randomUUID().toString()
    private val _isSplashFinished = MutableStateFlow(false)
    val isSplashFinished: StateFlow<Boolean> = _isSplashFinished.asStateFlow()
    private val _uiState = MutableStateFlow(restoreState())
    val uiState: StateFlow<StartupUiState> = _uiState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val homeBannerVisible = uiState
        .map { state ->
            state.step == StartupStep.HOME &&
                    (state.startupCase == StartupCase.FIRST_OPEN || state.startupCase == StartupCase.RETURNING_ONLINE)
        }
        .distinctUntilChanged()
        .flatMapLatest { eligible ->
            if (eligible) network.validatedInternetChanges() else flowOf(false)
        }

    init {
        savedStateHandle[KEY_SESSION_ID] = sessionId
        if (uiState.value.startupCase == null) {
            viewModelScope.launch {
                val startupCase = try {
                    store.resolve(sessionId, network.hasValidatedInternet())
                } catch (error: IOException) {
                    Log.w(TAG, "Could not record the FlyNote launch", error)
                    StartupCase.DIRECT_HOME
                }
                val nextState = StartupUiState(startupCase, firstStepFor(startupCase))
                if (startupCase == StartupCase.RETURNING_ONLINE) {
                    saveState(nextState)
                } else {
                    _isSplashFinished.first { it }
                    saveState(nextState)
                    savedStateHandle.remove<Long>(KEY_SPLASH_START)
                }
            }
        } else if (uiState.value.step == StartupStep.TRIAL_TRANSITION) {
            finishTrialTransitionAfterDelay()
        }
    }

    fun onSplashFinished() {
        _isSplashFinished.value = true
    }

    fun onAdPrepared(canShowAd: Boolean) {
        val nextStep = if (canShowAd) StartupStep.APP_OPEN_AD else StartupStep.HOME
        moveTo(StartupStep.PREPARING_AD, nextStep)
    }

    fun moveTo(from: StartupStep, to: StartupStep) {
        val state = uiState.value
        if (state.step != from) return
        val allowed = when (from) {
            StartupStep.INTRODUCTION -> to == StartupStep.TRIAL_TRANSITION
            StartupStep.TRIAL_TRANSITION -> to == StartupStep.PAYWALL
            StartupStep.PAYWALL, StartupStep.APP_OPEN_AD -> to == StartupStep.HOME
            StartupStep.PREPARING_AD -> to == StartupStep.APP_OPEN_AD || to == StartupStep.HOME
            StartupStep.SPLASH, StartupStep.HOME -> false
        }
        if (!allowed) return

        saveState(state.copy(step = to, dialog = null))
        if (from == StartupStep.PREPARING_AD) {
            savedStateHandle.remove<Long>(KEY_SPLASH_START)
        }
        if (to == StartupStep.TRIAL_TRANSITION) {
            finishTrialTransitionAfterDelay()
        }
    }

    fun openDialog(onStep: StartupStep, dialog: String) {
        val state = uiState.value
        //khong co dialog nao mo thi mac dinh state.dialog = null
        if (state.step == onStep && state.dialog == null) {
            saveState(state.copy(dialog = dialog))
        }
    }

    fun closeDialog() {
        val state = uiState.value
        if (state.dialog != null) saveState(state.copy(dialog = null))
    }

    private fun finishTrialTransitionAfterDelay() {
        val now = SystemClock.elapsedRealtime()
        val deadline = savedStateHandle.get<Long>(KEY_TRIAL_DEADLINE) ?: (now + TRIAL_DURATION_MS)
        savedStateHandle[KEY_TRIAL_DEADLINE] = deadline
        viewModelScope.launch {
            delay(
                (deadline - SystemClock.elapsedRealtime()).coerceIn(
                    0L,
                    TRIAL_DURATION_MS
                ).milliseconds
            )
            moveTo(StartupStep.TRIAL_TRANSITION, StartupStep.PAYWALL)
            savedStateHandle.remove<Long>(KEY_TRIAL_DEADLINE)
        }
    }

    private fun restoreState(): StartupUiState {
        val saved = savedStateHandle.get<Bundle>(KEY_UI_STATE) ?: return StartupUiState()
        val startupCase = StartupCase.entries.firstOrNull { it.name == saved.getString(KEY_CASE) }
            ?: return StartupUiState()
        val step = StartupStep.entries.firstOrNull { it.name == saved.getString(KEY_STEP) }
            ?: firstStepFor(startupCase)
        return StartupUiState(
            startupCase = startupCase,
            step = step,
            dialog = saved.getString(KEY_DIALOG)
        )
    }

    private fun saveState(newState: StartupUiState) {
        savedStateHandle[KEY_UI_STATE] = Bundle().apply {
            putString(KEY_CASE, newState.startupCase?.name)
            putString(KEY_STEP, newState.step.name)
            putString(KEY_DIALOG, newState.dialog)
        }
        _uiState.value = newState
    }

    private fun firstStepFor(startupCase: StartupCase): StartupStep = when (startupCase) {
        StartupCase.FIRST_OPEN -> StartupStep.INTRODUCTION
        StartupCase.RETURNING_ONLINE -> StartupStep.PREPARING_AD
        StartupCase.DIRECT_HOME -> StartupStep.HOME
    }

    private companion object {
        const val TAG = "FlyNoteStartup"
        const val KEY_SESSION_ID = "startupSessionId"
        const val KEY_UI_STATE = "startupUiState"
        const val KEY_CASE = "case"
        const val KEY_STEP = "step"
        const val KEY_DIALOG = "dialog"
        const val KEY_SPLASH_START = "startupSplashStart"
        const val KEY_TRIAL_DEADLINE = "startupTrialDeadline"
        const val TRIAL_DURATION_MS = 1_000L
    }
}
