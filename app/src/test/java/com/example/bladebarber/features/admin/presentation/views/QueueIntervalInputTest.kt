package com.example.bladebarber.features.admin.presentation.views

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QueueIntervalInputTest {
    @Test
    fun normalizesIntegralNumberLoadedFromConfiguration() {
        assertEquals("30", queueIntervalDisplayValue(30.0))
    }

    @Test
    fun acceptsOnlyWholeMinuteIntervalsWithinRange() {
        assertEquals(30, parseQueueIntervalMinutes("30.0"))
        assertNull(parseQueueIntervalMinutes("30.5"))
        assertNull(parseQueueIntervalMinutes("4"))
        assertNull(parseQueueIntervalMinutes("121"))
    }
}
