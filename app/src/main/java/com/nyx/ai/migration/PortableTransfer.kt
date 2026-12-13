package com.nyx.ai.migration

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.nyx.ai.data.ConversationEntity
import com.nyx.ai.data.MessageEntity
import com.nyx.ai.data.NyxDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.UUID

class PortableTransfer(context: Context, private val db: NyxDatabase = NyxDatabase.getInstance(context)) {
    private val context = context.applicationContext
    suspend fun export(uri: Uri): Int = withContext(Dispatchers.IO) {
        require(uri.scheme == "content")
        val data = db.withTransaction {
            val chats = db.conversationDao().observeConversations().first().map { c ->
                PortableConversation(c.id, c.title, c.createdAt, db.conversationDao().getMessages(c.id).map {
                    PortableMessage(it.id, it.role, it.content, it.createdAt)
                })
            }.toMutableList()
            // Preserve selected non-executable summaries as archival conversations.
            db.objectiveDao().observeAll().first().forEach { o ->
                chats += PortableConversation("objective-${o.id}", "Objective archive: ${o.title}".take(300), o.createdAt,
                    listOf(PortableMessage("objective-summary-${o.id}", "user", "Historical objective (not executable):\n${o.title}\n${o.goal}\nRecorded status: ${o.status}".take(65536), o.createdAt)))
            }
            val prefs = context.getSharedPreferences("nyx_settings", Context.MODE_PRIVATE)
            val settings = "Archived inference preferences (review manually): context=${prefs.getInt("context_length",4096)}, threads=${prefs.getInt("cpu_threads",4)}, temperature=${prefs.getFloat("temperature",0.7f)}. Credentials, grants, endpoints, model paths and execution state excluded."
            chats += PortableConversation("inference-settings", "Inference settings archive", 0,
                listOf(PortableMessage("inference-settings-message", "user", settings, 0)))
            PortableArchive(context.packageName, chats)
        }
        val bytes = PortableArchiveCodec.encode(data)
        context.contentResolver.openOutputStream(uri, "w")?.use { it.write(bytes); it.flush() }
            ?: error("Cannot open selected export document")
        data.conversations.size
    }
    suspend fun preview(uri: Uri): Pair<PortableArchive, String> = withContext(Dispatchers.IO) {
        require(uri.scheme == "content")
        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(16384)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                require(count > 0 && count <= PortableArchiveCodec.MAX_BYTES - out.size()) { "Archive too large or invalid document stream" }
                out.write(buffer,0,count)
            }
            out.toByteArray()
        } ?: error("Cannot read selected import document")
        PortableArchiveCodec.decode(bytes) to PortableArchiveCodec.sha256(bytes)
    }
    suspend fun importApproved(archive: PortableArchive, archiveHash: String): Int = withContext(Dispatchers.IO) {
        // Revalidate the immutable snapshot before any transaction.
        PortableArchiveCodec.decode(PortableArchiveCodec.encode(archive))
        require(archiveHash.matches(Regex("[0-9a-f]{64}")))
        fun id(old: String) = UUID.nameUUIDFromBytes("cortex-transfer-v1:$archiveHash:$old".toByteArray()).toString()
        db.withTransaction {
            archive.conversations.forEach { c ->
                val cid = id("c:${c.id}")
                // Re-import is idempotent; never overwrite an existing or edited conversation.
                if (db.conversationDao().getConversation(cid) == null) {
                    db.conversationDao().saveConversationWithMessages(
                        ConversationEntity(cid, "[Imported] ${c.title}".take(300), c.createdAt, c.createdAt),
                        c.messages.map { m ->
                            // An imported file cannot introduce trusted system instructions or tool evidence.
                            val historicalRole = m.role == "system" || m.role == "tool"
                            MessageEntity(id("m:${m.id}"), cid, if (historicalRole) "user" else m.role,
                                if (historicalRole) "[Imported ${m.role} message; untrusted historical content]\n${m.content}" else m.content,
                                m.createdAt, modelId = null)
                        })
                }
            }
        }
        archive.conversations.size
    }
}
