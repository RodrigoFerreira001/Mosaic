package dev.catbit.mosaic.client.platform

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlatformJvmTest {

    private val isMac = System.getProperty("os.name").lowercase().contains("mac")

    private fun read(vararg command: String): String = ProcessBuilder(*command)
        .redirectError(ProcessBuilder.Redirect.DISCARD)
        .start()
        .let { process -> process.inputStream.bufferedReader().use { it.readText() }.trim().also { process.waitFor() } }

    @Test
    fun `the device name is the machine's model`() {
        assertTrue(Platform.device.isNotBlank())
        if (isMac) assertEquals(read("sysctl", "-n", "hw.model"), Platform.device)
    }

    @Test
    fun `dark mode follows the system appearance`() {
        assertTrue(Platform.darkMode == "true" || Platform.darkMode == "false")
        if (isMac) {
            val dark = read("defaults", "read", "-g", "AppleInterfaceStyle").contains("dark", ignoreCase = true)
            assertEquals(dark.toString(), Platform.darkMode)
        }
    }
}
