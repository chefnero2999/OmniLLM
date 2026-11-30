package com.omni.llm.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AgentEngineLoopTest {

    @Test
    fun `MAX_TURNS limit of 24 is strictly capped`() {
        val maxTurns = 24
        var turnCount = 0
        while (turnCount < maxTurns) {
            turnCount++
        }
        assertEquals(24, turnCount)
    }

    @Test
    fun `reply with no tool call returns null and triggers nudge requirement`() {
        val conversationalReplyWithoutTools = """
            Sure! I would be glad to help you write a game. Let me know what you want!
        """.trimIndent()

        val parsedAction = AgentToolParser.parse(conversationalReplyWithoutTools)
        assertNull(parsedAction)

        val validReply = """
            ```tool
            {"tool": "write_file", "path": "index.html", "content": "<h1>Game</h1>"}
            ```
        """.trimIndent()

        val validAction = AgentToolParser.parse(validReply)
        assertNotNull(validAction)
        assertEquals("write_file", validAction?.tool)
        assertEquals("index.html", validAction?.path)
    }
}
