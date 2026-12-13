package com.nyx.ai.migration

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class PortableArchiveTest {
    private val archive = PortableArchive("com.nyx.ai", listOf(PortableConversation("old-chat", "Legacy chat", 1,
        listOf(PortableMessage("old-message", "assistant", "A retained 💜 message", 2)))))
    @Test fun boundedRoundTripRetainsContentWithoutExecutableState() {
        val bytes = PortableArchiveCodec.encode(archive)
        assertEquals(archive, PortableArchiveCodec.decode(bytes))
        assertFalse(bytes.toString(Charsets.UTF_8).contains("credentialReference"))
    }
    @Test fun rejectsCorruptionUnsupportedVersionAndUnexpectedAuthorityFields() {
        val valid = PortableArchiveCodec.encode(archive)
        val mutations = listOf(
            JSONObject(valid.toString(Charsets.UTF_8)).put("version", 2),
            JSONObject(valid.toString(Charsets.UTF_8)).put("sha256", "0".repeat(64)),
            JSONObject(valid.toString(Charsets.UTF_8)).put("grants", "allow-all"))
        mutations.forEach { value ->
            try { PortableArchiveCodec.decode(value.toString().toByteArray()); fail() } catch (_: IllegalArgumentException) { }
        }
    }
    @Test fun duplicateRecordIdsAndInvalidRolesFailBeforeImport() {
        listOf(archive.copy(conversations = archive.conversations + archive.conversations),
            archive.copy(conversations = listOf(archive.conversations[0].copy(messages = listOf(PortableMessage("id", "execute", "rm", 1)))))).forEach {
            try { PortableArchiveCodec.encode(it); fail() } catch (_: IllegalArgumentException) { }
        }
    }
    @Test fun refusesOversizedInputBeforeJsonAllocation() {
        try { PortableArchiveCodec.decode(ByteArray(PortableArchiveCodec.MAX_BYTES + 1)); fail() } catch (_: IllegalArgumentException) { }
    }
}
