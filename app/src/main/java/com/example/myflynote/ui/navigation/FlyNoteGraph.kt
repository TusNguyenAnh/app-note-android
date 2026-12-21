package com.example.myflynote.ui.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (state.step.shouldHideNavigationBar()) {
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
            IntroductionScreen(
                onStart = {
                    flyNoteViewModel.moveTo(StartupStep.INTRODUCTION, StartupStep.TRIAL_TRANSITION)
                }
            )
        }

        composable<FlyNoteRoute.TrialTransition> {
            TrialTransitionScreen()
        }

        composable<FlyNoteRoute.Paywall> {
            val paywallViewModel: PaywallViewModel = viewModel()
            val paywallState by paywallViewModel.uiState.collectAsStateWithLifecycle()

            BackHandler(enabled = paywallState.dialog == null) {
                if (paywallViewModel.uiState.value.dialog == null) {
                    flyNoteViewModel.moveTo(StartupStep.PAYWALL, StartupStep.HOME)
                }
            }
            PaywallScreen(
                trialEnabled = paywallState.trialEnabled,
                dialog = paywallState.dialog,
                onTrialChange = paywallViewModel::setTrialEnabled,
                onOpenDialog = paywallViewModel::openDialog,
                onCloseDialog = paywallViewModel::closeDialog,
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

private fun StartupStep.shouldHideNavigationBar(): Boolean = when (this) {
    StartupStep.SPLASH,
    StartupStep.PREPARING_AD,
    StartupStep.INTRODUCTION,
    StartupStep.TRIAL_TRANSITION,
    StartupStep.APP_OPEN_AD -> true

    StartupStep.PAYWALL,
    StartupStep.HOME -> false
}

private fun StartupStep.toRoute(): FlyNoteRoute = when (this) {
    StartupStep.SPLASH, StartupStep.PREPARING_AD -> FlyNoteRoute.Splash
    StartupStep.INTRODUCTION -> FlyNoteRoute.Introduction
    StartupStep.TRIAL_TRANSITION -> FlyNoteRoute.TrialTransition
    StartupStep.PAYWALL -> FlyNoteRoute.Paywall
    StartupStep.APP_OPEN_AD -> FlyNoteRoute.AppOpenAd
    StartupStep.HOME -> FlyNoteRoute.Home
}
