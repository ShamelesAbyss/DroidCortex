package com.nyx.ai.nativeinference

import org.junit.Assert.*
import org.junit.Test

class CortexMemoryPolicyTest {
    @Test fun nonFlashScratchReservesScaleWithContextAndDimensions() = NativeBedrockFixture.directory { dir ->
        val file = NativeBedrockFixture.model(dir)
        val metadata = GgufMetadataParser.read(file)
        val small = metadata.estimate(file.length(), 512)
        val large = metadata.estimate(file.length(), 4096)
        assertTrue(large.computeReserveBytes > small.computeReserveBytes)
        assertTrue(small.computeReserveBytes > 256L * 1024 * 1024)
        val wider = metadata.copy(embeddingLength = metadata.embeddingLength!! * 2)
        assertTrue(wider.estimate(file.length(), 512).computeReserveBytes > small.computeReserveBytes)
    }
    @Test fun unknownAttentionLayoutCannotBeAdmittedEvenWithExplicitKvDimensions() = NativeBedrockFixture.directory { dir ->
        val file = NativeBedrockFixture.model(dir)
        val metadata = GgufMetadataParser.read(file).copy(attentionHeads = null, keyLength = 4, valueLength = 4)
        assertNull(metadata.estimate(file.length(), 512).estimatedWorkingSetBytes)
        assertFalse(nativeAdmission(metadata,file.length(),512,8L*1024*1024*1024,0,false,512).admitted)
    }
}
