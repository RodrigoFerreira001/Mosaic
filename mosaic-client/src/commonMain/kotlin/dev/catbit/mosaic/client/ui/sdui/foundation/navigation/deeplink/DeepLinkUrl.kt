package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink

/**
 * A link reduced to what pattern matching looks at: decoded path segments and decoded query values.
 * Scheme, host, fragment, leading and trailing slashes and empty segments are dropped.
 */
internal data class DeepLinkUrl(
    val segments: List<String>,
    val query: Map<String, String>,
) {
    companion object {
        fun parse(link: String): DeepLinkUrl {
            val withoutFragment = link.substringBefore('#')
            val schemeEnd = withoutFragment.indexOf("://")
            val target = if (schemeEnd < 0) {
                withoutFragment
            } else {
                val afterScheme = withoutFragment.substring(schemeEnd + 3)
                val pathStart = afterScheme.indexOfAny(charArrayOf('/', '?'))
                if (pathStart < 0) "" else afterScheme.substring(pathStart)
            }
            val path = target.substringBefore('?')
            val query = target.substringAfter('?', "")
            return DeepLinkUrl(
                segments = path.split('/').filter { it.isNotEmpty() }.map { percentDecode(it, plusAsSpace = false) },
                query = query.split('&').filter { it.isNotEmpty() }.associate { pair ->
                    percentDecode(pair.substringBefore('='), plusAsSpace = true) to
                        percentDecode(pair.substringAfter('=', ""), plusAsSpace = true)
                }
            )
        }
    }
}

internal fun percentDecode(text: String, plusAsSpace: Boolean): String {
    if ('%' !in text && !(plusAsSpace && '+' in text)) return text
    val bytes = ArrayList<Byte>(text.length)
    var index = 0
    while (index < text.length) {
        val char = text[index]
        val escaped = if (char == '%' && index + 2 < text.length) text.substring(index + 1, index + 3).toIntOrNull(16) else null
        when {
            escaped != null -> {
                bytes.add(escaped.toByte())
                index += 3
            }
            char == '+' && plusAsSpace -> {
                bytes.add(' '.code.toByte())
                index++
            }
            else -> {
                var end = index + 1
                while (end < text.length && text[end] != '%' && !(plusAsSpace && text[end] == '+')) end++
                bytes.addAll(text.substring(index, end).encodeToByteArray().toList())
                index = end
            }
        }
    }
    return bytes.toByteArray().decodeToString()
}
