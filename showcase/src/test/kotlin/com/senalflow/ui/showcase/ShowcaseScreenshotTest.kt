package com.senalflow.ui.showcase

import com.github.takahirom.roborazzi.captureRoboImage
import com.senalflow.ui.SfTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// shortcut: Robolectric needs Java 21 for SDK 35+, and the build runs on JDK 17; move to 36 with JDK 21.
@Config(sdk = [34], qualifiers = "w411dp-h3200dp-xxhdpi")
class ShowcaseScreenshotTest {
    // Still frames, so motion is reduced: a running loop would keep Robolectric's looper busy for ever. components' MotionTest captures motion.
    @Test
    fun showcase() = captureRoboImage("screenshots/showcase.png") { SfTheme(reducedMotion = true) { Showcase() } }
}
