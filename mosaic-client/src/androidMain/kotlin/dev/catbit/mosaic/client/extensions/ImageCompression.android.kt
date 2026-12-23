package dev.catbit.mosaic.client.extensions

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.os.Build
import androidx.compose.ui.unit.IntSize
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import androidx.core.graphics.createBitmap

internal actual fun decodeImage(
    bytes: ByteArray,
    targetSize: (IntSize) -> IntSize
): EncodableImage {
    val stored = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        .also { BitmapFactory.decodeByteArray(bytes, 0, bytes.size, it) }
        .let { IntSize(it.outWidth, it.outHeight) }
    require(stored.width > 0 && stored.height > 0) { "The image could not be decoded" }

    val exif = ExifInterface(bytes.inputStream())
    val sideways = exif.rotationDegrees % 180 != 0
    val target = targetSize(stored.transposedIf(sideways))

    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(stored, target.transposedIf(sideways)) }
    val decoded = requireNotNull(BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)) { "The image could not be decoded" }

    val upright = IntSize(decoded.width, decoded.height).transposedIf(sideways)
    val matrix = Matrix().apply {
        postTranslate(-decoded.width / 2f, -decoded.height / 2f)
        if (exif.isFlipped) postScale(-1f, 1f)
        postRotate(exif.rotationDegrees.toFloat())
        postScale(target.width.toFloat() / upright.width, target.height.toFloat() / upright.height)
        postTranslate(target.width / 2f, target.height / 2f)
    }
    val final = createBitmap(target.width, target.height)
    Canvas(final).drawBitmap(decoded, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
    decoded.recycle()
    return BitmapEncodableImage(final)
}

private fun IntSize.transposedIf(condition: Boolean) = if (condition) IntSize(height, width) else this

private fun sampleSize(stored: IntSize, target: IntSize): Int {
    var sampleSize = 1
    while (stored.width / (sampleSize * 2) >= target.width && stored.height / (sampleSize * 2) >= target.height) sampleSize *= 2
    return sampleSize
}

private class BitmapEncodableImage(private val bitmap: Bitmap) : EncodableImage {

    override fun toWebP(quality: Int): ByteArray = ByteArrayOutputStream().use { output ->
        @Suppress("DEPRECATION")
        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Bitmap.CompressFormat.WEBP_LOSSY else Bitmap.CompressFormat.WEBP
        check(bitmap.compress(format, quality, output)) { "Failed to encode the image to WebP" }
        output.toByteArray()
    }

    override fun close() = bitmap.recycle()
}
