package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.countInColumn
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearWavyProgressIndicatorTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalMaterial3ExpressiveApi::class)
class LinearWavyProgressIndicatorTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun indicator(
        progress: Float? = null,
        color: ColorSchema? = null,
        trackColor: ColorSchema? = null,
        strokeWidth: Int? = null,
        trackStrokeWidth: Int? = null,
        gapSize: Int? = null,
        amplitude: Float? = null,
        wavelength: Int? = null,
        waveSpeed: Int? = null,
        stopSize: Int? = null,
        style: StyleSchema = fixedStyle(200, 12),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = LinearWavyProgressIndicatorTileSchema(TILE, persistentListOf(listener("click", EventTriggers.onClick())), style, null, visibility, progress, color, trackColor, strokeWidth, trackStrokeWidth, gapSize, amplitude, wavelength, waveSpeed, stopSize)

    private val defaults = WavyProgressIndicatorDefaults

    /** Both forms, drawn after the same time with a wave that does not travel unless [make] says so. */
    private suspend fun TileScreen.bothForms(make: (Float?) -> LinearWavyProgressIndicatorTileSchema) =
        listOf(looks(make(0.5f), afterMillis = 1500), looks(make(null), afterMillis = 1500))

    /** Checks that `null` looks like [default] and unlike [other], in both forms. */
    private suspend fun TileScreen.defaultsTo(default: Int, other: Int, make: (Float?, Int?) -> LinearWavyProgressIndicatorTileSchema) {
        val omitted = bothForms { make(it, null) }
        val explicit = bothForms { make(it, default) }
        val changed = bothForms { make(it, other) }
        omitted.indices.forEach {
            assertTrue(omitted[it].sameAs(explicit[it]), "form $it: null is $default")
            assertFalse(omitted[it].sameAs(changed[it]), "form $it: $other changes it")
        }
    }

    @Test
    fun colorAndTrackColorPaintBothFormsAndDefaultToTheTheme() = tileScreenTest {
        bothForms { indicator(progress = it, color = red, trackColor = blue) }.forEach {
            assertNotNull(it.boundsOf(redColor))
            assertNotNull(it.boundsOf(blueColor))
        }
        bothForms { indicator(progress = it) }.forEach {
            assertNotNull(it.boundsOf(themeColor { primary }))
            assertNotNull(it.boundsOf(themeColor { secondaryContainer }))
        }
    }

    @Test
    fun strokeWidthIsTheThicknessOfTheWave() = tileScreenTest {
        defaultsTo(4, 8) { progress, width -> indicator(progress = progress, color = red, strokeWidth = width, waveSpeed = 0) }
        val thick = looks(indicator(progress = 0.5f, color = red, strokeWidth = 8, amplitude = 0f, waveSpeed = 0), afterMillis = 1500)

        assertTrue(thick.countInColumn(50, redColor) in 7..8)
    }

    @Test
    fun trackStrokeWidthIsTheThicknessOfTheTrack() = tileScreenTest {
        defaultsTo(4, 8) { progress, width -> indicator(progress = progress, trackColor = blue, trackStrokeWidth = width, waveSpeed = 0) }
        val thick = looks(indicator(progress = 0.5f, trackColor = blue, trackStrokeWidth = 8, waveSpeed = 0), afterMillis = 1500)

        assertTrue(thick.countInColumn(150, blueColor) in 7..8)
    }

    @Test
    fun gapSizeSeparatesTheWaveFromTheTrack() = tileScreenTest {
        defaultsTo(defaults.LinearIndicatorTrackGapSize.value.toInt(), 16) { progress, gap -> indicator(progress = progress, gapSize = gap, waveSpeed = 0) }
    }

    @Test
    fun amplitudeIsTheHeightOfTheWaveAllAlongTheProgress() = tileScreenTest {
        suspend fun wave(progress: Float?, amplitude: Float?) = looks(indicator(progress = progress, color = red, amplitude = amplitude, waveSpeed = 0), afterMillis = 1500)

        assertFalse(wave(0.5f, 0f).sameAs(wave(0.5f, 1f)))
        assertFalse(wave(0.5f, 0.5f).sameAs(wave(0.5f, 1f)))
        assertFalse(wave(null, 0f).sameAs(wave(null, 1f)))
        assertTrue(wave(0.5f, null).sameAs(wave(0.5f, 1f)))
        assertTrue(wave(null, null).sameAs(wave(null, 1f)))
        assertTrue(wave(0.97f, null).sameAs(wave(0.97f, 0f)), "by default the wave is flat near the end")
        assertFalse(wave(0.97f, 1f).sameAs(wave(0.97f, 0f)), "a set amplitude stays constant")
    }

    @Test
    fun wavelengthIsTheLengthOfOneWave() = tileScreenTest {
        listOf(0.5f to defaults.LinearDeterminateWavelength, null to defaults.LinearIndeterminateWavelength).forEach { (progress, default) ->
            suspend fun wave(length: Int?) = looks(indicator(progress = progress, color = red, wavelength = length, waveSpeed = 0), afterMillis = 1500)
            assertTrue(wave(null).sameAs(wave(default.value.toInt())), "$progress")
            assertFalse(wave(null).sameAs(wave(default.value.toInt() + 13)), "$progress")
        }
    }

    @Test
    fun waveSpeedMovesTheWaveAndDefaultsToOneWavelengthPerSecond() = tileScreenTest {
        suspend fun wave(speed: Int?, afterMillis: Long, progress: Float? = 0.5f) = looks(indicator(progress = progress, color = red, wavelength = 20, waveSpeed = speed), afterMillis)

        assertTrue(wave(0, 1600).sameAs(wave(0, 2000)), "a speed of 0 stands still")
        assertFalse(wave(null, 1600).sameAs(wave(null, 2000)))
        assertTrue(wave(null, 1600).sameAs(wave(20, 1600)))
        assertFalse(wave(null, 1600).sameAs(wave(40, 1600)))
        assertTrue(wave(null, 1600, progress = null).sameAs(wave(20, 1600, progress = null)))
        assertFalse(wave(null, 1600, progress = null).sameAs(wave(40, 1600, progress = null)))
    }

    @Test
    fun stopSizeIsTheDotAtTheEndOfTheDeterminateTrack() = tileScreenTest {
        suspend fun track(progress: Float?, stop: Int?) = looks(indicator(progress = progress, color = red, trackColor = blue, stopSize = stop, waveSpeed = 0), afterMillis = 1500)
        fun dot(map: PixelMap) = (150 until map.width).sumOf { x -> map.countInColumn(x, redColor) }

        assertEquals(0, dot(track(0.5f, 0)))
        assertTrue(dot(track(0.5f, 4)) > 0)
        assertTrue(track(0.5f, null).sameAs(track(0.5f, defaults.LinearTrackStopIndicatorSize.value.toInt())))
        assertTrue(track(null, 0).sameAs(track(null, 4)), "the indeterminate form has no dot")
    }

    @Test
    fun progressMakesItDeterminateAndUpdateTilesMovesIt() = tileScreenTest {
        mainClock.autoAdvance = false
        show(indicator())
        node().assertRangeInfoEquals(ProgressBarRangeInfo.Indeterminate)
        mainClock.autoAdvance = true

        show(indicator(progress = 0.25f))
        node().assertRangeInfoEquals(ProgressBarRangeInfo(0.25f, 0f..1f))

        update("progress" to 0.75f)
        node().assertRangeInfoEquals(ProgressBarRangeInfo(0.75f, 0f..1f))
    }

    @Test
    fun itsEventsNeverFire() = tileScreenTest {
        show(indicator(progress = 0.5f))

        node().assert(isNotInteractive).performTouchInput { click() }
        waitForIdle()

        assertEquals(emptyList(), harness.ran)
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { indicator(progress = 0.5f, visibility = it) }
    }
}
