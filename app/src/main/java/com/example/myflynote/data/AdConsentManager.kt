package com.example.myflynote.data

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

internal object AdConsentManager {
    private const val TAG = "AdConsentManager"

    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val isMobileAdsInitializeCalled = AtomicBoolean(false)

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isMobileAdsInitialized = MutableStateFlow(false)
    val isMobileAdsInitialized: StateFlow<Boolean> = _isMobileAdsInitialized.asStateFlow()

    private val _isPrivacyOptionsRequired = MutableStateFlow(false)
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    fun gatherConsentAndInitialize(
        activity: Activity,
        onComplete: ((FormError?) -> Unit)? = null
    ) {
        val appContext = activity.applicationContext
        val consentInformation = UserMessagingPlatform.getConsentInformation(appContext)
        updateConsentState(consentInformation)

        if (consentInformation.canRequestAds()) {
            initializeMobileAdsOnce(appContext)
        }

        val params = ConsentRequestParameters.Builder().build()
        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                if (activity.isFinishing || activity.isDestroyed) {
                    onComplete?.invoke(null)
                    return@requestConsentInfoUpdate
                }
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) {
                        Log.w(
                            TAG,
                            "Consent form error (${formError.errorCode}): ${formError.message}"
                        )
                    }
                    updateConsentState(consentInformation)
                    if (consentInformation.canRequestAds()) {
                        initializeMobileAdsOnce(appContext)
                    }
                    onComplete?.invoke(formError)
                }
            },
            { requestError ->
                Log.w(
                    TAG,
                    "Consent info update error (${requestError.errorCode}): ${requestError.message}"
                )
                updateConsentState(consentInformation)
                if (consentInformation.canRequestAds()) {
                    initializeMobileAdsOnce(appContext)
                }
                onComplete?.invoke(requestError)
            }
        )
    }

    fun showPrivacyOptionsForm(
        activity: Activity,
        onDismissed: (FormError?) -> Unit = {}
    ) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            if (formError != null) {
                Log.w(TAG, "Privacy options error (${formError.errorCode}): ${formError.message}")
            }
            val consentInformation =
                UserMessagingPlatform.getConsentInformation(activity.applicationContext)
            updateConsentState(consentInformation)
            onDismissed(formError)
        }
    }

    private fun updateConsentState(consentInformation: ConsentInformation) {
        _canRequestAds.value = consentInformation.canRequestAds()
        _isPrivacyOptionsRequired.value =
            consentInformation.privacyOptionsRequirementStatus ==
                    ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }

    private fun initializeMobileAdsOnce(appContext: Context) {
        if (isMobileAdsInitializeCalled.getAndSet(true)) return
        backgroundScope.launch {
            MobileAds.initialize(appContext) {
                _isMobileAdsInitialized.value = true
            }
        }
    }
}
