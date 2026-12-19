package com.example.weatherforecast.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

// Motion tokens shared by every animation in the app.
// Strong ease-out (cubic-bezier(0.23, 1, 0.32, 1)): starts fast, settles softly.
val EaseOut: Easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

// Strong ease-in-out (cubic-bezier(0.77, 0, 0.175, 1)): for movement on screen.
val EaseInOut: Easing = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)

// Button press feedback: 100-160ms, nothing slower.
const val PRESS_FEEDBACK_MS = 120

// Whole-screen transitions (theme fade, search and content swaps) stay under 300ms.
const val THEME_FADE_MS = 300
const val SCREEN_FADE_MS = 240

// Ambient loops.
const val SPIN_MS = 900
const val LOADING_PULSE_MS = 900
const val RADAR_FRAME_MS = 700L

// A pressable element dips a few percent while held, so the press is felt at once.
@Composable
fun Modifier.pressScale(interactionSource: InteractionSource, pressedScale: Float = 0.94f): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = tween(durationMillis = PRESS_FEEDBACK_MS, easing = EaseOut),
        label = "pressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
