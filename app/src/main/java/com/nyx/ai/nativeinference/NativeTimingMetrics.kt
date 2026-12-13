package com.nyx.ai.nativeinference

/** Native decode-call wall time including synchronization; not estimated RAM or whole-request time. */
data class NativeTimingMetrics(
    val promptTokens: Long, val reusedPromptTokens: Long, val prefillTokens: Long,
    val prefillMicros: Long, val decodedTokens: Long, val decodeMicros: Long,
    val samplingMicros: Long, val cachedTokenPositions: Long,
) {
    val prefillTokensPerSecond: Double? get() = if (prefillMicros > 0) prefillTokens * 1_000_000.0 / prefillMicros else null
    val decodeTokensPerSecond: Double? get() = if (decodeMicros > 0) decodedTokens * 1_000_000.0 / decodeMicros else null
    companion object {
        fun from(values: LongArray): NativeTimingMetrics? {
            if (values.isEmpty()) return null
            require(values.size == 8 && values.all { it >= 0 }) { "Invalid native timing record" }
            require(values[0] == values[1] + values[2] && values[0] in 1..32768 && values[4] <= 4096 && values[7] <= 32768)
            return NativeTimingMetrics(values[0],values[1],values[2],values[3],values[4],values[5],values[6],values[7])
        }
    }
}
