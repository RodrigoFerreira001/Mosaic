package dev.catbit.mosaic.gradle.pwa

import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MosaicPwaGeneratorTest {

    private fun options(themeColor: String) = PwaOptions(
        name = "App",
        shortName = "App",
        description = null,
        themeColor = themeColor,
        backgroundColor = "#FFFFFF",
        display = "standalone",
        crossOriginIsolation = true,
    )

    @Test
    fun generatingAgainReplacesThePreviousInjectionInsteadOfStackingIt() {
        val distribution = createTempDirectory("pwa-generator").toFile()
        File(distribution, "index.html").writeText("<html><head><title>x</title></head><body></body></html>")
        val icon = File(distribution.parentFile, "pwa-generator-icon.png")
        ImageIO.write(BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB), "png", icon)

        MosaicPwaGenerator.generate(distribution, icon, options("#111111"))
        MosaicPwaGenerator.generate(distribution, icon, options("#222222"))

        val index = File(distribution, "index.html").readText()
        assertEquals(1, Regex("rel=\"manifest\"").findAll(index).count())
        assertEquals(1, Regex("register\\('sw.js'\\)").findAll(index).count())
        assertTrue(index.contains("content=\"#222222\""))
        assertFalse(index.contains("#111111"))
        assertTrue(index.contains("<title>x</title>"))
    }

    @Test
    fun rejectsAnInvalidDisplayModeAndColor() {
        val distribution = createTempDirectory("pwa-generator-invalid").toFile()
        File(distribution, "index.html").writeText("<html><head></head></html>")
        val icon = File(distribution.parentFile, "pwa-generator-invalid-icon.png")
        ImageIO.write(BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB), "png", icon)

        val display = runCatching {
            MosaicPwaGenerator.generate(distribution, icon, options("#111111").copy(display = "tablet"))
        }.exceptionOrNull()
        val color = runCatching {
            MosaicPwaGenerator.generate(distribution, icon, options("blue"))
        }.exceptionOrNull()

        assertTrue(display?.message.orEmpty().contains("mosaicPwa.display"))
        assertTrue(color?.message.orEmpty().contains("mosaicPwa.themeColor"))
    }
}
