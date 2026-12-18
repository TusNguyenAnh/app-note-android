package com.example.myflynote.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
internal sealed interface FlyNoteRoute {
    @Serializable
    data object Splash : FlyNoteRoute

    @Serializable
    data object Introduction : FlyNoteRoute

    @Serializable
    data object TrialTransition : FlyNoteRoute

    @Serializable
    data object Paywall : FlyNoteRoute

    @Serializable
    data object AppOpenAd : FlyNoteRoute

    @Serializable
    data object Home : FlyNoteRoute
}
