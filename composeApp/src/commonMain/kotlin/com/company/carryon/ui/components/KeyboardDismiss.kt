package com.company.carryon.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager

/**
 * Hides the soft keyboard when the user taps empty space or starts scrolling.
 *
 * The iOS number/phone pad has no Done or return key, so without this the
 * keyboard can't be closed after typing a phone number. Apply it to the screen's
 * scroll container, BEFORE `verticalScroll(...)`, so it receives the child's
 * scroll events:
 *
 * ```
 * Modifier.dismissKeyboardOnTapOrScroll().verticalScroll(rememberScrollState())
 * ```
 */
fun Modifier.dismissKeyboardOnTapOrScroll(): Modifier = composed {
    val focusManager = LocalFocusManager.current
    val connection = remember(focusManager) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Only react to the user's finger, not to programmatic or fling scrolling.
                if (source == NestedScrollSource.UserInput && available.y != 0f) {
                    focusManager.clearFocus()
                }
                return Offset.Zero
            }
        }
    }
    this
        .nestedScroll(connection)
        .pointerInput(focusManager) { detectTapGestures { focusManager.clearFocus() } }
}
