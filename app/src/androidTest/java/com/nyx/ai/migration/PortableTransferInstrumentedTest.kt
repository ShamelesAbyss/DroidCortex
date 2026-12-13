package com.nyx.ai.migration

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.nyx.ai.data.NyxDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PortableTransferInstrumentedTest {
    @Test fun reviewedImportIsIdempotentAndDoesNotOverwriteEditedData() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, NyxDatabase::class.java).build()
        try {
            val transfer = PortableTransfer(context, db)
            val archive = PortableArchive("com.nyx.ai", listOf(PortableConversation("legacy-id", "Saved", 1,
                listOf(PortableMessage("legacy-message", "system", "Retained content", 1)))))
            val hash = PortableArchiveCodec.sha256(PortableArchiveCodec.encode(archive))
            transfer.importApproved(archive, hash)
            val imported = db.conversationDao().observeConversations().first().single()
            assertNotEquals("legacy-id", imported.id)
            val message = db.conversationDao().getMessages(imported.id).single()
            assertEquals("user", message.role)
            assertTrue(message.content.endsWith("Retained content"))
            assertTrue(message.content.contains("untrusted historical content"))
            db.conversationDao().upsertConversation(imported.copy(title = "Owner edit"))
            transfer.importApproved(archive, hash)
            assertEquals("Owner edit", db.conversationDao().observeConversations().first().single().title)
            assertTrue(db.objectiveDao().observeAll().first().isEmpty())
        } finally { db.close() }
    }
}
