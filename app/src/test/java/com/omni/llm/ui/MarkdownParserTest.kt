package com.omni.llm.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownParserTest {

    @Test
    fun testHeadings() {
        val md = """
            # Heading 1
            ## Heading 2
            ### Heading 3
        """.trimIndent()
        val blocks = MarkdownParser.parse(md)
        assertEquals(3, blocks.size)
        assertTrue(blocks[0] is MarkdownBlock.Heading && (blocks[0] as MarkdownBlock.Heading).level == 1)
        assertTrue(blocks[1] is MarkdownBlock.Heading && (blocks[1] as MarkdownBlock.Heading).level == 2)
        assertTrue(blocks[2] is MarkdownBlock.Heading && (blocks[2] as MarkdownBlock.Heading).level == 3)
    }

    @Test
    fun testBlockquoteAndLists() {
        val md = """
            > This is a quote
            
            - Bullet 1
            - Bullet 2
            
            1. First step
            2. Second step
        """.trimIndent()
        val blocks = MarkdownParser.parse(md)
        assertEquals(5, blocks.size)
        assertTrue(blocks[0] is MarkdownBlock.Blockquote && (blocks[0] as MarkdownBlock.Blockquote).text == "This is a quote")
        assertTrue(blocks[1] is MarkdownBlock.BulletItem && (blocks[1] as MarkdownBlock.BulletItem).text == "Bullet 1")
        assertTrue(blocks[2] is MarkdownBlock.BulletItem && (blocks[2] as MarkdownBlock.BulletItem).text == "Bullet 2")
        assertTrue(blocks[3] is MarkdownBlock.NumberedItem && (blocks[3] as MarkdownBlock.NumberedItem).number == 1)
        assertTrue(blocks[4] is MarkdownBlock.NumberedItem && (blocks[4] as MarkdownBlock.NumberedItem).number == 2)
    }

    @Test
    fun testTableParsing() {
        val md = """
            | Header A | Header B |
            | :--- | :--- |
            | Row 1 A | Row 1 B |
            | Row 2 A | Row 2 B |
        """.trimIndent()
        val blocks = MarkdownParser.parse(md)
        assertEquals(1, blocks.size)
        val table = blocks[0] as MarkdownBlock.Table
        assertEquals(listOf("Header A", "Header B"), table.headers)
        assertEquals(2, table.rows.size)
        assertEquals(listOf("Row 1 A", "Row 1 B"), table.rows[0])
    }

    @Test
    fun testDisplayAndInlineMath() {
        val md = """
            $$
            E = mc^2
            $$
            
            The equation is ${'$'}a^2 + b^2 = c^2${'$'} in geometry.
        """.trimIndent()
        val blocks = MarkdownParser.parse(md)
        assertEquals(2, blocks.size)
        assertTrue(blocks[0] is MarkdownBlock.DisplayMath)
        assertEquals("E = mc^2", (blocks[0] as MarkdownBlock.DisplayMath).math.trim())

        val inlines = MarkdownParser.parseInlines((blocks[1] as MarkdownBlock.Paragraph).text)
        assertTrue(inlines.any { it is InlineSpan.Math && it.text == "a^2 + b^2 = c^2" })
    }

    @Test
    fun testInlineSpansBoldItalicCodeLink() {
        val line = "Here is **bold**, *italic*, `code`, and [Google](https://google.com)."
        val inlines = MarkdownParser.parseInlines(line)

        assertTrue(inlines.any { it is InlineSpan.Bold && it.text == "bold" })
        assertTrue(inlines.any { it is InlineSpan.Italic && it.text == "italic" })
        assertTrue(inlines.any { it is InlineSpan.Code && it.text == "code" })
        assertTrue(inlines.any { it is InlineSpan.Link && it.text == "Google" && it.url == "https://google.com" })
    }
}
