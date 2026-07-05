package com.voiceagent.feature.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.voiceagent.feature.onboarding.steps.AccessibilityStep
import com.voiceagent.feature.onboarding.steps.LanguageStep
import com.voiceagent.feature.onboarding.steps.ModelsStep
import com.voiceagent.feature.onboarding.steps.PermissionsStep
import com.voiceagent.feature.onboarding.steps.TryItNowStep
import com.voiceagent.feature.onboarding.steps.WelcomeStep

@Composable
public fun OnboardingNavHost(onFinished: () -> Unit) {
    val navController = rememberNavController()
    val viewModel: OnboardingViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = "welcome",
        enterTransition = {
            slideInHorizontally(
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                initialOffsetX = { it },
            ) + fadeIn()
        },
        exitTransition = {
            slideOutHorizontally(
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                targetOffsetX = { -it },
            ) + fadeOut()
        },
        popEnterTransition = {
            slideInHorizontally(
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                initialOffsetX = { -it },
            ) + fadeIn()
        },
        popExitTransition = {
            slideOutHorizontally(
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                targetOffsetX = { it },
            ) + fadeOut()
        },
    ) {
        composable("welcome") {
            WelcomeStep(onNext = { navController.navigate("language") })
        }
        composable("language") {
            LanguageStep(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNext = { navController.navigate("permissions") },
            )
        }
        composable("permissions") {
            PermissionsStep(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNext = { navController.navigate("accessibility") },
            )
        }
        composable("accessibility") {
            AccessibilityStep(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNext = { navController.navigate("models") },
            )
        }
        composable("models") {
            ModelsStep(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNext = { navController.navigate("tryitnow") },
            )
        }
        composable("tryitnow") {
            TryItNowStep(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onFinish = onFinished,
                onGoBackToModels = { navController.popBackStack("models", inclusive = false) },
                onGoBackToAccessibility = { navController.popBackStack("accessibility", inclusive = false) },
            )
        }
    }
}
