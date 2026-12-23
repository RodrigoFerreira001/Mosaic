package dev.catbit.mosaic.client.test.support

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.io.encoding.Base64

/**
 * A real [width] x [height] PNG with a different color in almost every pixel, so that re-encoding it
 * at a lower quality or a smaller size shows in the number of bytes.
 */
fun testPng(width: Int, height: Int): ByteArray {
    var seed = 7
    return png(width, height) {
        seed = seed * 1_103_515_245 + 12_345
        (seed ushr 16).toByte()
    }
}

/** A real [width] x [height] PNG whose pixel at x, y has exactly the color [colorAt] gives. */
fun colorPng(width: Int, height: Int, colorAt: (x: Int, y: Int) -> Color): ByteArray = png(width, height) { index ->
    val pixel = index / 3
    val color = colorAt(pixel % width, pixel / width).toArgb()
    (color ushr (16 - 8 * (index % 3))).toByte()
}

private fun png(width: Int, height: Int, sample: (index: Int) -> Byte): ByteArray {
    val rows = ByteArray((width * 3 + 1) * height)
    var next = 0
    for (index in rows.indices) if (index % (width * 3 + 1) != 0) rows[index] = sample(next++)
    return byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10) +
        pngChunk("IHDR", bigEndian(width) + bigEndian(height) + byteArrayOf(8, 2, 0, 0, 0)) +
        pngChunk("IDAT", zlibStored(rows)) +
        pngChunk("IEND", ByteArray(0))
}

private fun bigEndian(value: Int) = ByteArray(4) { (value ushr (24 - 8 * it)).toByte() }

private fun pngChunk(type: String, data: ByteArray): ByteArray {
    val body = type.encodeToByteArray() + data
    return bigEndian(data.size) + body + bigEndian(crc32(body))
}

private fun crc32(bytes: ByteArray): Int {
    var crc = -1
    for (byte in bytes) {
        crc = crc xor (byte.toInt() and 0xFF)
        repeat(8) { crc = if (crc and 1 != 0) (crc ushr 1) xor 0xEDB88320.toInt() else crc ushr 1 }
    }
    return crc.inv()
}

private fun zlibStored(data: ByteArray): ByteArray {
    val blocks = data.toList().chunked(65_535)
    val stored = blocks.flatMapIndexed { index, block ->
        val size = block.size
        listOf<Byte>(
            if (index == blocks.lastIndex) 1 else 0,
            size.toByte(), (size ushr 8).toByte(), size.inv().toByte(), (size.inv() ushr 8).toByte()
        ) + block
    }
    var a = 1
    var b = 0
    for (byte in data) {
        a = (a + (byte.toInt() and 0xFF)) % 65_521
        b = (b + a) % 65_521
    }
    return byteArrayOf(0x78, 0x01) + stored.toByteArray() + bigEndian((b shl 16) or a)
}

private val jpeg = Base64.decode(
        "/9j/4AAQSkZJRgABAQAASABIAAD/wAARCAAQACADASIAAhEBAxEB/8QAHwAAAQUBAQEBAQEAAAAAAAAAAAECAwQFBgcICQoL/8QAtRAAAgEDAwIEAwUFBAQA" +
        "AAF9AQIDAAQRBRIhMUEGE1FhByJxFDKBkaEII0KxwRVS0fAkM2JyggkKFhcYGRolJicoKSo0NTY3ODk6Q0RFRkdISUpTVFVWV1hZWmNkZWZnaGlqc3R1dnd4" +
        "eXqDhIWGh4iJipKTlJWWl5iZmqKjpKWmp6ipqrKztLW2t7i5usLDxMXGx8jJytLT1NXW19jZ2uHi4+Tl5ufo6erx8vP09fb3+Pn6/8QAHwEAAwEBAQEBAQEB" +
        "AQAAAAAAAAECAwQFBgcICQoL/8QAtREAAgECBAQDBAcFBAQAAQJ3AAECAxEEBSExBhJBUQdhcRMiMoEIFEKRobHBCSMzUvAVYnLRChYkNOEl8RcYGRomJygp" +
        "KjU2Nzg5OkNERUZHSElKU1RVVldYWVpjZGVmZ2hpanN0dXZ3eHl6goOEhYaHiImKkpOUlZaXmJmaoqOkpaanqKmqsrO0tba3uLm6wsPExcbHyMnK0tPU1dbX" +
        "2Nna4uPk5ebn6Onq8vP09fb3+Pn6/9sAQwACAgICAgIEAgIEBgQEBAYIBgYGBggKCAgICAgKDAoKCgoKCgwMDAwMDAwMDg4ODg4OEBAQEBASEhISEhISEhIS" +
        "/9sAQwEDAwMFBAUIBAQIEw0LDRMTExMTExMTExMTExMTExMTExMTExMTExMTExMTExMTExMTExMTExMTExMTExMTExMT/90ABAAC/9oADAMBAAIRAxEAPwD4" +
        "vor5Dor9w/4ky/6nf/lv/wDdj+jf+Js/+pR/5X/+4hRRRX9xH8dH/9k="
)

/** A 32 x 16 JPEG, blue with a red top-left quarter as stored, that asks to be shown with the EXIF [orientation]. */
fun testJpeg(orientation: Int): ByteArray {
    val exif = "Exif".encodeToByteArray() + byteArrayOf(0, 0) +
        "MM".encodeToByteArray() + byteArrayOf(0, 42, 0, 0, 0, 8, 0, 1, 0x01, 0x12, 0, 3, 0, 0, 0, 1, 0, orientation.toByte(), 0, 0, 0, 0, 0, 0)
    val app1 = byteArrayOf(-1, 0xE1.toByte(), 0, (exif.size + 2).toByte()) + exif
    return jpeg.copyOfRange(0, 2) + app1 + jpeg.copyOfRange(2, jpeg.size)
}
