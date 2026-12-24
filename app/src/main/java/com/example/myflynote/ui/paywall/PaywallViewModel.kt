package com.example.myflynote.ui.paywall

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myflynote.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class PaywallDialog {
    PAYMENT,
    LEGAL
}

internal data class PaywallUiState(
    val trialEnabled: Boolean = true,
    val isOpeningGooglePlay: Boolean = false,
    val dialog: PaywallDialog? = null,
    val pendingLegalUrl: String? = null
) {
    val showPaymentDialog: Boolean
        get() = dialog == PaywallDialog.PAYMENT

    val showLegalSheet: Boolean
        get() = dialog == PaywallDialog.LEGAL

    val isPurchaseBusy: Boolean
        get() = isOpeningGooglePlay || showPaymentDialog

    val canClosePaywall: Boolean
        get() = dialog == null && !isOpeningGooglePlay

    @get:StringRes
    val paymentSummaryRes: Int
        get() = if (trialEnabled) R.string.payment_trial_summary else R.string.payment_weekly_summary
}

internal class PaywallViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreState())
    val uiState: StateFlow<PaywallUiState> = _uiState.asStateFlow()

    private var openPaymentJob: Job? = null

    fun setTrialEnabled(enabled: Boolean) {
        val state = _uiState.value
        if (state.canClosePaywall) {
            saveState(state.copy(trialEnabled = enabled))
        }
    }

    fun onPurchaseClick() {
        val state = _uiState.value
        if (!state.canClosePaywall) return

        saveState(state.copy(isOpeningGooglePlay = true))
        openPaymentJob?.cancel()
        openPaymentJob = viewModelScope.launch {
            delay(OPEN_GOOGLE_PLAY_DELAY_MS)
            val current = _uiState.value
            if (current.isOpeningGooglePlay) {
                saveState(
                    current.copy(
                        isOpeningGooglePlay = false,
                        dialog = PaywallDialog.PAYMENT
                    )
                )
            }
        }
    }

    fun onLegalClick() {
        openDialog(PaywallDialog.LEGAL)
    }

    fun closeDialog() {
        openPaymentJob?.cancel()
        openPaymentJob = null
        val state = _uiState.value
        if (state.dialog != null || state.isOpeningGooglePlay) {
            saveState(
                state.copy(
                    isOpeningGooglePlay = false,
                    dialog = null
                )
            )
        }
    }

    fun onLegalLinkClick() {
        _uiState.value = _uiState.value.copy(pendingLegalUrl = LEGAL_POLICY_URL)
    }

    fun consumeLegalUrl() {
        if (_uiState.value.pendingLegalUrl != null) {
            _uiState.value = _uiState.value.copy(pendingLegalUrl = null)
        }
    }

    private fun openDialog(dialog: PaywallDialog) {
        val state = _uiState.value
        if (state.canClosePaywall) {
            saveState(state.copy(dialog = dialog))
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
        const val OPEN_GOOGLE_PLAY_DELAY_MS = 1_200L
        const val LEGAL_POLICY_URL = "https://policy.ecomobile.vn/terms-conditions/flynote"
    }
}
