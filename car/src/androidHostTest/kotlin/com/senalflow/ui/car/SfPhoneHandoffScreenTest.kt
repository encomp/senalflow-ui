package com.senalflow.ui.car

import androidx.car.app.OnDoneCallback
import androidx.car.app.model.MessageTemplate
import androidx.car.app.testing.ScreenController
import androidx.car.app.testing.TestCarContext
import androidx.lifecycle.Lifecycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment
import androidx.car.app.testing.TestScreenManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SfPhoneHandoffScreenTest {
    @Test
    fun ok_pops_screen() {
        val context = TestCarContext.createCarContext(RuntimeEnvironment.getApplication())
        val screen = SfPhoneHandoffScreen(context, "Open Showtrip on your phone", "OK")
        val manager = context.getCarService(androidx.car.app.ScreenManager::class.java) as TestScreenManager
        manager.push(SfPhoneHandoffScreen(context, "root", "OK")) // pop is a no-op on the last screen
        val controller = ScreenController(screen).moveToState(Lifecycle.State.STARTED)
        screen.invalidate()
        val template = controller.templatesReturned.last() as MessageTemplate
        assertEquals("Open Showtrip on your phone", template.message.toString())
        assertEquals("OK", template.actions[0].title.toString())
        template.actions[0].onClickDelegate!!.sendClick(object : OnDoneCallback {})
        assertTrue(screen in manager.screensRemoved)
    }
}
