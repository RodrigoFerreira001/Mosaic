package dev.catbit.mosaic.client.camera

import com.github.sarxos.webcam.Webcam
import com.github.sarxos.webcam.WebcamPanel
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import java.awt.BorderLayout
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.awt.FlowLayout
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import javax.swing.JButton
import javax.swing.JDialog
import javax.swing.JPanel
import javax.swing.SwingUtilities
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class JvmCameraManager : CameraManager {

    override suspend fun takePicture(): ByteArray? = withContext(Dispatchers.IO) {
        val webcam = Webcam.getDefault() ?: throw IllegalStateException("The computer has no camera available")
        try {
            webcam.open()
            capture(webcam)?.let { image ->
                ByteArrayOutputStream().use { stream ->
                    ImageIO.write(image, "png", stream)
                    stream.toByteArray()
                }
            }
        } finally {
            webcam.close()
        }
    }

    private suspend fun capture(webcam: Webcam): BufferedImage? {
        val picture = CompletableDeferred<BufferedImage?>()
        var dialog: JDialog? = null

        SwingUtilities.invokeLater {
            if (picture.isCompleted) return@invokeLater
            try {
                dialog = cameraDialog(webcam, picture).apply { isVisible = true }
            } catch (e: Exception) {
                picture.completeExceptionally(e)
            }
        }

        return try {
            picture.await()
        } finally {
            picture.cancel()
            SwingUtilities.invokeLater { dialog?.dispose() }
        }
    }

    private fun cameraDialog(webcam: Webcam, picture: CompletableDeferred<BufferedImage?>): JDialog {
        val dialog = JDialog(null as java.awt.Frame?, "Tirar foto", false)
        val panel = WebcamPanel(webcam).apply {
            isFPSDisplayed = false
            isMirrored = true
        }
        val captureButton = JButton("Capturar")
        val cancelButton = JButton("Cancelar")

        captureButton.addActionListener {
            val image = webcam.image
            if (image != null) picture.complete(image)
            else picture.completeExceptionally(IllegalStateException("The camera gave no picture"))
        }
        cancelButton.addActionListener { picture.complete(null) }

        dialog.defaultCloseOperation = JDialog.DISPOSE_ON_CLOSE
        dialog.addWindowListener(object : WindowAdapter() {
            override fun windowClosed(e: WindowEvent) {
                picture.complete(null)
            }
        })
        dialog.layout = BorderLayout()
        dialog.add(panel, BorderLayout.CENTER)
        dialog.add(JPanel(FlowLayout()).apply { add(captureButton); add(cancelButton) }, BorderLayout.SOUTH)
        dialog.pack()
        dialog.setLocationRelativeTo(null)
        return dialog
    }
}
