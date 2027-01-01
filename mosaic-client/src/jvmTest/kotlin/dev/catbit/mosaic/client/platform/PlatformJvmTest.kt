package dev.catbit.mosaic.client.platform

import dev.catbit.mosaic.test.testCase
import java.awt.GraphicsEnvironment
import java.io.File
import java.util.Locale
import java.util.TimeZone
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Assume.assumeTrue

class PlatformJvmTest {

    private val system = System.getProperty("os.name")

    private val locale = Locale.getDefault()

    private val zone = TimeZone.getDefault()

    @AfterTest
    fun restoreTheMachine() {
        System.setProperty("os.name", system)
        Locale.setDefault(locale)
        TimeZone.setDefault(zone)
    }

    /** What the real Linux behind the test says, or nothing known when it is not one. */
    private val linuxModel = File("/sys/devices/virtual/dmi/id/product_name").takeIf { it.canRead() }?.readText()?.trim()?.ifBlank { null }
        ?: "Unknown JVM Device"

    private val isMac = System.getProperty("os.name").lowercase().contains("mac")

    private fun read(vararg command: String): String = ProcessBuilder(*command)
        .redirectError(ProcessBuilder.Redirect.DISCARD)
        .start()
        .let { process -> process.inputStream.bufferedReader().use { it.readText() }.trim().also { process.waitFor() } }

    @Test
    fun `the device name is the machine's model`() = testCase {
        whenever { assumeTrue("reads the model with sysctl", isMac) }

        then { assertEquals(read("sysctl", "-n", "hw.model"), Platform.device) }
    }

    @Test
    fun `dark mode follows the system appearance`() = testCase {
        given { assumeTrue("reads the appearance with defaults", isMac) }

        val dark = whenever { read("defaults", "read", "-g", "AppleInterfaceStyle").contains("dark", ignoreCase = true) }

        then { assertEquals("$dark", Platform.darkMode) }
    }

    @Test
    fun `the device name and dark mode have a value on every system`() = testCase {
        val (device, darkMode) = whenever { Platform.device to Platform.darkMode }

        then {
            assertTrue(device.isNotBlank())
            assertTrue(darkMode in setOf("true", "false"), darkMode)
        }
    }

    @Test
    fun `each system is asked with a command of its own`() = testCase {
        val systems = given {
            mapOf(
                "Windows 11" to ("ThinkPad X1" to "true"),
                "Linux" to (linuxModel to "true"),
                "FreeBSD" to ("Unknown JVM Device" to "false")
            )
        }

        forEachCase(systems) { (name, answers) ->
            given { System.setProperty("os.name", name) }

            val shown = whenever { Platform.device to Platform.darkMode }

            then { assertEquals(answers, shown) }
        }
    }

    @Test
    fun `the language and the timezone are the ones of the machine`() = testCase {
        given {
            Locale.setDefault(Locale.forLanguageTag("pt-BR"))
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"))
        }

        val shown = whenever { Platform.locale to Platform.timezone }

        then { assertEquals("pt-BR" to "+05:30|Asia/Kolkata", shown) }
    }

    @Test
    fun `the screen is measured unless there is none`() = testCase {
        val shown = whenever { Platform.screenSize to Platform.screenDensity }

        then {
            val (size, density) = shown
            val shapes = if (GraphicsEnvironment.isHeadless()) "unknown" to "unknown" else "\\d+x\\d+" to "\\d+\\.\\d+"
            assertTrue(Regex(shapes.first).matches(size), size)
            assertTrue(Regex(shapes.second).matches(density), density)
        }
    }

    @Test
    fun `the system is named with its version`() = testCase {
        val system = whenever { listOf(Platform.name, Platform.osVersion) }

        then {
            assertEquals(listOf("Jvm", System.getProperty("os.version")), system)
            assertEquals(emptyMap(), Platform.extraInfo)
        }
    }
}
