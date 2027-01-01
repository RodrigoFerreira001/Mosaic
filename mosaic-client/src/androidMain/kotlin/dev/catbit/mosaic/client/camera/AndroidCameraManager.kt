package dev.catbit.mosaic.client.camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred

class AndroidCameraManager(private val activityProvider: () -> ComponentActivity) : CameraManager {

    override suspend fun takePicture(): ByteArray? {
        val activity = activityProvider()
        val deferred = CompletableDeferred<Boolean>()
        val key = "mosaic_camera_${UUID.randomUUID()}"

        val outputDir = File(activity.cacheDir, "mosaic_camera").apply { mkdirs() }
        val outputFile = File(outputDir, "${UUID.randomUUID()}.jpg")
        val outputUri = FileProvider.getUriForFile(
            activity,
            "${activity.packageName}.mosaicfileprovider",
            outputFile
        )

        lateinit var launcher: ActivityResultLauncher<Uri>
        launcher = activity.activityResultRegistry.register(key, ActivityResultContracts.TakePicture()) { success ->
            launcher.unregister()
            // Nobody waits for the photo of a cancelled event, and the camera writes it all the same.
            if (!deferred.complete(success)) outputFile.delete()
        }

        try {
            launcher.launch(outputUri)
        } catch (e: Exception) {
            launcher.unregister()
            outputFile.delete()
            throw e
        }

        val success = try {
            deferred.await()
        } catch (e: CancellationException) {
            deferred.cancel()
            outputFile.delete()
            throw e
        }

        return try {
            if (success) readAsPng(outputFile) else null
        } finally {
            outputFile.delete()
        }
    }

    private fun readAsPng(file: File): ByteArray {
        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            ?: throw IllegalStateException("The photo the camera returned cannot be read")
        return ByteArrayOutputStream().use { stream ->
            bitmap.toExifOrientation(file).compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.toByteArray()
        }
    }

    private fun Bitmap.toExifOrientation(file: File): Bitmap {
        val matrix = Matrix()
        when (ExifInterface(file.absolutePath).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            else -> return this
        }
        return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
    }
}
