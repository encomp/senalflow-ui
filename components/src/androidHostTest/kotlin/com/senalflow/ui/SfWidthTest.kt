package com.senalflow.ui

import org.junit.Test
import org.junit.Assert.assertEquals

class SfWidthTest {
    @Test
    fun mapsWidthsToSizeClasses() {
        assertEquals(SfWidth.Compact, sfWidthFor(400))
        assertEquals(SfWidth.Medium, sfWidthFor(700))
        assertEquals(SfWidth.Expanded, sfWidthFor(1000))
    }

    @Test
    fun usesMaterialThresholds() {
        assertEquals(SfWidth.Compact, sfWidthFor(599))
        assertEquals(SfWidth.Medium, sfWidthFor(600))
        assertEquals(SfWidth.Medium, sfWidthFor(839))
        assertEquals(SfWidth.Expanded, sfWidthFor(840))
    }
}
