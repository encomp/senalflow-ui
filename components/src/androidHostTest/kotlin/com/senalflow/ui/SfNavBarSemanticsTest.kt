package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34])
class SfNavBarSemanticsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun nav_items_are_selectable_tabs() = check(rail = false)
    @Test fun nav_rail_items_are_selectable_tabs() = check(rail = true)

    private fun check(rail: Boolean) {
        run {
            var picked = -1
            compose.setContent {
                SfTheme(darkTheme = false) {
                    SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows)), 1, { picked = it }, rail)
                }
            }
            val tabs = compose.onAllNodes(SemanticsMatcher("is a tab") { it.config.getOrNull(SemanticsProperties.Role) == Role.Tab })
            val nodes = tabs.fetchSemanticsNodes()
            assertEquals(2, nodes.size)
            assertEquals(listOf(false, true), nodes.map { it.config.getOrNull(SemanticsProperties.Selected) })
            tabs[0].performClick()
            assertEquals(0, picked)
            // One group, so TalkBack says "tab 1 of 2".
            val groups = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).fetchSemanticsNodes()
            assertEquals(1, groups.size)
            assertEquals(2, groups.single().children.count { it.config.getOrNull(SemanticsProperties.Role) == Role.Tab })
        }
    }

    @Test fun rail_labels_stay_on_one_line_at_font_scale_2() {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f)) {
                SfTheme(darkTheme = false) { SfNavBar(RAIL_FOUR, 0, {}, rail = true) }
            }
        }
        for (label in RAIL_FOUR.map { it.label }) {
            val results = ArrayList<TextLayoutResult>()
            compose.onNodeWithText(label).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
            assertEquals(label, 1, results.single().lineCount)
            assertFalse(label, results.single().didOverflowWidth)
        }
    }

    @Test fun badge_is_read_with_label() {
        compose.setContent {
            SfTheme(darkTheme = false) {
                SfNavBar(listOf(SfNavItem("Shows", SfIcon.Shows), SfNavItem("Trip", SfIcon.Trip, badge = 3), SfNavItem("Big", SfIcon.Trip, badge = 120)), 0, {}, rail = false)
            }
        }
        val tabs = compose.onAllNodes(SemanticsMatcher("is a tab") { it.config.getOrNull(SemanticsProperties.Role) == Role.Tab }).fetchSemanticsNodes()
        assertEquals(listOf(null, listOf("Trip, 3"), listOf("Big, 99+")), tabs.map { it.config.getOrNull(SemanticsProperties.ContentDescription) })
        // The badge digits are not a second thing to read.
        assertEquals(listOf(listOf("Shows"), listOf(), listOf()), tabs.map { it.config.getOrNull(SemanticsProperties.Text)?.map { t -> t.text } ?: listOf() })
    }
}

internal val RAIL_FOUR = listOf(SfNavItem("Shows", SfIcon.Shows), SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Trip", SfIcon.Trip), SfNavItem("Settings", SfIcon.Shows))
