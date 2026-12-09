package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink.percentDecode

internal object PercentEncoding {

    private const val UNRESERVED = "-_.~"
    private const val HEX = "0123456789ABCDEF"

    fun encode(text: String): String = buildString {
        text.encodeToByteArray().forEach { byte ->
            val value = byte.toInt() and 0xFF
            val char = value.toChar()
            if (value < 0x80 && (char.isLetterOrDigit() || char in UNRESERVED)) {
                append(char)
            } else {
                append('%').append(HEX[value shr 4]).append(HEX[value and 0xF])
            }
        }
    }

    fun decode(text: String): String = percentDecode(text, plusAsSpace = false)
}
