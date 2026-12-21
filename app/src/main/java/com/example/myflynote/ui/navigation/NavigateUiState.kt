package com.example.myflynote.ui.navigation

import com.example.myflynote.model.StartupCase

internal enum class StartupStep {
    SPLASH,
    INTRODUCTION,
    TRIAL_TRANSITION,
    PAYWALL,
    PREPARING_AD,
    APP_OPEN_AD,
    HOME
}

internal data class StartupUiState(
    val startupCase: StartupCase? = null,
    val step: StartupStep = StartupStep.SPLASH,
    val dialog: String? = null
)
