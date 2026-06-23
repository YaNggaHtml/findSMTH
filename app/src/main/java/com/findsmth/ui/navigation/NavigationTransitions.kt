package com.findsmth.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith

private const val NAV_MS = 280
private const val TAB_MS = 240

private val navEasing = FastOutSlowInEasing

fun AnimatedContentTransitionScope<*>.pushEnter(): EnterTransition =
    slideInHorizontally(
        initialOffsetX = { fullWidth -> fullWidth },
        animationSpec = tween(NAV_MS, easing = navEasing)
    ) + fadeIn(tween(NAV_MS, easing = navEasing))

fun AnimatedContentTransitionScope<*>.pushExit(): ExitTransition =
    slideOutHorizontally(
        targetOffsetX = { fullWidth -> -fullWidth / 4 },
        animationSpec = tween(NAV_MS, easing = navEasing)
    ) + fadeOut(tween(NAV_MS / 2, easing = navEasing))

fun AnimatedContentTransitionScope<*>.popEnter(): EnterTransition =
    slideInHorizontally(
        initialOffsetX = { fullWidth -> -fullWidth / 4 },
        animationSpec = tween(NAV_MS, easing = navEasing)
    ) + fadeIn(tween(NAV_MS, easing = navEasing))

fun AnimatedContentTransitionScope<*>.popExit(): ExitTransition =
    slideOutHorizontally(
        targetOffsetX = { fullWidth -> fullWidth },
        animationSpec = tween(NAV_MS, easing = navEasing)
    ) + fadeOut(tween(NAV_MS / 2, easing = navEasing))

fun tabTransition(forward: Boolean): ContentTransform {
    val offset = if (forward) 1 else -1
    return (
        fadeIn(tween(TAB_MS, easing = navEasing)) +
            slideInHorizontally(
                animationSpec = tween(TAB_MS, easing = navEasing)
            ) { fullWidth -> fullWidth / 6 * offset }
        ) togetherWith (
        fadeOut(tween(TAB_MS / 2, easing = navEasing)) +
            slideOutHorizontally(
                animationSpec = tween(TAB_MS, easing = navEasing)
            ) { fullWidth -> -fullWidth / 6 * offset }
        )
}
