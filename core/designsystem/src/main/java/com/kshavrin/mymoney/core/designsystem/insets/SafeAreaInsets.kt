package com.kshavrin.mymoney.core.designsystem.insets

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable

/**
 * The single source of window insets for every surface. MainActivity draws edge-to-edge, so the
 * status bar, the navigation bar (bottom in portrait, left or right in landscape with 3-button
 * navigation), the display cutout and the soft keyboard all overlap the app window; each surface
 * keeps its controls out of them through one of these values.
 */
object SafeAreaInsets {
    /** Scaffold `contentWindowInsets` and full-screen surfaces that are not inside a Scaffold. */
    val screen: WindowInsets
        @Composable get() = WindowInsets.safeDrawing

    /** Top app bars: they draw behind the status bar but keep their content clear of it. */
    val topBar: WindowInsets
        @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)

    /** Bottom bars and the end of scrolling content: they stop at the navigation bar. */
    val bottomBar: WindowInsets
        @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)

    /** A side drawer touches the top, the bottom and its own edge of the window. */
    @Composable
    fun drawer(atStart: Boolean): WindowInsets =
        WindowInsets.safeDrawing.only(
            WindowInsetsSides.Vertical + if (atStart) WindowInsetsSides.Start else WindowInsetsSides.End,
        )
}
