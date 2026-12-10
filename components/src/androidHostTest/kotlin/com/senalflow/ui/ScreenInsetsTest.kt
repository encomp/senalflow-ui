package com.senalflow.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.core.graphics.Insets
import androidx.core.view.WindowInsetsCompat
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Own class: the activity rule makes every capture the full window, which the wrap-sized goldens must not be.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "xxhdpi")
class ScreenInsetsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun sfScreen_with_insets() {
        compose.setContent {
            SfTheme(false) { SfScreen { Box(Modifier.fillMaxSize().background(Color(0x5500696B))) { SfText("Inside the insets") } } }
        }
        compose.runOnUiThread {
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, 96, 0, 0))
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, 72))
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 400))
                .setVisible(WindowInsetsCompat.Type.ime(), true)
                .build().toWindowInsets()!!
            compose.activity.findViewById<android.view.ViewGroup>(android.R.id.content).getChildAt(0).dispatchApplyWindowInsets(insets)
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/sfScreen_with_insets.png")
    }

    // A landscape phone gets the rail. With a cutout on the start side, the rail's items clear it, and the screen beside the
    // rail (which consumes what the rail padded, as Showtrip's tabs do) does not pad it again.
    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
    fun sfNavBar_rail_landscape_cutout() {
        compose.setContent {
            SfTheme(false) {
                Row(Modifier.fillMaxSize()) {
                    SfNavBar(listOf(SfNavItem("Tablets", SfIcon.Tablet), SfNavItem("Shows", SfIcon.Shows)), 1, {}, rail = true)
                    Box(Modifier.weight(1f).consumeWindowInsets(SfNavBarRailInsets)) {
                        SfScreen { Box(Modifier.fillMaxSize().background(Color(0x5500696B))) { SfText("Inside the insets") } }
                    }
                }
            }
        }
        compose.runOnUiThread {
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, 72, 0, 0))
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, 48))
                .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.of(120, 0, 0, 0))
                .build().toWindowInsets()!!
            compose.activity.findViewById<android.view.ViewGroup>(android.R.id.content).getChildAt(0).dispatchApplyWindowInsets(insets)
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/sfNavBar_rail_landscape_cutout.png")
    }
}
