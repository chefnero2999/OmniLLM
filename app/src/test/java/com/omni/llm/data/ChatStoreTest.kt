package com.omni.llm.data

import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ChatStoreTest {

    private lateinit var tempDir: File
    private lateinit var chatStore: ChatStore

    @Before
    fun setUp() {
        tempDir = Files.createTempDirectory("omni-chats-test").toFile()
        chatStore = ChatStore(tempDir)
    }

    @After
    fun tearDown() {
        if (tempDir.exists()) {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun testSaveAndLoadRoundTrip() = runBlocking {
        val threadKey = "test_provider|test_model"
        val messages = listOf(
            ChatStore.Msg(role = "user", content = "Hello world"),
            ChatStore.Msg(role = "assistant", content = "Hi! How can I help?"),
        )
        val original = ChatStore.Thread(
            key = threadKey,
            title = "Hello world",
            messages = messages,
            schema = 2,
        )

        chatStore.save(original)
        val loaded = chatStore.load(threadKey)

        assertEquals(original.key, loaded.key)
        assertEquals(original.title, loaded.title)
        assertEquals(original.messages.size, loaded.messages.size)
        assertEquals("user", loaded.messages[0].role)
        assertEquals("Hello world", loaded.messages[0].content)
        assertEquals("assistant", loaded.messages[1].role)
        assertEquals("Hi! How can I help?", loaded.messages[1].content)
        assertEquals(2, loaded.schema)
    }

    @Test
    fun testSchemaMigrationFromSchema1() = runBlocking {
        val threadKey = "legacy_model"
        // Write raw JSON simulating Schema 1 (without parentId, pinned, etc.)
        val file = File(tempDir, "legacy_model.json")
        val schema1Json = """
            {
               "key": "legacy_model",
               "title": "Old Thread",
               "messages": [
                  {"id": "1", "role": "user", "content": "Old user prompt"},
                  {"id": "2", "role": "assistant", "content": "Old answer"}
               ],
               "updatedAt": 100000,
               "schema": 1
            }
        """.trimIndent()
        file.writeText(schema1Json)

        val loaded = chatStore.load(threadKey)
        // Schema must be migrated to 2
        assertEquals(2, loaded.schema)
        assertEquals("Old Thread", loaded.title)
        assertEquals(2, loaded.messages.size)
    }

    @Test
    fun testForwardCompatibilityUnknownFieldsIgnored() = runBlocking {
        val threadKey = "future_model"
        val file = File(tempDir, "future_model.json")
        val futureJson = """
            {
               "key": "future_model",
               "title": "Future Thread",
               "messages": [
                  {"id": "1", "role": "user", "content": "Prompt", "aiModelVersion": "v999", "vectorEmbedding": [0.1, 0.2]}
               ],
               "updatedAt": 100000,
               "schema": 99,
               "quantumRouting": true
            }
        """.trimIndent()
        file.writeText(futureJson)

        val loaded = chatStore.load(threadKey)
        assertEquals("Future Thread", loaded.title)
        assertEquals(1, loaded.messages.size)
        assertEquals("Prompt", loaded.messages[0].content)
    }

    @Test
    fun testTitleForSummary() {
        val emptyList = emptyList<ChatStore.Msg>()
        assertEquals("New chat", chatStore.titleFor(emptyList))

        val msgs = listOf(
            ChatStore.Msg(role = "system", content = "System prompt here"),
            ChatStore.Msg(role = "user", content = "  What   is the capital of   France?  "),
            ChatStore.Msg(role = "assistant", content = "Paris"),
        )
        assertEquals("What is the capital of France?", chatStore.titleFor(msgs))

        val longMsgs = listOf(
            ChatStore.Msg(
                role = "user",
                content = "This is a very long user prompt that exceeds forty six characters easily and should be truncated",
            )
        )
        val title = chatStore.titleFor(longMsgs)
        assertTrue(title.length <= 46)
        assertEquals("This is a very long user prompt that exceeds f", title)
    }

    @Test
    fun testPinAndRename() = runBlocking {
        val key = "thread_pin_rename"
        val t = ChatStore.Thread(key = key, title = "Original", messages = listOf(ChatStore.Msg(role = "user", content = "Test")))
        chatStore.save(t)

        chatStore.rename(key, "New Renamed Title")
        var loaded = chatStore.load(key)
        assertEquals("New Renamed Title", loaded.title)

        chatStore.setPinned(key, true)
        loaded = chatStore.load(key)
        assertTrue(loaded.pinned)

        val list = chatStore.listAllThreads()
        assertTrue(list.any { it.key == key && it.pinned })
    }

    @Test
    fun testGlobalSearch() = runBlocking {
        val k1 = "k1"
        val k2 = "k2"
        chatStore.save(ChatStore.Thread(key = k1, title = "Quantum Physics", messages = listOf(ChatStore.Msg(role = "user", content = "Explain Schrödinger's cat"))))
        chatStore.save(ChatStore.Thread(key = k2, title = "Cooking", messages = listOf(ChatStore.Msg(role = "user", content = "How to make pasta"))))

        val hits = chatStore.searchAll("Schrödinger")
        assertEquals(1, hits.size)
        assertEquals(k1, hits[0].threadKey)
        assertTrue(hits[0].messageSnippet.contains("Schrödinger"))

        val pastaHits = chatStore.searchAll("pasta")
        assertEquals(1, pastaHits.size)
        assertEquals(k2, pastaHits[0].threadKey)
    }

    @Test
    fun testEncryptedBackupRoundTrip() = runBlocking {
        val k1 = "thread_enc"
        chatStore.save(ChatStore.Thread(key = k1, title = "Secret Thread", messages = listOf(ChatStore.Msg(role = "user", content = "Super secret data"))))

        val passphrase = "correct_horse_battery_staple".toCharArray()
        val backupResult = chatStore.createEncryptedBackup(passphrase)
        assertTrue(backupResult.isSuccess)
        val backupBundle = backupResult.getOrThrow()
        assertTrue(backupBundle.startsWith("OMNIBACKUP_V1:"))

        // Clear chats
        chatStore.deleteAll()
        val cleared = chatStore.load(k1)
        assertTrue(cleared.messages.isEmpty())

        // Wrong passphrase must fail
        val wrongPassResult = chatStore.restoreEncryptedBackup(backupBundle, "wrong_pass".toCharArray())
        assertTrue(wrongPassResult.isFailure)

        // Correct passphrase must succeed
        val restoreResult = chatStore.restoreEncryptedBackup(backupBundle, passphrase)
        assertTrue(restoreResult.isSuccess)
        assertEquals(1, restoreResult.getOrThrow())

        val restored = chatStore.load(k1)
        assertEquals("Secret Thread", restored.title)
        assertEquals(1, restored.messages.size)
        assertEquals("Super secret data", restored.messages[0].content)
    }
}
