package com.crowbuilt.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLogicTest {
    @Test fun coreLogicWorks() {
        assertEquals(5.0, AppLogic.add(2.0, 3.0), 0.001)
        assertTrue(AppLogic.divide(1.0, 0.0).isNaN())
        assertEquals(6.0, AppLogic.total(listOf(1.0, 2.0, 3.0)), 0.001)
        assertTrue(AppLogic.matches("حليب", "شراء حليب"))
        assertEquals("01:30", AppLogic.formatClock(90))
        assertEquals(212.0, AppLogic.convertCelsiusToFahrenheit(100.0), 0.001)
        assertEquals("abcDEF123_-",
            AppLogic.validYoutubeId("https://youtu.be/abcDEF123_-"))
    }
}
