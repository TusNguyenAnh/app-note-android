package com.example.myflynote.ui.navigation

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myflynote.ui.ad.AdPreparationResult
import com.example.myflynote.ui.ad.AdViewModel
import com.example.myflynote.ui.ad.AppOpenAdScreen
import com.example.myflynote.ui.home.HomeAction
import com.example.myflynote.ui.home.HomeScreen
import com.example.myflynote.ui.onboarding.IntroductionScreen
import com.example.myflynote.ui.onboarding.TrialTransitionScreen
import com.example.myflynote.ui.paywall.PaywallScreen
import com.example.myflynote.ui.paywall.PaywallViewModel
import com.example.myflynote.ui.splash.SplashScreen
import com.example.myflynote.ui.splash.SplashViewModel

@SuppressLint("SourceLockedOrientationActivity")
@Composable
internal fun FlyNoteGraph(
    modifier: Modifier = Modifier,
) {
    val navController: NavHostController = rememberNavController()
    val flyNoteViewModel: FlyNoteViewModel = viewModel()
    val adViewModel: AdViewModel = viewModel()
    val state by flyNoteViewModel.uiState.collectAsStateWithLifecycle()
    val adState by adViewModel.uiState.collectAsStateWithLifecycle()
    val targetRoute = state.step.toRoute()
    val view = LocalView.current

    LaunchedEffect(state.step) {
        if (!view.isInEditMode) {
            val activity = view.context as? Activity
            if (activity != null) {
                val controller = WindowCompat.getInsetsController(activity.window, view)
                activity.requestedOrientation = if (state.step in PortraitLockedSteps) {
                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (state.step in HiddenNavBarSteps) {
                    controller.hide(WindowInsetsCompat.Type.navigationBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.navigationBars())
                }
            }
        }
        if (state.step == StartupStep.PREPARING_AD) {
            adViewModel.prepareAd(flyNoteViewModel.isSplashFinished)
        }
    }

    LaunchedEffect(adState.preparationResult) {
        val result = adState.preparationResult ?: return@LaunchedEffect
        flyNoteViewModel.onAdPrepared(canShowAd = result == AdPreparationResult.READY)
        adViewModel.consumePreparationResult()
    }

    LaunchedEffect(targetRoute) {
        if (navController.currentDestination?.hasRoute(targetRoute::class) != true) {
            navController.navigate(targetRoute) {
                navController.currentDestination?.id?.let { currentId ->
                    popUpTo(currentId) { inclusive = true }
                }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = FlyNoteRoute.Splash,
        modifier = modifier,
        enterTransition = { fadeIn(animationSpec = tween(150)) },
        exitTransition = { fadeOut(animationSpec = tween(150)) },
    ) {
        composable<FlyNoteRoute.Splash> {
            BackHandler(enabled = true) {}
            val splashViewModel: SplashViewModel = viewModel()
            val splashStartedAtMillis by splashViewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) {
                splashViewModel.onSplashShown()
            }
            SplashScreen(
                startedAtMillis = splashStartedAtMillis,
                showAdNotice = state.step == StartupStep.PREPARING_AD,
                onFinished = flyNoteViewModel::onSplashFinished
            )
        }

        composable<FlyNoteRoute.Introduction> {
            BackHandler(enabled = true) {}
            IntroductionScreen(
                onStart = {
                    flyNoteViewModel.moveTo(StartupStep.INTRODUCTION, StartupStep.TRIAL_TRANSITION)
                }
            )
        }

        composable<FlyNoteRoute.TrialTransition> {
            BackHandler(enabled = true) {}
            TrialTransitionScreen(
                onFinished = {
                    flyNoteViewModel.moveTo(StartupStep.TRIAL_TRANSITION, StartupStep.PAYWALL)
                }
            )
        }

        composable<FlyNoteRoute.Paywall> {
            val paywallViewModel: PaywallViewModel = viewModel()
            val paywallState by paywallViewModel.uiState.collectAsStateWithLifecycle()
            val uriHandler = LocalUriHandler.current

            LaunchedEffect(paywallState.pendingLegalUrl) {
                val url = paywallState.pendingLegalUrl ?: return@LaunchedEffect
                runCatching { uriHandler.openUri(url) }
                paywallViewModel.consumeLegalUrl()
            }

            BackHandler(enabled = paywallState.canClosePaywall) {
                if (paywallViewModel.uiState.value.canClosePaywall) {
                    flyNoteViewModel.moveTo(StartupStep.PAYWALL, StartupStep.HOME)
                }
            }
            PaywallScreen(
                uiState = paywallState,
                onTrialChange = paywallViewModel::setTrialEnabled,
                onPurchaseClick = paywallViewModel::onPurchaseClick,
                onLegalClick = paywallViewModel::onLegalClick,
                onCloseDialog = paywallViewModel::closeDialog,
                onOpenLegalUrl = paywallViewModel::onLegalLinkClick,
                onClose = { flyNoteViewModel.moveTo(StartupStep.PAYWALL, StartupStep.HOME) }
            )
        }

        composable<FlyNoteRoute.AppOpenAd> {
            BackHandler(enabled = !adState.showDetailsDialog) {
                if (!adViewModel.uiState.value.showDetailsDialog) {
                    flyNoteViewModel.moveTo(StartupStep.APP_OPEN_AD, StartupStep.HOME)
                }
            }
            AppOpenAdScreen(
                showDetailsDialog = adState.showDetailsDialog,
                onOpenDetailsDialog = adViewModel::openDetailsDialog,
                onCloseDetailsDialog = adViewModel::closeDetailsDialog,
                onContinue = {
                    adViewModel.closeDetailsDialog()
                    flyNoteViewModel.moveTo(StartupStep.APP_OPEN_AD, StartupStep.HOME)
                }
            )
        }

        composable<FlyNoteRoute.Home> {
            val showBanner by flyNoteViewModel.homeBannerVisible.collectAsStateWithLifecycle(
                initialValue = false
            )
            val activeAction = HomeAction.entries.firstOrNull { it.name == state.dialog }
            HomeScreen(
                activeAction = activeAction,
                showBanner = showBanner,
                onAction = { flyNoteViewModel.openDialog(StartupStep.HOME, it.name) },
                onCloseDialog = flyNoteViewModel::closeDialog
            )
        }
    }
}

private val PortraitLockedSteps = setOf(
    StartupStep.SPLASH,
    StartupStep.PREPARING_AD,
    StartupStep.INTRODUCTION
)

private val HiddenNavBarSteps = setOf(
    StartupStep.SPLASH,
    StartupStep.PREPARING_AD,
    StartupStep.INTRODUCTION,
    StartupStep.TRIAL_TRANSITION,
    StartupStep.APP_OPEN_AD
)

private fun StartupStep.toRoute(): FlyNoteRoute = when (this) {
    StartupStep.SPLASH, StartupStep.PREPARING_AD -> FlyNoteRoute.Splash
    StartupStep.INTRODUCTION -> FlyNoteRoute.Introduction
    StartupStep.TRIAL_TRANSITION -> FlyNoteRoute.TrialTransition
    StartupStep.PAYWALL -> FlyNoteRoute.Paywall
    StartupStep.APP_OPEN_AD -> FlyNoteRoute.AppOpenAd
    StartupStep.HOME -> FlyNoteRoute.Home
}
