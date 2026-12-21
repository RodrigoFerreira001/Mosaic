package dev.catbit.mosaic.server.test

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toAwtImage
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.test.fail

/**
 * How far a capture may differ from its golden: a pixel differs when any channel (red, green, blue,
 * alpha, 0 to 255) differs by more than [channelThreshold], and the capture matches while the share
 * of differing pixels is at most [maxDifferingRatio].
 */
data class GoldenTolerance(
    val channelThreshold: Int = 8,
    val maxDifferingRatio: Double = 0.001
) {
    init {
        require(channelThreshold in 0..255) { "channelThreshold must be between 0 and 255" }
        require(maxDifferingRatio in 0.0..1.0) { "maxDifferingRatio must be between 0.0 and 1.0" }
    }

    companion object {
        /** Every pixel identical. */
        val Exact = GoldenTolerance(channelThreshold = 0, maxDifferingRatio = 0.0)
    }
}

/**
 * Where goldens live and whether to record them.
 *
 * Text and anti-aliasing render differently on each operating system, so goldens are kept per
 * operating system: `<directory>/<os>/<name>.png`, with `os` one of `macos`, `linux`, `windows`.
 * Record them on the system that compares them (usually CI).
 *
 * @property directory the goldens' root; by default `src/test/resources/mosaic-goldens` of the
 * module whose tests run.
 * @property record when `true`, an assertion writes (or overwrites) the golden and passes. By
 * default it follows the `MOSAIC_RECORD` environment variable (`MOSAIC_RECORD=true ./gradlew test`)
 * or the `mosaic.record` system property of the test JVM. Gradle does not pass its own `-D` options
 * to the test JVM, so `-Dmosaic.record=true` on the command line only works when the module's
 * `tasks.test` forwards it with `systemProperty`.
 */
data class GoldenConfig(
    val directory: File = File("src/test/resources/mosaic-goldens"),
    val record: Boolean = recordRequested()
) {
    internal fun golden(name: String): File = File(File(directory, osFolder()), "$name.png")

    companion object {
        /** The system property that turns record mode on. */
        const val RECORD_PROPERTY = "mosaic.record"

        /** The environment variable that turns record mode on. */
        const val RECORD_ENVIRONMENT = "MOSAIC_RECORD"

        private fun recordRequested() =
            System.getProperty(RECORD_PROPERTY).equals("true", ignoreCase = true) ||
                System.getenv(RECORD_ENVIRONMENT).equals("true", ignoreCase = true)

        private fun osFolder(): String {
            val os = System.getProperty("os.name").lowercase()
            return when {
                "mac" in os -> "macos"
                "win" in os -> "windows"
                else -> "linux"
            }
        }
    }
}

/**
 * Fails unless this capture matches the golden [name] within [tolerance].
 *
 * - Record mode ([GoldenConfig.record]): writes the golden and passes.
 * - Missing golden: fails naming the file and the `MOSAIC_RECORD` variable that records it.
 * - Mismatch: writes `<name>.actual.png` and `<name>.diff.png` (differing pixels in red over a faded
 *   copy of the golden) next to the golden and fails with the ratio of differing pixels.
 */
fun ImageBitmap.assertMatchesGolden(
    name: String,
    tolerance: GoldenTolerance = GoldenTolerance(),
    config: GoldenConfig = GoldenConfig()
) {
    val actual = toAwtImage()
    val goldenFile = config.golden(name)
    if (config.record) {
        goldenFile.parentFile.mkdirs()
        ImageIO.write(actual, "png", goldenFile)
        return
    }
    if (!goldenFile.isFile) {
        fail(
            "No golden '$name' at ${goldenFile.path}. Run the test once with ${GoldenConfig.RECORD_ENVIRONMENT}=true " +
                "in the environment (or the ${GoldenConfig.RECORD_PROPERTY}=true system property in the test JVM) to record it."
        )
    }
    val golden = ImageIO.read(goldenFile)
    val actualFile = File(goldenFile.parentFile, "$name.actual.png")
    val diffFile = File(goldenFile.parentFile, "$name.diff.png")
    if (golden.width != actual.width || golden.height != actual.height) {
        ImageIO.write(actual, "png", actualFile)
        fail(
            "Golden '$name' is ${golden.width}x${golden.height} but the capture is ${actual.width}x${actual.height}. " +
                "Wrote the capture to ${actualFile.path}"
        )
    }
    val diff = BufferedImage(actual.width, actual.height, BufferedImage.TYPE_INT_ARGB)
    var differing = 0L
    for (y in 0 until actual.height) {
        for (x in 0 until actual.width) {
            val a = actual.getRGB(x, y)
            val g = golden.getRGB(x, y)
            if (differs(a, g, tolerance.channelThreshold)) {
                differing++
                diff.setRGB(x, y, 0xFFFF0000.toInt())
            } else {
                diff.setRGB(x, y, faded(g))
            }
        }
    }
    val ratio = differing.toDouble() / (actual.width.toLong() * actual.height)
    if (ratio > tolerance.maxDifferingRatio) {
        ImageIO.write(actual, "png", actualFile)
        ImageIO.write(diff, "png", diffFile)
        fail(
            "Capture does not match golden '$name': ${"%.4f".format(ratio * 100)}% of the pixels differ " +
                "(allowed ${"%.4f".format(tolerance.maxDifferingRatio * 100)}%). " +
                "Wrote ${actualFile.path} and ${diffFile.path}"
        )
    }
    actualFile.delete()
    diffFile.delete()
}

private fun differs(a: Int, b: Int, threshold: Int): Boolean =
    (0..24 step 8).any { shift -> abs(((a ushr shift) and 0xFF) - ((b ushr shift) and 0xFF)) > threshold }

private fun faded(argb: Int): Int {
    fun channel(shift: Int) = (((argb ushr shift) and 0xFF) + 255 * 3) / 4
    return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
}
