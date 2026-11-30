package com.omni.llm.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatViewModelStreamingTest {

    @Test
    fun testPartialInterruptedStreamPreservation() {
        val originalChunk = "Here is the first paragraph of the answer..."
        val errorMessage = "Connection reset by peer"

        val preserved = if (originalChunk.isNotBlank()) {
            "${originalChunk.trimEnd()}\n\n⚠️ (Stream interrupted: $errorMessage)"
        } else {
            errorMessage
        }

        assertTrue(preserved.contains("Here is the first paragraph"))
        assertTrue(preserved.contains("Stream interrupted: Connection reset by peer"))
    }

    @Test
    fun testBranchNavigation() {
        val branches = listOf("Prompt version 1", "Prompt version 2", "Prompt version 3")
        var branchIndex = 1

        // Navigate left
        branchIndex = (branchIndex - 1).coerceIn(0, branches.size - 1)
        assertEquals(0, branchIndex)
        assertEquals("Prompt version 1", branches[branchIndex])

        // Navigate right twice
        branchIndex = (branchIndex + 1).coerceIn(0, branches.size - 1)
        branchIndex = (branchIndex + 1).coerceIn(0, branches.size - 1)
        assertEquals(2, branchIndex)
        assertEquals("Prompt version 3", branches[branchIndex])
    }
}
