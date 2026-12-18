package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.senalflow.ui.testing.captureStill
import com.senalflow.ui.tokens.SfSizes
import com.senalflow.ui.tokens.SfSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** #70: in a lazy grid of SfTitleTiles each row is as tall as its tallest tile, and rows don't share heights. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "w411dp-h1000dp-xxhdpi") // both rows fit at 200 % font
class SfGridRowsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun tiles_in_a_row_share_the_tallest_height_at_font200() {
        compose.setContent { Scaled { SfTheme(false) { Grid() } } }
        compose.waitForIdle()
        val h = TITLES.indices.map { compose.onNodeWithTag("tile$it").getBoundsInRoot().height }
        assertEquals("row 1", h[0], h[1])
        assertTrue("row 1 grew to the long title: $h", h[0] > h[2])
        assertEquals("row 2 keeps its own height", h[2], h[3])
    }

    @Test fun row_shrinks_when_its_tall_tile_goes() {
        val titles = mutableStateListOf(*TITLES.toTypedArray())
        compose.setContent { Scaled { SfTheme(false) { Grid(titles) } } }
        compose.waitForIdle()
        val tall = compose.onNodeWithTag("tile0").getBoundsInRoot().height
        titles.removeAt(1) // the long title goes; Bluey moves up next to Moon Bakery
        compose.waitForIdle()
        val h = (0..1).map { compose.onNodeWithTag("tile$it").getBoundsInRoot().height }
        assertTrue("$h, was $tall", h[0] < tall)
        assertEquals(h[0], h[1])
    }

    @Test fun light() = captureStill("screenshots/sfGridRows_light.png") { Shot(false) }
    @Test fun dark() = captureStill("screenshots/sfGridRows_dark.png") { Shot(true) }
    @Test fun font200() = captureStill("screenshots/sfGridRows_font200.png") { Scaled { Shot(false) } }
}

private val TITLES = listOf("Moon Bakery", "The Very Long Adventures of Moon Bakery", "Bluey", "Danny Go")

@Composable
private fun Scaled(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = 2f), content = content)
}

@Composable
private fun Shot(dark: Boolean) = SfTheme(dark) { Surface(color = MaterialTheme.colorScheme.background) { Grid() } }

@Composable
private fun Grid(titles: List<String> = TITLES) {
    val rows = rememberSfGridRows(SfSizes.titleTileMin)
    LazyVerticalGrid(
        rows.cells,
        Modifier.width(360.dp),
        horizontalArrangement = Arrangement.spacedBy(SfSpacing.s),
        verticalArrangement = Arrangement.spacedBy(SfSpacing.s),
    ) {
        itemsIndexed(titles, key = { _, t -> t }) { i, t ->
            SfTitleTile(t, "Netflix", TITLES.indexOf(t), {}, Modifier.testTag("tile$i").sfSameRowHeight(rows, t, i)) {
                SfTabletBadge("E", SfBadgeKind.CanPlay, "Ethan: can play")
            }
        }
    }
}
