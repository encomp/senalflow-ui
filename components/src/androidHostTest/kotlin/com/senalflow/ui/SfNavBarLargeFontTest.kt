package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.senalflow.ui.testing.captureStill
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * encomp/showtrip#82: the bottom bar with four tabs on a 360 dp phone. At any font scale the count grows away from its
 * icon instead of over it, and the labels keep clear of the screen edges and of each other.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class SfNavBarLargeFontTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun bar_badge_fontScale1() = shot("sfNavBar_bar4_badge", scale = 1f, dark = false, badge = 3)
    @Test fun bar_badge_fontScale2() = shot("sfNavBar_bar4_badge_fontScale2", scale = 2f, dark = false, badge = 3)
    @Test fun bar_badge_fontScale2_dark() = shot("sfNavBar_bar4_badge_fontScale2_dark", scale = 2f, dark = true, badge = 3)
    @Test fun bar_badge99_fontScale2() = shot("sfNavBar_bar4_badge99_fontScale2", scale = 2f, dark = false, badge = 120)

    @Test fun badge_stays_off_the_icon() {
        for (scale in listOf(1f, 1.3f, 2f)) for (badge in listOf(3, 120)) {
            set(scale, badge)
            val icon = bounds(NAV_ICON_TAG, 2)
            val pill = bounds(NAV_BADGE_TAG, 0)
            // The pill may only touch the icon's top end corner (its design overlap), never reach across the glyph.
            assertTrue("scale $scale badge $badge: pill $pill covers icon $icon", pill.left >= icon.right - dp(allowed(scale)))
            assertTrue("scale $scale badge $badge: pill $pill below the icon's top half $icon", pill.top <= icon.center.y)
        }
    }

    // Right-to-left: the pill mirrors to the icon's left side and grows away from it, to the start.
    @Test fun badge_stays_off_the_icon_rtl() {
        rtl = true
        for (scale in listOf(1f, 2f)) for (badge in listOf(3, 120)) {
            set(scale, badge)
            val icon = bounds(NAV_ICON_TAG, 2)
            val pill = bounds(NAV_BADGE_TAG, 0)
            assertTrue("rtl scale $scale badge $badge: pill $pill covers icon $icon", pill.right <= icon.left + dp(allowed(scale)))
            assertTrue("rtl scale $scale badge $badge: pill $pill is far from icon $icon", icon.left - pill.right <= dp(OVERLAP_DP))
        }
    }

    @Test fun labels_keep_off_the_edges_and_each_other() {
        for (scale in listOf(1f, 2f)) {
            set(scale, badge = 3)
            val bar = compose.onNodeWithTag(BAR).fetchSemanticsNode().boundsInRoot
            val labels = (0 until 4).map { bounds(NAV_LABEL_TAG, it) }.sortedBy { it.left }
            assertTrue("scale $scale: first label ${labels.first()} hugs the edge of $bar", labels.first().left - bar.left >= dp(EDGE_DP))
            assertTrue("scale $scale: last label ${labels.last()} hugs the edge of $bar", bar.right - labels.last().right >= dp(EDGE_DP))
            labels.zipWithNext().forEach { (a, b) -> assertTrue("scale $scale: labels $a and $b touch", b.left - a.right >= dp(GAP_DP)) }
        }
    }

    // One composition per test (the rule allows one setContent); each case swaps the scale and count in place.
    private val case = mutableStateOf(1f to 3)
    private var placed = false
    private var rtl = false

    private fun set(scale: Float, badge: Int) {
        case.value = scale to badge
        if (!placed) {
            placed = true
            compose.setContent {
                val (s, b) = case.value
                CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) { SfTheme(false) { Bar(s, b) } }
            }
        }
        compose.waitForIdle()
    }

    @Test fun bar_labels_fit_on_one_line_at_font200() {
        set(2f, badge = 3)
        // Trip carries the count, so its text is folded into the tab's description; the other three are read here.
        for (label in listOf("Tablets", "Shows", "Settings")) {
            val results = ArrayList<TextLayoutResult>()
            compose.onNodeWithText(label).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
            val r = results.single()
            assertTrue("$label wraps", r.lineCount == 1)
            assertTrue("$label is cut: ${r.size} vs ${r.multiParagraph.width}", !r.didOverflowWidth)
        }
    }

    // At 100 % the small pill may tuck 4 dp over the icon's corner (the board); once text is scaled up the taller pill would
    // reach down over the glyph's end (seen on the phone at 200 %, #82), so it sits clear of the icon.
    private fun allowed(scale: Float) = if (scale > 1f) 0f else OVERLAP_DP

    private fun bounds(tag: String, index: Int): Rect =
        compose.onAllNodesWithTag(tag, useUnmergedTree = true)[index].fetchSemanticsNode().boundsInRoot

    private fun dp(v: Float) = v * compose.activity.resources.displayMetrics.density

    private fun shot(name: String, scale: Float, dark: Boolean, badge: Int) = captureStill("screenshots/$name.png") {
        SfTheme(dark) { Surface(color = MaterialTheme.colorScheme.background) { Bar(scale, badge) } }
    }
}

@Composable
private fun Bar(scale: Float, badge: Int) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = scale)) {
        Box(Modifier.width(360.dp).testTag(BAR)) {
            SfNavBar(
                listOf(
                    SfNavItem("Tablets", SfIcon.Tablet),
                    SfNavItem("Shows", SfIcon.Shows),
                    SfNavItem("Trip", SfIcon.Trip, badge = badge),
                    SfNavItem("Settings", SfIcon.Settings),
                ),
                selected = 2, onSelect = {}, rail = false,
            )
        }
    }
}

private const val BAR = "bar"
private const val OVERLAP_DP = 4f
private const val EDGE_DP = 12f
private const val GAP_DP = 8f
