package com.nyx.ai.performance

import org.json.JSONArray
import org.json.JSONObject

/** Explicit export allowlist: never serialize modelPath, deviceFingerprint, prompts or output. */
object CalibrationReport {
    fun json(result: CalibrationResult): String = JSONObject().apply {
        put("schemaVersion", 1)
        put("cognition", JSONArray().apply { result.cognition.forEach { c ->
            put(JSONObject().put("caseId", c.caseId).put("passed", c.passed).put("generatedTokens", c.tokens).put("elapsedMillis", c.elapsedMillis))
        } })
        put("suite", "native-warm-prefix-calibration-v1")
        put("scope", "Android CPU runtime; physical versus emulator must be recorded separately")
        put("modelSha256", result.modelSha256 ?: JSONObject.NULL)
        put("modelBytes", result.modelSizeBytes)
        put("appVersion", result.runtimeVersion)
        put("sourceSha", result.sourceSha ?: JSONObject.NULL)
        put("deviceOs", result.deviceDescription ?: JSONObject.NULL)
        put("engineCommit", "09338b85e8b230742fa56f93a1d9f0bf006ca2d3")
        put("backend", "CPU")
        put("requestedContext", result.contextLength.takeIf { it > 0 } ?: JSONObject.NULL)
        put("kvPrecision", "f16")
        put("batch", 256); put("microbatch", 128)
        put("temperature", 0); put("seed", 42)
        put("maxOutputTokens", CalibrationPlanner.MAX_OUTPUT_TOKENS)
        put("warmupsPerConfiguration", 1)
        put("sampleCount", result.samples.size)
        put("thermalStatusAtEnd", result.thermalStatus.takeIf { it in 0..6 } ?: JSONObject.NULL)
        put("batteryPercentAtEnd", result.batteryPercent.takeIf { it in 0..100 } ?: JSONObject.NULL)
        put("chargingAtEnd", result.charging)
        put("degraded", result.degraded)
        put("definitions", JSONObject().apply {
            put("prefillMicros", "Sum of native prompt llama_decode calls plus synchronization; excludes tokenization, includes graph execution")
            put("decodeMicros", "Sum of one-token native llama_decode calls plus synchronization; excludes sampling/callbacks and the final un-decoded emitted token")
            put("cachedTokenPositions", "Exact token positions represented by the reusable single-sequence prefix cache; not allocated bytes")
            put("tokensPerSecond", "Generated tokens / whole generation wall time, including template/tokenization/prefill; warm exact-prefix reuse possible")
            put("ttftMillis", "Generation entry through first decoded nonempty UTF-8 callback")
            put("processPssKb", "Android Debug.getPss observation after each trial; not peak and not model allocation")
            put("loadMillis", "Setup or thread-policy update wall time; not a cold model load")
        })
        put("unmeasured", JSONArray(listOf("peak memory", "energy", "GPU", "tail latency")))
        put("samples", JSONArray().apply { result.samples.forEach { sample ->
            put(JSONObject().apply {
                put("threads", sample.threads); put("tokensPerSecond", sample.tokensPerSecond)
                put("loadMillis", sample.loadMillis); put("generatedTokens", sample.generatedTokens)
                put("generationMillis", sample.generationMillis)
                put("ttftMillis", sample.ttftMillis ?: JSONObject.NULL)
                put("processPssKb", sample.processPssKb ?: JSONObject.NULL)
                    put("prefillTokens", sample.prefillTokens ?: JSONObject.NULL)
                    put("prefillMicros", sample.prefillMicros ?: JSONObject.NULL)
                    put("decodedTokens", sample.decodedTokens ?: JSONObject.NULL)
                    put("decodeMicros", sample.decodeMicros ?: JSONObject.NULL)
                    put("reusedPromptTokens", sample.reusedPromptTokens ?: JSONObject.NULL)
                    put("cachedTokenPositions", sample.cachedTokenPositions ?: JSONObject.NULL)
            })
        } })
    }.toString(2)

    fun csv(result: CalibrationResult): String = buildString {
        append("threads,tokens_per_second,setup_ms,generated_tokens,generation_ms,ttft_ms,process_pss_kb,prefill_tokens,prefill_us,decoded_tokens,decode_us,reused_prompt_tokens,cached_token_positions\n")
        result.samples.forEach { s ->
            append(listOf(s.threads, s.tokensPerSecond, s.loadMillis, s.generatedTokens,
                s.generationMillis, s.ttftMillis ?: "", s.processPssKb ?: "", s.prefillTokens ?: "", s.prefillMicros ?: "", s.decodedTokens ?: "", s.decodeMicros ?: "", s.reusedPromptTokens ?: "", s.cachedTokenPositions ?: "").joinToString(","))
            append('\n')
        }
    }
}
