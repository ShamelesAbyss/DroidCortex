package com.nyx.ai.nativeinference

import org.junit.Assert.*
import org.junit.Test

class NativeTimingMetricsTest {
    @Test fun timingRatesUseEvaluatedTokensAndExcludeReusedPrefix() {
        val record = NativeTimingMetrics.from(longArrayOf(100,99,1,1000,7,14000,20,107))!!
        assertEquals(1000.0,record.prefillTokensPerSecond!!,0.0)
        assertEquals(500.0,record.decodeTokensPerSecond!!,0.0)
        assertNull(NativeTimingMetrics.from(longArrayOf()))
    }
    @Test fun invalidCountersFailInsteadOfProducingMetrics() {
        listOf(longArrayOf(100,99,2,1000,7,1,0,107),longArrayOf(1,0,1,-1,0,0,0,1),longArrayOf(1)).forEach {
            try { NativeTimingMetrics.from(it); fail() } catch (_: IllegalArgumentException) { }
        }
    }
}
