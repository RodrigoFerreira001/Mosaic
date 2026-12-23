package dev.catbit.mosaic.client.extensions

import androidx.compose.ui.unit.IntSize
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface
import org.jetbrains.skia.impl.use

internal actual fun decodeImage(
    bytes: ByteArray,
    targetSize: (IntSize) -> IntSize
): EncodableImage = Image.makeFromEncoded(bytes).use { original ->
    val target = targetSize(IntSize(original.width, original.height))

    Surface.makeRaster(ImageInfo.makeS32(target.width, target.height, ColorAlphaType.PREMUL)).use { surface ->
        surface.canvas.drawImageRect(
            image = original,
            src = Rect.makeWH(original.width.toFloat(), original.height.toFloat()),
            dst = Rect.makeWH(target.width.toFloat(), target.height.toFloat()),
            samplingMode = FilterMipmap(FilterMode.LINEAR, MipmapMode.LINEAR),
            paint = null,
            strict = true
        )
        SkiaEncodableImage(surface.makeImageSnapshot())
    }
}

private class SkiaEncodableImage(private val image: Image) : EncodableImage {

    override fun toWebP(quality: Int): ByteArray =
        checkNotNull(image.encodeToData(EncodedImageFormat.WEBP, quality)) { "Failed to encode the image to WebP" }.use { it.bytes }

    override fun close() = image.close()
}
