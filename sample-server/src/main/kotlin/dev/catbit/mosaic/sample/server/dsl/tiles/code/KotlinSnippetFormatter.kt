package dev.catbit.mosaic.sample.server.dsl.tiles.code

object KotlinSnippetFormatter {

    private const val MAX_WIDTH = 100
    private const val INDENT = 4

    private sealed interface Node

    private class Text(val value: String) : Node

    private class Group(val open: Char, val close: Char, val items: List<List<Node>>) : Node {
        val isBlock get() = open == '{'
        val separator get() = if (isBlock) ';' else ','
    }

    fun format(code: String): String = code.lines().flatMap { formatLine(it) }.joinToString("\n")

    private fun formatLine(line: String): List<String> {
        val body = line.trim()
        if (body.isEmpty() || body.startsWith("//") || body.startsWith("*") || body.startsWith("/*")) return listOf(line)
        if (line.length <= MAX_WIDTH && !hasStatementSeparator(body)) return listOf(line)
        val indent = line.length - line.trimStart().length
        val statements = Parser(body).parseRoot()
        return statements.flatMap { layout(it, indent, "") }
    }

    private fun hasStatementSeparator(body: String): Boolean {
        var i = 0
        while (i < body.length) {
            val c = body[i]
            if (c == '"') i = skipString(body, i) else if (c == ';') return true
            i++
        }
        return false
    }

    private fun skipString(source: String, start: Int): Int {
        var i = start + 1
        while (i < source.length && source[i] != '"') {
            if (source[i] == '\\') i++
            i++
        }
        return minOf(i, source.length - 1)
    }

    private class Parser(private val source: String) {
        private var position = 0

        fun parseRoot(): List<List<Node>> {
            val statements = mutableListOf<List<Node>>()
            var current = mutableListOf<Node>()
            val text = StringBuilder()
            fun flush() {
                if (text.isNotEmpty()) current += Text(text.toString())
                text.clear()
            }
            while (position < source.length) {
                val c = source[position]
                when {
                    c == '"' -> appendString(text)
                    c in "([{" -> {
                        flush()
                        current += parseGroup()
                    }
                    c == ';' -> {
                        flush()
                        trimmed(current).let { if (it.isNotEmpty()) statements += listOf(it) }
                        current = mutableListOf()
                        position++
                    }
                    else -> {
                        text.append(c)
                        position++
                    }
                }
            }
            flush()
            trimmed(current).let { if (it.isNotEmpty()) statements += listOf(it) }
            return statements
        }

        private fun appendString(text: StringBuilder) {
            val end = skipString(source, position)
            text.append(source, position, end + 1)
            position = end + 1
        }

        private fun parseGroup(): Node {
            val start = position
            val open = source[position]
            val close = when (open) {
                '(' -> ')'
                '[' -> ']'
                else -> '}'
            }
            val separator = if (open == '{') ';' else ','
            position++
            val items = mutableListOf<List<Node>>()
            var current = mutableListOf<Node>()
            val text = StringBuilder()
            fun flush() {
                if (text.isNotEmpty()) current += Text(text.toString())
                text.clear()
            }
            while (position < source.length) {
                val c = source[position]
                when {
                    c == close -> {
                        flush()
                        trimmed(current).let { if (it.isNotEmpty()) items += listOf(it) }
                        position++
                        return Group(open, close, items)
                    }
                    c == '"' -> appendString(text)
                    c in "([{" -> {
                        flush()
                        current += parseGroup()
                    }
                    c == separator -> {
                        flush()
                        trimmed(current).let { if (it.isNotEmpty()) items += listOf(it) }
                        current = mutableListOf()
                        position++
                    }
                    else -> {
                        text.append(c)
                        position++
                    }
                }
            }
            val raw = source.substring(start)
            position = source.length
            return Text(raw)
        }
    }

    private fun trimmed(nodes: List<Node>): List<Node> {
        val result = nodes.toMutableList()
        (result.firstOrNull() as? Text)?.let { result[0] = Text(it.value.trimStart()) }
        (result.lastOrNull() as? Text)?.let { result[result.lastIndex] = Text(it.value.trimEnd()) }
        return result.filter { !(it is Text && it.value.isEmpty()) }
    }

    private fun hasMultiStatementBlock(node: Node): Boolean = node is Group &&
        (node.isBlock && node.items.size > 1 || node.items.any { item -> item.any { hasMultiStatementBlock(it) } })

    private fun flat(node: Node): String = when (node) {
        is Text -> node.value
        is Group -> when {
            node.items.isEmpty() -> if (node.isBlock) "{ }" else "${node.open}${node.close}"
            node.isBlock -> "{ " + node.items.joinToString("; ") { flatItem(it) } + " }"
            else -> node.open + node.items.joinToString(", ") { flatItem(it) } + node.close
        }
    }

    private fun flatItem(nodes: List<Node>) = nodes.joinToString("") { flat(it) }

    private fun layout(nodes: List<Node>, indent: Int, trailing: String): List<String> {
        val lines = mutableListOf<String>()
        var current = StringBuilder(" ".repeat(indent))
        nodes.forEachIndexed { index, node ->
            when (node) {
                is Text -> current.append(node.value)
                is Group -> {
                    val flatGroup = flat(node)
                    val tail = textAfter(nodes, index + 1) + trailing.length
                    val takesParameters = node.isBlock && node.items.firstOrNull()?.firstOrNull()
                        ?.let { it is Text && it.value.contains("->") } == true
                    val tooLong = current.length + flatGroup.length + tail > MAX_WIDTH
                    val mustBreak = node.items.isNotEmpty() && !takesParameters &&
                        (tooLong || hasMultiStatementBlock(node))
                    if (!mustBreak) {
                        current.append(flatGroup)
                    } else {
                        current.append(node.open)
                        lines += current.toString()
                        node.items.forEachIndexed { itemIndex, item ->
                            val suffix = if (!node.isBlock && itemIndex < node.items.lastIndex) "," else ""
                            lines += layout(item, indent + INDENT, suffix)
                        }
                        current = StringBuilder(" ".repeat(indent) + node.close)
                    }
                }
            }
        }
        current.append(trailing)
        lines += current.toString()
        return lines
    }

    private fun textAfter(nodes: List<Node>, from: Int): Int {
        var length = 0
        for (i in from until nodes.size) {
            val node = nodes[i]
            if (node is Text) length += node.value.length else return length + 1
        }
        return length
    }
}
