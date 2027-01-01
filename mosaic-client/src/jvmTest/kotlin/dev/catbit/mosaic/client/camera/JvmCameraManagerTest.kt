package dev.catbit.mosaic.client.camera

import com.github.sarxos.webcam.Webcam
import com.github.sarxos.webcam.WebcamDevice
import com.github.sarxos.webcam.WebcamDriver
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.Assume.assumeFalse
import java.awt.Component
import java.awt.Container
import java.awt.Dimension
import java.awt.event.WindowEvent
import java.awt.GraphicsEnvironment
import java.awt.image.BufferedImage
import java.awt.Window
import java.io.ByteArrayInputStream
import java.util.Locale
import javax.imageio.ImageIO
import javax.swing.JButton
import javax.swing.JDialog
import javax.swing.SwingUtilities
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.Test

/** The webcam is a fake one that shows red; the window of the camera is real, and open for an instant. */
class JvmCameraManagerTest {

    private class RedWebcam(private val failure: String? = null, private val sizeFailure: String? = null) : WebcamDevice {
        private var open = false
        private val size = Dimension(64, 48)

        override fun getName() = "red"
        override fun getResolutions() = arrayOf(size)
        override fun getResolution() = if (open && sizeFailure != null) error(sizeFailure) else size
        override fun setResolution(size: Dimension) = Unit
        override fun getImage() = BufferedImage(64, 48, BufferedImage.TYPE_INT_RGB).apply {
            createGraphics().run {
                color = java.awt.Color.RED
                fillRect(0, 0, 64, 48)
            }
        }
        override fun open() {
            failure?.let { error(it) }
            open = true
        }
        override fun close() {
            open = false
        }
        override fun dispose() = Unit
        override fun isOpen() = open
    }

    private fun connect(vararg webcams: WebcamDevice) = Webcam.setDriver(object : WebcamDriver {
        override fun getDevices() = webcams.toList()
        override fun isThreadSafe() = true
    })

    private val systemLocale = Locale.getDefault()

    @AfterTest
    fun disconnect() {
        Webcam.resetDriver()
        Locale.setDefault(systemLocale)
    }

    private fun dialogs() = Window.getWindows().filterIsInstance<JDialog>().filter { it.isShowing }

    private fun Component.buttons(): List<JButton> =
        if (this is JButton) listOf(this) else (this as? Container)?.components.orEmpty().flatMap { it.buttons() }

    /** Opens the camera and does [action] to its window, with real time, as the window lives on a thread of its own. */
    private suspend fun <T> withTheWindow(action: suspend CoroutineScope.(JDialog, Deferred<ByteArray?>) -> T): T = withContext(Dispatchers.Default) {
        withTimeout(10_000) {
            val picture = async { JvmCameraManager().takePicture() }
            while (dialogs().isEmpty()) delay(10)
            action(dialogs().single(), picture).also { while (dialogs().isNotEmpty()) delay(10) }
        }
    }

    private suspend fun pressing(index: Int) = withTheWindow { dialog, picture ->
        SwingUtilities.invokeLater { dialog.contentPane.buttons()[index].doClick() }
        picture.await()
    }

    @Test
    fun thePictureIsWhatTheWebcamShowsAndTheWebcamIsTurnedOff() = coroutineTestCase {
        val webcam = given {
            assumeFalse("needs a screen", GraphicsEnvironment.isHeadless())
            RedWebcam().also { connect(it) }
        }

        val picture = whenever { pressing(0) }

        then {
            val image = ImageIO.read(ByteArrayInputStream(assertNotNull(picture)))
            assertEquals(listOf(64, 48, 0xFFFF0000.toInt()), listOf(image.width, image.height, image.getRGB(32, 24)))
            assertEquals(false, webcam.isOpen)
        }
    }

    @Test
    fun leavingTheWindowInAnyWayGivesNoPictureAndTurnsTheWebcamOff() = coroutineTestCase {
        val webcam = given {
            assumeFalse("needs a screen", GraphicsEnvironment.isHeadless())
            RedWebcam().also { connect(it) }
        }

        case("its button") {
            val picture = whenever { pressing(1) }

            then {
                assertNull(picture)
                assertEquals(false, webcam.isOpen)
            }
        }

        case("closing the window") {
            val picture = whenever {
                withTheWindow { dialog, picture ->
                    SwingUtilities.invokeLater { dialog.dispatchEvent(WindowEvent(dialog, WindowEvent.WINDOW_CLOSING)) }
                    picture.await()
                }
            }

            then {
                assertNull(picture)
                assertEquals(false, webcam.isOpen)
            }
        }
    }

    @Test
    fun anEventCancelledWhileTheWindowIsOpenClosesIt() = coroutineTestCase {
        val webcam = given {
            assumeFalse("needs a screen", GraphicsEnvironment.isHeadless())
            RedWebcam().also { connect(it) }
        }

        whenever { withTheWindow { _, picture -> picture.cancelAndJoin() } }

        then {
            assertEquals(emptyList(), dialogs())
            assertEquals(false, webcam.isOpen)
        }
    }

    @Test
    fun aComputerWithoutAWebcamFails() = coroutineTestCase {
        given { connect() }

        val failure = whenever { failureOf { JvmCameraManager().takePicture() } }

        then { assertEquals("The computer has no camera available", failure?.message) }
    }

    @Test
    fun aWebcamThatDoesNotOpenFails() = coroutineTestCase {
        given { connect(RedWebcam(failure = "busy")) }

        val failure = whenever { failureOf { JvmCameraManager().takePicture() } }

        then { assertEquals(true, generateSequence(failure) { it.cause }.any { it.message == "busy" }, "$failure") }
    }

    @Test
    fun aWindowThatCannotBeBuiltFailsAndTurnsTheWebcamOff() = coroutineTestCase {
        val webcam = given { RedWebcam(sizeFailure = "no size") }

        given { connect(webcam) }

        val failure = whenever { failureOf { JvmCameraManager().takePicture() } }

        then {
            assertEquals(true, generateSequence(failure) { it.cause }.any { it.message == "no size" }, "$failure")
            assertEquals(false, webcam.isOpen)
        }
    }

    @Test
    fun theWindowSpeaksTheLanguageOfTheSystemAndEnglishForTheOthers() = coroutineTestCase {
        given {
            assumeFalse("needs a screen", GraphicsEnvironment.isHeadless())
            connect(RedWebcam())
        }
        val texts = given {
            mapOf(
                "en-US" to listOf("Take a photo", "Capture", "Cancel"),
                "pt-BR" to listOf("Tirar foto", "Capturar", "Cancelar"),
                "es-ES" to listOf("Hacer una foto", "Capturar", "Cancelar"),
                "ja-JP" to listOf("Take a photo", "Capture", "Cancel")
            )
        }

        forEachCase(texts) { (locale, expected) ->
            given { Locale.setDefault(Locale.forLanguageTag(locale)) }

            val shown = whenever {
                withTheWindow { dialog, picture ->
                    val shown = listOf(dialog.title) + dialog.contentPane.buttons().map { it.text }
                    SwingUtilities.invokeLater { dialog.dispose() }
                    picture.await()
                    shown
                }
            }

            then { assertEquals(expected, shown) }
        }
    }
}
