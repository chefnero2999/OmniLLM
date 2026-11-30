package com.omni.llm.data

import android.content.Context
import java.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * One conversation thread per model, persisted on disk.
 *
 * The rule the user asked for: **a model's chat is its own; nothing is overwritten, nothing bleeds
 * into another model's thread.** A thread is keyed by `providerId|modelId` (see [ModelCatalog]), so
 * switching from Kimi to Gemma opens a different conversation rather than continuing one and
 * muddling both.
 *
 * But *reading* across threads is allowed on purpose: [contextFrom] pulls a trimmed digest of
 * another cloud thread so a stronger model can pick up where a weaker one left off. That is
 * cross-*reading*, never cross-*writing* — the donor thread is only ever read.
 *
 * Storage is one JSON file per thread under `filesDir/chats`. Small, greppable, and it cannot
 * corrupt every conversation at once the way one shared database row can.
 */
class ChatStore(private val storageDir: File) {

    constructor(context: Context) : this(File(context.filesDir, "chats"))

    @Serializable
    data class Msg(
        val id: String = UUID.randomUUID().toString(),
        val role: String,                 // "user" | "assistant" | "system"
        val content: String,
        val at: Long = System.currentTimeMillis(),
        /** Set when this bubble is an image rather than text. */
        val imageFile: String? = null,
        /** True while the reply is still streaming or interrupted mid-stream. */
        val partial: Boolean = false,
        /** Parent message ID for message branching when edits occur. */
        val parentId: String? = null,
        /** Provider label for indicator badges (e.g. "ovh", "llm7", "local") */
        val provider: String? = null,
        /** Whether memory was accessed for this turn */
        val usedMemory: Boolean = false,
    )

    @Serializable
    data class Thread(
        val key: String,
        val title: String = "New chat",
        val messages: List<Msg> = emptyList(),
        val updatedAt: Long = System.currentTimeMillis(),
        val pinned: Boolean = false,
        @SerialName("schema") val schema: Int = 2,
    )

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

    private fun dir(): File = storageDir.apply { mkdirs() }

    private fun fileFor(key: String): File =
        File(dir(), key.replace(Regex("[^A-Za-z0-9._-]"), "_") + ".json")

    suspend fun load(key: String): Thread = withContext(Dispatchers.IO) {
        val f = fileFor(key)
        if (!f.exists()) return@withContext Thread(key = key)
        runCatching {
            val text = f.readText()
            val parsed = json.decodeFromString<Thread>(text)
            // Schema migration: if schema < 2, upgrade it seamlessly
            if (parsed.schema < 2) {
                parsed.copy(schema = 2)
            } else {
                parsed
            }
        }.getOrElse {
            // Never let one unreadable file take out the whole chat. Keep it aside and start
            // fresh so the user is not left with a tab that cannot open.
            Log.w(TAG, "thread $key unreadable, quarantining: ${it.message}")
            runCatching { f.renameTo(File(dir(), f.name + ".corrupt")) }
            Thread(key = key)
        }
    }

    suspend fun save(thread: Thread) = withContext(Dispatchers.IO) {
        val f = fileFor(thread.key)
        val tmp = File(f.parentFile, f.name + ".tmp")
        runCatching {
            tmp.writeText(json.encodeToString(thread.copy(updatedAt = System.currentTimeMillis(), schema = 2)))
            // Write-then-rename: a kill mid-save leaves the previous thread intact, not a half file.
            if (!tmp.renameTo(f)) { f.delete(); tmp.renameTo(f) }
        }.onFailure { Log.w(TAG, "save ${thread.key} failed: ${it.message}") }
        Unit
    }

    /** Rename a thread title */
    suspend fun rename(key: String, newTitle: String) = withContext(Dispatchers.IO) {
        val t = load(key)
        save(t.copy(title = newTitle.trim().take(60)))
    }

    /** Pin or unpin a thread */
    suspend fun setPinned(key: String, pinned: Boolean) = withContext(Dispatchers.IO) {
        val t = load(key)
        save(t.copy(pinned = pinned))
    }

    /** Duplicate a thread into a new key or copy */
    suspend fun duplicate(key: String, newKey: String): Thread = withContext(Dispatchers.IO) {
        val source = load(key)
        val copy = source.copy(
            key = newKey,
            title = "${source.title} (Copy)".take(60),
            updatedAt = System.currentTimeMillis()
        )
        save(copy)
        copy
    }

    /** Titles are the first user line, truncated — recognisable at a glance in a 30-model list. */
    fun titleFor(messages: List<Msg>): String =
        messages.firstOrNull { it.role == "user" && it.content.isNotBlank() }
            ?.content?.trim()?.replace(Regex("\\s+"), " ")
            ?.take(46) ?: "New chat"

    suspend fun delete(key: String) = withContext(Dispatchers.IO) {
        val f = fileFor(key)
        runCatching { f.delete() }
        // Images belonging to that thread are its own, so they go with it.
        runCatching { File(storageDir.parentFile ?: storageDir, "chat_images/${
            key.replace(Regex("[^A-Za-z0-9._-]"), "_")
        }").deleteRecursively() }
        Unit
    }

    /** Delete all threads and conversation data */
    suspend fun deleteAll() = withContext(Dispatchers.IO) {
        runCatching { dir().deleteRecursively() }
        runCatching { File(storageDir.parentFile ?: storageDir, "chat_images").deleteRecursively() }
        dir()
        Unit
    }

    /** Summary of which threads exist and how big they are, for the model list badges. */
    data class Summary(
        val key: String,
        val title: String,
        val count: Int,
        val updatedAt: Long,
        val pinned: Boolean = false,
    )

    suspend fun summaries(keys: Collection<String>): Map<String, Summary> = withContext(Dispatchers.IO) {
        keys.mapNotNull { key ->
            val t = load(key)
            if (t.messages.isEmpty()) null
            else key to Summary(key, t.title, t.messages.count { it.role != "system" }, t.updatedAt, t.pinned)
        }.toMap()
    }

    /** List all stored threads from filesDir/chats, sorted with pinned threads first, then updated time */
    suspend fun listAllThreads(): List<Summary> = withContext(Dispatchers.IO) {
        val files = dir().listFiles { f -> f.extension == "json" } ?: emptyArray()
        files.mapNotNull { f ->
            runCatching {
                val t = json.decodeFromString<Thread>(f.readText())
                Summary(t.key, t.title, t.messages.count { it.role != "system" }, t.updatedAt, t.pinned)
            }.getOrNull()
        }.sortedWith(compareByDescending<Summary> { it.pinned }.thenByDescending { it.updatedAt })
    }

    /** Global search result item */
    data class SearchHit(
        val threadKey: String,
        val threadTitle: String,
        val messageSnippet: String,
        val role: String,
        val at: Long,
    )

    /** Search across all threads on disk */
    suspend fun searchAll(query: String): List<SearchHit> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.isEmpty()) return@withContext emptyList()
        val files = dir().listFiles { f -> f.extension == "json" } ?: emptyArray()
        val hits = mutableListOf<SearchHit>()
        for (f in files) {
            runCatching {
                val t = json.decodeFromString<Thread>(f.readText())
                val matchesTitle = t.title.contains(q, ignoreCase = true)
                for (m in t.messages) {
                    if (m.content.contains(q, ignoreCase = true) || (matchesTitle && m.role == "user")) {
                        val idx = m.content.indexOf(q, ignoreCase = true)
                        val start = if (idx >= 0) (idx - 30).coerceAtLeast(0) else 0
                        val end = if (idx >= 0) (idx + q.length + 50).coerceAtMost(m.content.length) else m.content.take(80).length
                        val snippet = if (m.content.length > 80) {
                            "…" + m.content.substring(start, end).replace("\n", " ") + "…"
                        } else {
                            m.content.replace("\n", " ")
                        }
                        hits.add(SearchHit(
                            threadKey = t.key,
                            threadTitle = t.title,
                            messageSnippet = snippet,
                            role = m.role,
                            at = m.at
                        ))
                    }
                }
            }
        }
        hits.sortedByDescending { it.at }
    }

    /** Export a thread or all threads to JSON */
    suspend fun exportToJson(key: String? = null): String = withContext(Dispatchers.IO) {
        if (key != null) {
            val t = load(key)
            json.encodeToString(listOf(t))
        } else {
            val files = dir().listFiles { f -> f.extension == "json" } ?: emptyArray()
            val list = files.mapNotNull { f ->
                runCatching { json.decodeFromString<Thread>(f.readText()) }.getOrNull()
            }
            json.encodeToString(list)
        }
    }

    /** Export a thread or all threads to clean Markdown */
    suspend fun exportToMarkdown(key: String? = null): String = withContext(Dispatchers.IO) {
        buildString {
            if (key != null) {
                val t = load(key)
                appendLine("# Conversation: ${t.title}")
                appendLine("Key: `${t.key}` | Updated: ${t.updatedAt}\n")
                for (m in t.messages) {
                    val who = when (m.role) {
                        "user" -> "### 👤 User"
                        "assistant" -> "### 🤖 Assistant"
                        else -> "### ⚙️ System"
                    }
                    appendLine("$who\n")
                    appendLine(m.content.trim())
                    appendLine("\n---\n")
                }
            } else {
                val files = dir().listFiles { f -> f.extension == "json" } ?: emptyArray()
                appendLine("# OmniLLM Chat Export (All Conversations)\n")
                for (f in files) {
                    val t = runCatching { json.decodeFromString<Thread>(f.readText()) }.getOrNull() ?: continue
                    appendLine("## ${t.title}")
                    appendLine("Key: `${t.key}`\n")
                    for (m in t.messages) {
                        val who = if (m.role == "user") "**User**:" else "**Assistant**:"
                        appendLine("$who ${m.content.trim()}\n")
                    }
                    appendLine("\n---\n")
                }
            }
        }
    }

    /** Import JSON threads, returning number of threads imported */
    suspend fun importJson(jsonText: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val threadsList = if (jsonText.trim().startsWith("[")) {
                json.decodeFromString<List<Thread>>(jsonText)
            } else {
                listOf(json.decodeFromString<Thread>(jsonText))
            }
            if (threadsList.isEmpty()) throw IllegalArgumentException("No valid threads found in JSON")
            for (t in threadsList) {
                if (t.key.isBlank()) throw IllegalArgumentException("Thread key cannot be blank")
                save(t)
            }
            threadsList.size
        }
    }

    /**
     * Opt-in encrypted backup using AES-256-GCM with PBKDF2WithHmacSHA256.
     * Generates a portable Base64 bundle containing salt, IV, and ciphertext.
     */
    suspend fun createEncryptedBackup(passphrase: CharArray): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = exportToJson(null)
            val random = SecureRandom()
            val salt = ByteArray(16).also { random.nextBytes(it) }
            val iv = ByteArray(12).also { random.nextBytes(it) }

            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val spec = PBEKeySpec(passphrase, salt, 65536, 256)
            val secretKey = SecretKeySpec(factory.generateSecret(spec).encoded, "AES")

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val ciphertext = cipher.doFinal(payload.toByteArray(Charsets.UTF_8))

            val header = "OMNIBACKUP_V1:"
            val b64Salt = Base64.getEncoder().encodeToString(salt)
            val b64Iv = Base64.getEncoder().encodeToString(iv)
            val b64Cipher = Base64.getEncoder().encodeToString(ciphertext)
            "$header$b64Salt:$b64Iv:$b64Cipher"
        }
    }

    /**
     * Restore from an encrypted backup bundle.
     */
    suspend fun restoreEncryptedBackup(bundleText: String, passphrase: CharArray): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = bundleText.trim()
            if (!clean.startsWith("OMNIBACKUP_V1:")) {
                throw IllegalArgumentException("Invalid backup format or version")
            }
            val parts = clean.removePrefix("OMNIBACKUP_V1:").split(":")
            if (parts.size != 3) throw IllegalArgumentException("Corrupted backup bundle")

            val salt = Base64.getDecoder().decode(parts[0])
            val iv = Base64.getDecoder().decode(parts[1])
            val ciphertext = Base64.getDecoder().decode(parts[2])

            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val spec = PBEKeySpec(passphrase, salt, 65536, 256)
            val secretKey = SecretKeySpec(factory.generateSecret(spec).encoded, "AES")

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val decryptedBytes = cipher.doFinal(ciphertext)
            val jsonText = String(decryptedBytes, Charsets.UTF_8)
            importJson(jsonText).getOrThrow()
        }
    }

    /**
     * A digest of another thread, for cross-model reading.
     *
     * Deliberately lossy: the last few turns plus a truncated tail of each, because the point is to
     * carry *what was decided*, not to smuggle a 40k-token transcript into a 32k-context model.
     */
    suspend fun contextFrom(key: String, maxMessages: Int = 8, charsPerMessage: Int = 400): String =
        withContext(Dispatchers.IO) {
            val thread = load(key)
            val usable = thread.messages.filter { it.role != "system" && it.content.isNotBlank() }
            if (usable.isEmpty()) return@withContext ""
            val tail = usable.takeLast(maxMessages)
            buildString {
                appendLine("(Context carried over from your other conversation — read only.)")
                for (m in tail) {
                    val who = if (m.role == "user") "User" else "Assistant"
                    val text = m.content.trim().replace(Regex("\\s+"), " ")
                    appendLine("$who: " + if (text.length > charsPerMessage) text.take(charsPerMessage) + "…" else text)
                }
            }.trim()
        }

    companion object {
        private const val TAG = "ChatStore"
    }
}
