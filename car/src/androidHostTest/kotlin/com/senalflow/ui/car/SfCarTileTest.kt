package com.senalflow.ui.car

import androidx.car.app.testing.TestCarContext
import org.robolectric.RuntimeEnvironment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SfCarTileTest {
    private val context = TestCarContext.createCarContext(RuntimeEnvironment.getApplication())

    @Test
    fun waiting_tile_is_loading_without_listener() {
        val item = sfCarTile(context, "Tablet", SfCarIcon.TABLET, SfCarState.Waiting) { error("not clickable") }
        assertTrue(item.isLoading)
        assertNull(item.onClickDelegate)
        assertNull(item.image)
        assertEquals("Tablet", item.title.toString())
    }

    @Test
    fun problem_tile_uses_warning_icon_and_problem_colour() {
        val item = sfCarTile(context, "Tablet", SfCarIcon.TABLET, SfCarState.Problem("No answer · retry")) {}
        assertEquals(SfCarColors.problem, item.image!!.tint)
        assertEquals("No answer · retry", item.text.toString())
        assertNotNull(item.onClickDelegate)
    }

    @Test
    fun confirmed_tile_is_primary_with_line() {
        val item = sfCarTile(context, "Tablet", SfCarIcon.TABLET, SfCarState.Confirmed("Sent")) {}
        assertEquals(SfCarColors.primary, item.image!!.tint)
        assertEquals("Sent", item.text.toString())
    }

    @Test
    fun ready_tile_keeps_text() {
        val item = sfCarTile(context, "Tablet", SfCarIcon.TABLET, text = "2 of 3") {}
        assertEquals("2 of 3", item.text.toString())
        assertEquals(androidx.car.app.model.CarColor.DEFAULT, item.image!!.tint)
        val emph = sfCarTile(context, "Tablet", SfCarIcon.TABLET, emphasised = true) {}
        assertEquals(SfCarColors.primary, emph.image!!.tint)
    }
}
