package com.nyx.ai.performance

import com.nyx.ai.nativeinference.CortexJson
import org.json.JSONObject

data class CognitionFixture(val id: String, val prompt: String, val jsonObject: Boolean = false, val maxTokens: Int = 32)

/** Fixed public fixtures and independent exact validators; no model self-grading. */
object CortexCognition {
    val fixtures = listOf(
        CognitionFixture("arithmetic-v1", "Compute 7 + 5. Reply with only the integer."),
        CognitionFixture("instruction-v1", "Reply with exactly this word and nothing else: READY"),
        CognitionFixture("extraction-v1", "Extract the city from 'City: Oslo; Code: 17'. Reply only with the city."),
        CognitionFixture("json-object-v1", "Return a JSON object with exactly one key answer and the string value Paris.", true, 128),
    )
    fun grade(caseId: String, output: String): Boolean = when (caseId) {
        "arithmetic-v1" -> output.trim() == "12"
        "instruction-v1" -> output.trim() == "READY"
        "extraction-v1" -> output.trim() == "Oslo"
        "json-object-v1" -> runCatching {
            CortexJson.requireObject(output)
            val obj = JSONObject(output)
            obj.keys().asSequence().toSet() == setOf("answer") && obj.get("answer") == "Paris"
        }.getOrDefault(false)
        else -> false
    }
}
