package com.nyx.ai.nativeinference

import org.junit.Assert.*
import org.junit.Test

class CortexJsonTest {
    @Test fun acceptsCompleteObjectsAndRejectsCoercionTrailingAndTruncatedOutput() {
        listOf("{}", " {\"answer\":\"Paris\",\"items\":[1,-2.5e+3,true,false,null,{}]} ", "{\"emoji\":\"💜\"}").forEach(CortexJson::requireObject)
        listOf("[]", "{answer:1}", "{\"a\":01}", "{\"a\":NaN}", "{\"a\":true,}", "{\"a\":", "{} trailing", "{\"a\":1,\"a\":2}", "{\"a\":1,\"\\u0061\":2}").forEach { text ->
            try { CortexJson.requireObject(text); fail("Invalid JSON accepted") } catch (_: IllegalArgumentException) { }
        }
    }
    @Test fun rejectsExcessiveNesting() {
        try { CortexJson.requireObject("{\"a\":" + "[".repeat(40) + "0" + "]".repeat(40) + "}"); fail() }
        catch (_: IllegalArgumentException) { }
    }
}
