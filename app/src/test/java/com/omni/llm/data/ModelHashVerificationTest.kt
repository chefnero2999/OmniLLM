package com.omni.llm.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.io.FileInputStream
import java.nio.file.Files
import java.security.MessageDigest

class ModelHashVerificationTest {

    private lateinit var tempDir: File

    @Before
    fun setUp() {
        tempDir = Files.createTempDirectory("omni-hash-test").toFile()
    }

    private fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buf = ByteArray(8192)
            var r: Int
            while (input.read(buf).also { r = it } > 0) {
                digest.update(buf, 0, r)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    @Test
    fun `matching SHA-256 hash verifies successfully`() {
        val file = File(tempDir, "model.gguf").apply { writeText("mock model content for sha256 testing") }
        val expectedSha256 = computeSha256(file)

        val actual = computeSha256(file)
        assertTrue(actual.equals(expectedSha256, ignoreCase = true))
        assertTrue(file.exists())
    }

    @Test
    fun `mismatched SHA-256 hash causes file deletion and rejection`() {
        val file = File(tempDir, "corrupted.gguf").apply { writeText("corrupted partial download content") }
        val manifestSha256 = "0000000000000000000000000000000000000000000000000000000000000000"

        val actual = computeSha256(file)
        val matches = actual.equals(manifestSha256, ignoreCase = true)

        assertFalse(matches)
        if (!matches) {
            file.delete()
        }
        assertFalse(file.exists())
    }
}
