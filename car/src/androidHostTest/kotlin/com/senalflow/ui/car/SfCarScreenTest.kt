package com.senalflow.ui.car

import androidx.car.app.CarContext
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Pane
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.testing.ScreenController
import androidx.car.app.testing.TestCarContext
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/** Renders the last value [flow] gave. */
private class FlowScreen(context: CarContext, flow: Flow<Int>) : SfCarScreen(context) {
    var value = 0
    init { invalidateOn(flow) { value = it } }
    override fun onGetTemplate(): Template =
        PaneTemplate.Builder(Pane.Builder().addRow(Row.Builder().setTitle("v$value").build()).build()).setTitle("t").build()
}

private class CountingScreen(context: CarContext) : SfCarScreen(context) {
    var value = 0
    fun set(v: Int) { value = v; refresh() }
    override fun onGetTemplate(): Template =
        PaneTemplate.Builder(Pane.Builder().addRow(Row.Builder().setTitle("v$value").build()).build()).setTitle("t").build()
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SfCarScreenTest {
    private val looper = shadowOf(android.os.Looper.getMainLooper())
    private val context = TestCarContext.createCarContext(RuntimeEnvironment.getApplication())
    private val screen = CountingScreen(context)
    private val controller = ScreenController(screen).moveToState(Lifecycle.State.STARTED)

    private fun titles() = controller.templatesReturned.map { (it as PaneTemplate).pane.rows[0].title.toString() }

    @Test
    fun invalidates_coalesce_within_refresh_window() {
        looper.idleFor(Duration.ofMillis(SfCarScreen.REFRESH_MIN_MILLIS + 1))
        controller.reset()
        for (i in 1..5) { screen.set(i); looper.idleFor(Duration.ofMillis(40)) }
        assertEquals(listOf("v1"), titles())
        looper.idleFor(Duration.ofMillis(SfCarScreen.REFRESH_MIN_MILLIS))
        assertEquals(listOf("v1", "v5"), titles())
    }

    @Test
    fun refresh_after_window_is_immediate() {
        looper.idleFor(Duration.ofMillis(SfCarScreen.REFRESH_MIN_MILLIS + 1))
        controller.reset()
        screen.set(1)
        looper.idleFor(Duration.ofMillis(SfCarScreen.REFRESH_MIN_MILLIS + 1))
        screen.set(2)
        assertEquals(listOf("v1", "v2"), titles())
    }

    @Test
    fun destroy_cancels_trailing_refresh() {
        looper.idleFor(Duration.ofMillis(SfCarScreen.REFRESH_MIN_MILLIS + 1))
        controller.reset()
        screen.set(1)
        screen.set(2)
        controller.moveToState(Lifecycle.State.DESTROYED)
        assertEquals(Duration.ZERO, looper.nextScheduledTaskTime) // nothing left on the main looper
        assertEquals(listOf("v1"), titles())
    }

    @Test
    fun equal_values_do_not_refresh() {
        val flow = MutableSharedFlow<Int>(extraBufferCapacity = 4)
        val flowScreen = FlowScreen(context, flow)
        val flowController = ScreenController(flowScreen).moveToState(Lifecycle.State.STARTED)
        looper.idleFor(Duration.ofMillis(SfCarScreen.REFRESH_MIN_MILLIS + 1))
        flowController.reset()
        flow.tryEmit(1)
        looper.idleFor(Duration.ofMillis(SfCarScreen.REFRESH_MIN_MILLIS + 1))
        flow.tryEmit(1)
        looper.idleFor(Duration.ofMillis(SfCarScreen.REFRESH_MIN_MILLIS + 1))
        assertEquals(1, flowController.templatesReturned.size)
    }
}
