package com.omni.llm.ui

/**
 * Pure Kotlin Markdown & Math AST parser for Compose.
 * Supports:
 * - Headings (#, ##, ###, etc.)
 * - Blockquotes (> )
 * - Bullet lists (- , * ) and Numbered lists (1. )
 * - Tables (| Header 1 | Header 2 |)
 * - Code blocks (```code```)
 * - Display Math ($$...$$) and Inline Math ($...$)
 * - Inline formatting: bold (**), italic (*), inline code (`...`), links ([text](url))
 */
sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Blockquote(val text: String) : MarkdownBlock
    data class BulletItem(val text: String) : MarkdownBlock
    data class NumberedItem(val number: Int, val text: String) : MarkdownBlock
    data class CodeBlock(val lang: String, val code: String) : MarkdownBlock
    data class DisplayMath(val math: String) : MarkdownBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
}

sealed interface InlineSpan {
    data class Plain(val text: String) : InlineSpan
    data class Bold(val text: String) : InlineSpan
    data class Italic(val text: String) : InlineSpan
    data class Code(val text: String) : InlineSpan
    data class Math(val text: String) : InlineSpan
    data class Link(val text: String, val url: String) : InlineSpan
}

object MarkdownParser {

    /** Parses raw markdown text into a list of structured blocks */
    fun parse(raw: String): List<MarkdownBlock> {
        val blocks = mutableListOf<MarkdownBlock>()
        val lines = raw.lines()
        var i = 0
        val total = lines.size

        while (i < total) {
            val line = lines[i]

            // 1. Code block fence (```)
            if (line.trimStart().startsWith("```")) {
                val lang = line.trimStart().removePrefix("```").trim()
                val codeLines = mutableListOf<String>()
                i++
                while (i < total && !lines[i].trimStart().startsWith("```")) {
                    codeLines.add(lines[i])
                    i++
                }
                if (i < total) i++ // consume closing ```
                blocks.add(MarkdownBlock.CodeBlock(lang.ifEmpty { "code" }, codeLines.joinToString("\n")))
                continue
            }

            // 2. Display Math fence ($$)
            if (line.trim().startsWith("$$")) {
                val firstContent = line.trim().removePrefix("$$").trim()
                if (firstContent.endsWith("$$") && firstContent.length > 2) {
                    blocks.add(MarkdownBlock.DisplayMath(firstContent.removeSuffix("$$").trim()))
                    i++
                    continue
                }
                val mathLines = mutableListOf<String>()
                if (firstContent.isNotEmpty()) mathLines.add(firstContent)
                i++
                while (i < total && !lines[i].trim().contains("$$")) {
                    mathLines.add(lines[i])
                    i++
                }
                if (i < total) {
                    val last = lines[i].trim().removeSuffix("$$").trim()
                    if (last.isNotEmpty()) mathLines.add(last)
                    i++
                }
                blocks.add(MarkdownBlock.DisplayMath(mathLines.joinToString("\n")))
                continue
            }

            // Empty lines
            if (line.isBlank()) {
                i++
                continue
            }

            // 3. Headings (#, ##, ###, etc.)
            val trimmed = line.trim()
            if (trimmed.startsWith("#")) {
                val hashes = trimmed.takeWhile { it == '#' }
                val level = hashes.length
                val text = trimmed.substring(level).trim()
                if (level in 1..6 && (trimmed.length > level && trimmed[level] == ' ' || text.isNotEmpty())) {
                    blocks.add(MarkdownBlock.Heading(level, text))
                    i++
                    continue
                }
            }

            // 4. Blockquotes (> )
            if (trimmed.startsWith(">")) {
                val text = trimmed.removePrefix(">").trim()
                blocks.add(MarkdownBlock.Blockquote(text))
                i++
                continue
            }

            // 5. Bullet lists (- or * )
            if (trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
                val text = trimmed.substring(2).trim()
                blocks.add(MarkdownBlock.BulletItem(text))
                i++
                continue
            }

            // 6. Numbered lists (1. , 2. , etc.)
            val numMatch = Regex("^(\\d+)\\.\\s+(.*)$").find(trimmed)
            if (numMatch != null) {
                val num = numMatch.groupValues[1].toIntOrNull() ?: 1
                val text = numMatch.groupValues[2].trim()
                blocks.add(MarkdownBlock.NumberedItem(num, text))
                i++
                continue
            }

            // 7. Tables (| Col1 | Col2 |)
            if (trimmed.startsWith("|") && trimmed.endsWith("|") && i + 1 < total && lines[i + 1].trim().matches(Regex("^\\|[\\s\\-:\\|]+\\|$"))) {
                val headers = trimmed.split("|").map { it.trim() }.filter { it.isNotEmpty() }
                i += 2 // skip header and divider
                val rows = mutableListOf<List<String>>()
                while (i < total && lines[i].trim().startsWith("|") && lines[i].trim().endsWith("|")) {
                    val cells = lines[i].trim().split("|").map { it.trim() }.filter { it.isNotEmpty() }
                    rows.add(cells)
                    i++
                }
                blocks.add(MarkdownBlock.Table(headers, rows))
                continue
            }

            // 8. Normal Paragraph
            val pLines = mutableListOf<String>()
            while (i < total && lines[i].isNotBlank() &&
                !lines[i].trimStart().startsWith("```") &&
                !lines[i].trim().startsWith("$$") &&
                !lines[i].trim().startsWith("#") &&
                !lines[i].trim().startsWith(">") &&
                !lines[i].trim().startsWith("- ") &&
                !lines[i].trim().startsWith("* ") &&
                !Regex("^(\\d+)\\.\\s+").containsMatchIn(lines[i].trim()) &&
                !(lines[i].trim().startsWith("|") && lines[i].trim().endsWith("|"))
            ) {
                pLines.add(lines[i])
                i++
            }
            if (pLines.isNotEmpty()) {
                blocks.add(MarkdownBlock.Paragraph(pLines.joinToString("\n")))
            }
        }

        return blocks
    }

    /** Parses inline text spans (bold, italic, code, math, links) */
    fun parseInlines(text: String): List<InlineSpan> {
        val spans = mutableListOf<InlineSpan>()
        var idx = 0
        val len = text.length

        while (idx < len) {
            // Display / Inline Math $...$
            if (text[idx] == '$') {
                val end = text.indexOf('$', idx + 1)
                if (end != -1 && end > idx + 1 && !text.substring(idx + 1, end).contains('\n')) {
                    spans.add(InlineSpan.Math(text.substring(idx + 1, end)))
                    idx = end + 1
                    continue
                }
            }

            // Inline code `...`
            if (text[idx] == '`') {
                val end = text.indexOf('`', idx + 1)
                if (end != -1 && !text.substring(idx + 1, end).contains('\n')) {
                    spans.add(InlineSpan.Code(text.substring(idx + 1, end)))
                    idx = end + 1
                    continue
                }
            }

            // Markdown link [text](url)
            if (text[idx] == '[') {
                val closeBracket = text.indexOf(']', idx + 1)
                if (closeBracket != -1 && closeBracket + 1 < len && text[closeBracket + 1] == '(') {
                    val closeParen = text.indexOf(')', closeBracket + 2)
                    if (closeParen != -1) {
                        val linkText = text.substring(idx + 1, closeBracket)
                        val url = text.substring(closeBracket + 2, closeParen).trim()
                        spans.add(InlineSpan.Link(linkText, url))
                        idx = closeParen + 1
                        continue
                    }
                }
            }

            // Bold **...**
            if (text.startsWith("**", idx)) {
                val end = text.indexOf("**", idx + 2)
                if (end != -1) {
                    spans.add(InlineSpan.Bold(text.substring(idx + 2, end)))
                    idx = end + 2
                    continue
                }
            }

            // Italic *...*
            if (text[idx] == '*' && (idx == 0 || text[idx - 1] != '*') && (idx + 1 < len && text[idx + 1] != '*')) {
                val end = text.indexOf('*', idx + 1)
                if (end != -1 && !text.substring(idx + 1, end).contains('\n')) {
                    spans.add(InlineSpan.Italic(text.substring(idx + 1, end)))
                    idx = end + 1
                    continue
                }
            }

            // Accumulate plain characters
            val startPlain = idx
            while (idx < len && text[idx] != '$' && text[idx] != '`' && text[idx] != '[' && !text.startsWith("**", idx) && text[idx] != '*') {
                idx++
            }
            if (idx > startPlain) {
                spans.add(InlineSpan.Plain(text.substring(startPlain, idx)))
            } else {
                spans.add(InlineSpan.Plain(text[idx].toString()))
                idx++
            }
        }

        return spans
    }
}
