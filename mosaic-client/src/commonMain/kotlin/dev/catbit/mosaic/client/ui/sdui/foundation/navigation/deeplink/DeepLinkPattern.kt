package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink

import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser.PercentEncoding

/** Argument types a pattern placeholder can declare, as in `{id:int}`. */
internal enum class PlaceholderType(val wireName: String) {
    STRING("string"),
    INT("int"),
    LONG("long"),
    DOUBLE("double"),
    BOOLEAN("boolean");

    fun parse(value: String): Any? = when (this) {
        STRING -> value
        INT -> value.toIntOrNull()
        LONG -> value.toLongOrNull()
        DOUBLE -> value.toDoubleOrNull()?.takeIf { it.isFinite() }
        BOOLEAN -> value.toBooleanStrictOrNull()
    }

    companion object {
        fun fromWireName(name: String) = entries.firstOrNull { it.wireName == name }
    }
}

internal sealed interface PatternPart {
    data class Literal(val text: String) : PatternPart
    data class Placeholder(val name: String, val type: PlaceholderType) : PatternPart
}

/** The outcome of matching a link against one pattern: how specific the pattern was and what it captured. */
internal data class PatternMatch(
    val literalCount: Int,
    val captureCount: Int,
    val arguments: Map<String, Any>,
)

/**
 * A parsed deep link pattern: path parts and query parts, each a literal or a `{name}` /
 * `{name:type}` placeholder. Parts must be whole segments or whole query values; anything else is a
 * literal.
 */
internal class DeepLinkPattern private constructor(
    private val path: List<PatternPart>,
    private val query: Map<String, PatternPart>,
) {

    fun match(link: DeepLinkUrl): PatternMatch? {
        if (link.segments.size != path.size) return null
        val arguments = LinkedHashMap<String, Any>()
        var literals = 0
        var captures = 0

        fun accept(part: PatternPart, value: String): Boolean = when (part) {
            is PatternPart.Literal -> (part.text == value).also { if (it) literals++ }
            is PatternPart.Placeholder -> {
                val parsed = if (value.isEmpty()) null else part.type.parse(value)
                (parsed != null).also {
                    if (it) {
                        arguments[part.name] = parsed!!
                        captures++
                    }
                }
            }
        }

        path.forEachIndexed { index, part -> if (!accept(part, link.segments[index])) return null }
        query.forEach { (key, part) ->
            val value = link.query[key] ?: return null
            if (!accept(part, value)) return null
        }
        return PatternMatch(literals, captures, arguments)
    }

    /**
     * Writes the link this pattern stands for, with every placeholder replaced by its value in
     * [arguments].
     *
     * @return the link, or `null` when a placeholder has no value of its type in [arguments].
     */
    fun fill(arguments: Map<String, Any>): String? {
        fun valueOf(part: PatternPart): String? = when (part) {
            is PatternPart.Literal -> part.text
            is PatternPart.Placeholder -> arguments[part.name]
                ?.toString()
                ?.takeIf { part.type.parse(it) != null }
                ?.let { PercentEncoding.encode(it) }
        }
        val segments = path.map { valueOf(it) ?: return null }
        val pairs = query.map { (key, part) -> PercentEncoding.encode(key) + "=" + (valueOf(part) ?: return null) }
        return segments.joinToString("/") + if (pairs.isEmpty()) "" else pairs.joinToString("&", prefix = "?")
    }

    companion object {

        /** Parses [raw]; `null` when a placeholder declares a type that does not exist. */
        fun parse(raw: String): DeepLinkPattern? {
            val url = DeepLinkUrl.parse(raw)
            val rawQuery = raw.substringBefore('#').substringAfter('?', "")
            val path = url.segments.map { parsePart(it) ?: return null }
            val query = LinkedHashMap<String, PatternPart>()
            rawQuery.split('&').filter { it.isNotEmpty() }.forEach { pair ->
                val key = percentDecode(pair.substringBefore('='), plusAsSpace = true)
                query[key] = parsePart(pair.substringAfter('=', "")) ?: return null
            }
            return DeepLinkPattern(path, query)
        }

        private fun parsePart(text: String): PatternPart? {
            if (!(text.startsWith("{") && text.endsWith("}") && text.length > 2)) return PatternPart.Literal(text)
            val inner = text.substring(1, text.length - 1)
            val name = inner.substringBefore(':')
            if (name.isEmpty()) return PatternPart.Literal(text)
            val typeName = inner.substringAfter(':', "string")
            val type = PlaceholderType.fromWireName(typeName) ?: return null
            return PatternPart.Placeholder(name, type)
        }
    }
}
