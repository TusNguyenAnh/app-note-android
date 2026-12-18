package com.example.myflynote.ui.paywall

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class PaywallDialog {
    PAYMENT,
    LEGAL
}

internal data class PaywallUiState(
    val trialEnabled: Boolean = true,
    val dialog: PaywallDialog? = null
)

internal class PaywallViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreState())
    val uiState: StateFlow<PaywallUiState> = _uiState.asStateFlow()

    fun setTrialEnabled(enabled: Boolean) {
        val state = _uiState.value
        if (state.dialog == null) {
            saveState(state.copy(trialEnabled = enabled))
        }
    }

    fun openDialog(dialog: PaywallDialog) {
        val state = _uiState.value
        if (state.dialog == null) {
            saveState(state.copy(dialog = dialog))
        }
    }

    fun closeDialog() {
        val state = _uiState.value
        if (state.dialog != null) {
            saveState(state.copy(dialog = null))
        }
    }

    private fun restoreState(): PaywallUiState {
        val trialEnabled = savedStateHandle.get<Boolean>(KEY_TRIAL_ENABLED) ?: true
        val dialogName = savedStateHandle.get<String>(KEY_DIALOG)
        val dialog = PaywallDialog.entries.firstOrNull { it.name == dialogName }
        return PaywallUiState(
            trialEnabled = trialEnabled,
            dialog = dialog
        )
    }

    private fun saveState(newState: PaywallUiState) {
        savedStateHandle[KEY_TRIAL_ENABLED] = newState.trialEnabled
        savedStateHandle[KEY_DIALOG] = newState.dialog?.name
        _uiState.value = newState
    }

    private companion object {
        const val KEY_TRIAL_ENABLED = "paywallTrialEnabled"
        const val KEY_DIALOG = "paywallDialog"
    }
}
