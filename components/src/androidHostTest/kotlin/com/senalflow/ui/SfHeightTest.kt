package com.senalflow.ui

import org.junit.Test
import org.junit.Assert.assertEquals

class SfHeightTest {
    @Test
    fun heights() {
        assertEquals(SfHeight.Compact, sfHeightFor(390))
        assertEquals(SfHeight.Compact, sfHeightFor(479))
        assertEquals(SfHeight.Medium, sfHeightFor(480))
        assertEquals(SfHeight.Medium, sfHeightFor(899))
        assertEquals(SfHeight.Expanded, sfHeightFor(900))
    }
}
