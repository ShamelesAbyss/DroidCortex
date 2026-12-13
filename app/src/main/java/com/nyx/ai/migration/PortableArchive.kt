package com.nyx.ai.migration

import com.nyx.ai.nativeinference.CortexJson
import org.json.JSONArray
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.security.MessageDigest

data class PortableMessage(val id: String, val role: String, val content: String, val createdAt: Long)
data class PortableConversation(val id: String, val title: String, val createdAt: Long, val messages: List<PortableMessage>)
data class PortableArchive(val source: String, val conversations: List<PortableConversation>)

/** Data-only transfer. No paths, grants, credentials, tool calls or executable state exist in this schema. */
object PortableArchiveCodec {
    const val MAX_BYTES = 1024 * 1024
    private val sources = setOf("com.nyx.ai", "com.droidcortex.ai")
    fun encode(archive: PortableArchive): ByteArray {
        val payload = JSONObject().put("source", archive.source).put("conversations", JSONArray().apply {
            archive.conversations.forEach { c -> put(JSONObject().put("id", c.id).put("title", c.title).put("createdAt", c.createdAt)
                .put("messages", JSONArray().apply { c.messages.forEach { m -> put(JSONObject().put("id", m.id)
                    .put("role", m.role).put("content", m.content).put("createdAt", m.createdAt)) } })) }
        }).toString()
        val bytes = JSONObject().put("format", "droidcortex-portable").put("version", 1)
            .put("payload", payload).put("sha256", sha256(payload.toByteArray())).toString(2).toByteArray()
        decode(bytes) // Export obeys exactly the same quotas and structure as import.
        return bytes
    }
    fun decode(bytes: ByteArray): PortableArchive {
        require(bytes.size <= MAX_BYTES) { "Portable archive is limited to 1 MiB; export selected smaller datasets." }
        val text = Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes)).toString()
        CortexJson.requireObject(text)
        val root = JSONObject(text)
        keys(root, setOf("format", "version", "payload", "sha256"))
        require(root.getString("format") == "droidcortex-portable" && root.get("version") is Int && root.getInt("version") == 1) { "Unsupported portable archive version" }
        val payload = root.getString("payload")
        require(root.getString("sha256") == sha256(payload.toByteArray())) { "Portable archive checksum mismatch" }
        CortexJson.requireObject(payload)
        val body = JSONObject(payload)
        keys(body, setOf("source", "conversations"))
        val source = body.getString("source")
        require(source in sources) { "Unsupported source application" }
        val rows = body.getJSONArray("conversations")
        require(rows.length() <= 500) { "Too many conversations" }
        val ids = HashSet<String>()
        var count = 0
        val conversations = (0 until rows.length()).map { index ->
            val c = rows.getJSONObject(index)
            keys(c, setOf("id", "title", "createdAt", "messages"))
            val id = identifier(c.getString("id")); require(ids.add("c:$id")) { "Duplicate conversation ID" }
            val title = c.getString("title"); require(title.length in 1..300)
            val messages = c.getJSONArray("messages")
            require(messages.length() <= 2000)
            val parsed = (0 until messages.length()).map { i ->
                require(++count <= 5000) { "Too many messages" }
                val m = messages.getJSONObject(i)
                keys(m, setOf("id", "role", "content", "createdAt"))
                val mid = identifier(m.getString("id")); require(ids.add("m:$mid")) { "Duplicate message ID" }
                val role = m.getString("role"); require(role in setOf("system", "user", "assistant", "tool"))
                val content = m.getString("content"); require(content.length <= 65536 && '\u0000' !in content)
                PortableMessage(mid, role, content, timestamp(m))
            }
            PortableConversation(id, title, timestamp(c), parsed)
        }
        return PortableArchive(source, conversations)
    }
    private fun keys(json: JSONObject, allowed: Set<String>) {
        require(json.keys().asSequence().toSet() == allowed) { "Unexpected or missing portable archive fields" }
    }
    private fun identifier(id: String): String {
        require(id.length in 1..128 && id.all { it.isLetterOrDigit() || it in "-_:." }) { "Invalid portable record ID" }; return id
    }
    private fun timestamp(json: JSONObject): Long {
        val raw = json.get("createdAt")
        require(raw is Number && raw.toDouble().isFinite() && raw.toDouble() == raw.toLong().toDouble())
        return raw.toLong().also { require(it in 0..4102444800000L) }
    }
    fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
