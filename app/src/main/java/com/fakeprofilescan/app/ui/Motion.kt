package com.fakeprofilescan.app.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically

object Motion {
    const val Leave = 90        // old screen goes; the new one waits this long, so the two never overlap
    const val Quick = 120       // small state marks
    const val Standard = 220    // state changes, tab switch, bars
    const val Emphasized = 280  // push and pop
    const val Settle = 360      // result arriving, signal bars
    const val Stagger = 50      // between signal bars
    val EaseOut = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)   // entering
    val EaseIn = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)    // leaving
}

/** Tab to tab: peers, so no direction. */
fun fadeThroughIn(): EnterTransition = fadeIn(tween(Motion.Standard, delayMillis = Motion.Leave, easing = Motion.EaseOut))
fun fadeThroughOut(): ExitTransition = fadeOut(tween(Motion.Leave, easing = Motion.EaseIn))

fun AnimatedContentTransitionScope<*>.pushIn(): EnterTransition =
    slideIntoContainer(SlideDirection.Start, tween(Motion.Emphasized, easing = Motion.EaseOut)) { it / 8 } +
        fadeIn(tween(Motion.Emphasized, Motion.Leave, Motion.EaseOut))

fun AnimatedContentTransitionScope<*>.popIn(): EnterTransition =
    slideIntoContainer(SlideDirection.End, tween(Motion.Emphasized, easing = Motion.EaseOut)) { it / 8 } +
        fadeIn(tween(Motion.Emphasized, Motion.Leave, Motion.EaseOut))

/** Form to Result: the note is set down. */
fun arriveIn(): EnterTransition =
    slideInVertically(tween(Motion.Settle, easing = Motion.EaseOut)) { it / 16 } +
        fadeIn(tween(Motion.Settle, Motion.Leave, Motion.EaseOut))
