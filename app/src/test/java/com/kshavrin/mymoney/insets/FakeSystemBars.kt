package com.kshavrin.mymoney.insets

import android.content.Context
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.core.graphics.Insets
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue

/**
 * Deterministic stand-in for the system bars of an edge-to-edge window, independent of the
 * navigation mode of the device that runs the test. Values are in dp.
 */
enum class FakeSystemBars(
    val statusTop: Int,
    val navigationLeft: Int,
    val navigationRight: Int,
    val navigationBottom: Int,
    val cutoutLeft: Int,
) {
    /** Portrait phone with the 3-button navigation bar along the bottom edge. */
    PortraitThreeButton(statusTop = 24, navigationLeft = 0, navigationRight = 0, navigationBottom = 48, cutoutLeft = 0),

    /** Landscape phone: 3-button bar on the right, camera cutout on the left. */
    LandscapeThreeButton(statusTop = 24, navigationLeft = 0, navigationRight = 48, navigationBottom = 0, cutoutLeft = 32),

    /** Landscape phone rotated the other way: 3-button bar on the left. */
    SeascapeThreeButton(statusTop = 24, navigationLeft = 48, navigationRight = 0, navigationBottom = 0, cutoutLeft = 0),

    ;

    fun safeLeft(): Int = maxOf(navigationLeft, cutoutLeft)

    fun toWindowInsets(density: Float): WindowInsetsCompat {
        fun px(dp: Int) = (dp * density).toInt()
        val status = Insets.of(0, px(statusTop), 0, 0)
        val navigation = Insets.of(px(navigationLeft), 0, px(navigationRight), px(navigationBottom))
        val cutout = Insets.of(px(cutoutLeft), 0, 0, 0)
        return WindowInsetsCompat
            .Builder()
            .setInsets(WindowInsetsCompat.Type.statusBars(), status)
            .setVisible(WindowInsetsCompat.Type.statusBars(), true)
            .setInsets(WindowInsetsCompat.Type.navigationBars(), navigation)
            .setVisible(WindowInsetsCompat.Type.navigationBars(), true)
            .setInsets(WindowInsetsCompat.Type.displayCutout(), cutout)
            .setVisible(WindowInsetsCompat.Type.displayCutout(), true)
            .build()
    }
}

/**
 * Sets [content] and then feeds [bars] to the Compose host view the same way the platform does for
 * an edge-to-edge activity, so every `WindowInsets` reader in the content sees the fake bars.
 */
fun ComposeContentTestRule.setContentUnderSystemBars(
    bars: FakeSystemBars,
    content: @Composable () -> Unit,
) {
    var hostView: View? = null
    setContent {
        hostView = LocalView.current
        content()
    }
    val view = checkNotNull(hostView)
    val density = screenDensity()
    runOnIdle {
        view.dispatchApplyWindowInsets(checkNotNull(bars.toWindowInsets(density).toWindowInsets()))
    }
    waitForIdle()
}

/** Asserts that the node lies completely inside the window minus the fake system bars. */
fun SemanticsNodeInteraction.assertInsideSafeArea(
    rule: ComposeContentTestRule,
    bars: FakeSystemBars,
    label: String,
): SemanticsNodeInteraction {
    val density = screenDensity()
    val root = rule.onRoot().fetchSemanticsNode().boundsInRoot
    val safe =
        Rect(
            left = root.left + bars.safeLeft() * density,
            top = root.top + bars.statusTop * density,
            right = root.right - bars.navigationRight * density,
            bottom = root.bottom - bars.navigationBottom * density,
        )
    val bounds = fetchSemanticsNode().boundsInRoot
    val tolerance = 0.5f
    assertTrue(
        "$label at $bounds leaves the safe area $safe under $bars",
        bounds.left >= safe.left - tolerance &&
            bounds.top >= safe.top - tolerance &&
            bounds.right <= safe.right + tolerance &&
            bounds.bottom <= safe.bottom + tolerance,
    )
    return this
}

private fun screenDensity(): Float =
    ApplicationProvider
        .getApplicationContext<Context>()
        .resources
        .displayMetrics
        .density
