package com.senalflow.ui.testing

import android.provider.Settings
import androidx.compose.runtime.Composable
import com.github.takahirom.roborazzi.captureRoboImage
import com.senalflow.ui.SfTheme
import org.robolectric.pluginapi.TestEnvironmentLifecyclePlugin

/**
 * A still screenshot of [content] at [filePath], with motion reduced so loops sit at their still frame. [content] may
 * set its own SfTheme (light or dark); it keeps the reduced motion.
 */
public fun captureStill(filePath: String, content: @Composable () -> Unit) {
    captureRoboImage(filePath) { SfTheme(reducedMotion = true, content = content) }
}

/**
 * Every Robolectric test that has this module on its classpath starts with Android's "remove animations" on (animator
 * duration scale 0), which SfTheme reads as reduced motion. So a still capture that skips [captureStill] gets still
 * loops instead of hanging. Tests of motion pass SfTheme(reducedMotion = false) to turn it back on.
 */
public class SfReducedMotionPlugin : TestEnvironmentLifecyclePlugin {
    override fun onSetupApplicationState() {
        // Before the application exists; Robolectric's settings store does not use the resolver.
        Settings.Global.putFloat(null, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
    }
}
