@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.taskchain.core.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Default minimum container width before adaptive rows stack vertically. */
internal val ADAPTIVE_ROW_MIN_WIDTH: Dp = 360.dp

/** Default maximum font scale before adaptive rows stack vertically. */
internal const val ADAPTIVE_ROW_MAX_FONT_SCALE: Float = 1.2f

/** Minimum container width before compact toggle rows stack label above switch. */
internal val ADAPTIVE_SWITCH_MIN_WIDTH: Dp = 300.dp

/** Maximum font scale before compact toggle rows stack label above switch. */
internal const val ADAPTIVE_SWITCH_MAX_FONT_SCALE: Float = 1.4f

/**
 * Decides whether a horizontal label/control or multi-field row should reflow into a vertical stack.
 * Inputs: `maxWidth` — available container width; `fontScale` — effective text scale; thresholds — optional breakpoints.
 */
internal fun shouldStackAdaptiveRow(
    maxWidth: Dp,
    fontScale: Float,
    minWideWidth: Dp = ADAPTIVE_ROW_MIN_WIDTH,
    maxRowFontScale: Float = ADAPTIVE_ROW_MAX_FONT_SCALE,
): Boolean = maxWidth < minWideWidth || fontScale >= maxRowFontScale

/**
 * Keeps a focused text field scrolled into view both when focus arrives and as the IME resizes the window.
 * Dependencies: Compose `BringIntoViewRequester`, `WindowInsets.ime`, and `LocalDensity`.
 */
@Composable
internal fun Modifier.bringIntoViewOnFocus(): Modifier {
    val requester = remember { BringIntoViewRequester() }
    var isFocused by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val imeBottom = WindowInsets.ime.getBottom(density)
    LaunchedEffect(isFocused, imeBottom) {
        if (isFocused) requester.bringIntoView()
    }
    return this
        .bringIntoViewRequester(requester)
        .onFocusEvent { isFocused = it.isFocused }
}
