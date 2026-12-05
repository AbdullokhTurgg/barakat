package kg.barakat.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.navigation3.scene.Scene

private const val TOP_LEVEL_KEY = "barakat.topLevel"
private const val DURATION_MS = 280
private const val TAB_DURATION_MS = 180
private const val PARALLAX = 4

val TopLevelEntryMetadata: Map<String, Any> = mapOf(TOP_LEVEL_KEY to true)

fun <T : Any> AnimatedContentTransitionScope<Scene<T>>.pushTransition(): ContentTransform =
    if (isTabSwitch) tabTransition()
    else slideInHorizontally(slideSpec()) { it } togetherWith
        slideOutHorizontally(slideSpec()) { -it / PARALLAX } + fadeOut(slideSpec())

fun <T : Any> AnimatedContentTransitionScope<Scene<T>>.popTransition(): ContentTransform =
    if (isTabSwitch) tabTransition()
    else slideInHorizontally(slideSpec()) { -it / PARALLAX } + fadeIn(slideSpec()) togetherWith
        slideOutHorizontally(slideSpec()) { it }

private val AnimatedContentTransitionScope<out Scene<*>>.isTabSwitch: Boolean
    get() = initialState.isTopLevel && targetState.isTopLevel

private val Scene<*>.isTopLevel: Boolean
    get() = entries.lastOrNull()?.metadata?.get(TOP_LEVEL_KEY) == true

private fun tabTransition(): ContentTransform =
    fadeIn(tween(TAB_DURATION_MS)) togetherWith fadeOut(tween(TAB_DURATION_MS))

private fun <T> slideSpec() = tween<T>(DURATION_MS, easing = FastOutSlowInEasing)
