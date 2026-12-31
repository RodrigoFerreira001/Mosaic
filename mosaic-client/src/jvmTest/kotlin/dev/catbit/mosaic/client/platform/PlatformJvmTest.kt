package dev.catbit.mosaic.client.platform

import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Assume.assumeTrue

class PlatformJvmTest {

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
}
