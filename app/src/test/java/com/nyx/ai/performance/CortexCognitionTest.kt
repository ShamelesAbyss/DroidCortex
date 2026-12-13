package com.nyx.ai.performance

import org.junit.Assert.*
import org.junit.Test

class CortexCognitionTest {
    @Test fun validatorsRequireExactIndependentlyCheckableAnswers() {
        assertTrue(CortexCognition.grade("arithmetic-v1", " 12\n"))
        assertFalse(CortexCognition.grade("arithmetic-v1", "The answer is 12."))
        assertFalse(CortexCognition.grade("instruction-v1", "READY!"))
        assertTrue(CortexCognition.grade("extraction-v1", "Oslo"))
        assertTrue(CortexCognition.grade("json-object-v1", "{\"answer\":\"Paris\"}"))
        assertFalse(CortexCognition.grade("json-object-v1", "{answer:'Paris'}"))
        assertFalse(CortexCognition.grade("json-object-v1", "{\"answer\":\"Paris\",\"execute\":true}"))
        assertFalse(CortexCognition.grade("unknown", "true"))
    }
}
