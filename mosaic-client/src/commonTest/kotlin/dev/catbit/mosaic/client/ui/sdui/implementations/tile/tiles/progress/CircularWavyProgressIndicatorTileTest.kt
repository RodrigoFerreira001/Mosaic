package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.colorsAmong
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularWavyProgressIndicatorTileSchema
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalMaterial3ExpressiveApi::class)
class CircularWavyProgressIndicatorTileTest : PlatformUiTest() {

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
        style: StyleSchema = fixedStyle(80, 80),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = CircularWavyProgressIndicatorTileSchema(TILE, persistentListOf(listener("click", EventTriggers.onClick())), style, null, visibility, progress, color, trackColor, strokeWidth, trackStrokeWidth, gapSize, amplitude, wavelength, waveSpeed)

    private val defaults = WavyProgressIndicatorDefaults

    /** Both forms, drawn after the same time with a wave that does not travel unless [make] says so. */
    private suspend fun TileScreen.bothForms(make: (Float?) -> CircularWavyProgressIndicatorTileSchema) =
        listOf(looks(make(0.5f), afterMillis = 1500), looks(make(null), afterMillis = 1500))

    /** Checks that `null` looks like [default] and unlike [other], in both forms. */
    private suspend fun TestCase<TileScreen>.defaultsTo(default: Int, other: Int, make: (Float?, Int?) -> CircularWavyProgressIndicatorTileSchema) {
        case("the default") {
            val (omitted, explicit, changed) = whenever { listOf(null, default, other).map { value -> bothForms { make(it, value) } } }

            then {
                omitted.indices.forEach {
                    assertTrue(omitted[it].sameAs(explicit[it]), "form $it: null is $default")
                    assertFalse(omitted[it].sameAs(changed[it]), "form $it: $other changes it")
                }
            }
        }
    }

    @Test
    fun colorAndTrackColorPaintBothForms() = tileScreenTest {
        val drawn = whenever { bothForms { indicator(progress = it, color = red, trackColor = blue) } }

        then {
            val colors = setOf(redColor, blueColor, themeColor { primary }, themeColor { secondaryContainer })
            drawn.forEachIndexed { form, shown -> assertEquals(setOf(redColor, blueColor), shown.colorsAmong(colors), "form $form") }
        }
    }

    @Test
    fun withoutColorsBothFormsUseTheTheme() = tileScreenTest {
        val theme = whenever { setOf(themeColor { primary }, themeColor { secondaryContainer }) }

        then {
            bothForms { indicator(progress = it) }.forEachIndexed { form, shown ->
                assertEquals(theme, shown.colorsAmong(theme), "form $form")
            }
        }
    }

    @Test
    fun strokeWidthIsTheThicknessOfTheWave() = tileScreenTest {
        defaultsTo(4, 8) { progress, width -> indicator(progress = progress, color = red, strokeWidth = width, waveSpeed = 0) }

        case("a flat wave") {
            val thick = whenever { looks(indicator(progress = 0.5f, color = red, strokeWidth = 8, amplitude = 0f, waveSpeed = 0), afterMillis = 1500) }

            then { assertTrue((40 until 80).count { x -> thick.at(x, 40) == redColor } in 7..8) }
        }
    }

    @Test
    fun trackStrokeWidthIsTheThicknessOfTheTrack() = tileScreenTest {
        defaultsTo(4, 8) { progress, width -> indicator(progress = progress, trackColor = blue, trackStrokeWidth = width, waveSpeed = 0) }

        case("the track") {
            val thick = whenever { looks(indicator(progress = 0.5f, trackColor = blue, strokeWidth = 8, trackStrokeWidth = 8, waveSpeed = 0), afterMillis = 1500) }

            then { assertTrue((0 until 40).count { x -> thick.at(x, 40) == blueColor } in 7..8) }
        }
    }

    @Test
    fun gapSizeSeparatesTheWaveFromTheTrack() = tileScreenTest {
        defaultsTo(defaults.CircularIndicatorTrackGapSize.value.toInt(), 16) { progress, gap -> indicator(progress = progress, gapSize = gap, waveSpeed = 0) }
    }

    @Test
    fun amplitudeIsTheHeightOfTheWaveAllAlongTheProgress() = tileScreenTest {
        suspend fun TileScreen.wave(progress: Float?, amplitude: Float?) = looks(indicator(progress = progress, color = red, amplitude = amplitude, waveSpeed = 0), afterMillis = 1500)

        val alike = whenever {
            mapOf(
                "0 is as 1" to wave(0.5f, 0f).sameAs(wave(0.5f, 1f)),
                "0.5 is as 1" to wave(0.5f, 0.5f).sameAs(wave(0.5f, 1f)),
                "indeterminate, 0 is as 1" to wave(null, 0f).sameAs(wave(null, 1f)),
                "the default is 1" to wave(0.5f, null).sameAs(wave(0.5f, 1f)),
                "indeterminate, the default is 1" to wave(null, null).sameAs(wave(null, 1f)),
                "the default is flat near the end" to wave(0.97f, null).sameAs(wave(0.97f, 0f)),
                "a set amplitude is flat near the end" to wave(0.97f, 1f).sameAs(wave(0.97f, 0f))
            )
        }

        then {
            assertEquals(
                mapOf(
                    "0 is as 1" to false,
                    "0.5 is as 1" to false,
                    "indeterminate, 0 is as 1" to false,
                    "the default is 1" to true,
                    "indeterminate, the default is 1" to true,
                    "the default is flat near the end" to true,
                    "a set amplitude is flat near the end" to false
                ),
                alike
            )
        }
    }

    @Test
    fun wavelengthIsTheLengthOfOneWave() = tileScreenTest {
        forEachCase(mapOf(0.5f to defaults.CircularWavelength, null to defaults.CircularWavelength)) { (progress, default) ->
            val (omitted, explicit, longer) = whenever {
                listOf(null, default.value.toInt(), default.value.toInt() + 13).map {
                    looks(indicator(progress = progress, color = red, wavelength = it, waveSpeed = 0), afterMillis = 1500)
                }
            }

            then {
                assertTrue(omitted.sameAs(explicit))
                assertFalse(omitted.sameAs(longer))
            }
        }
    }

    @Test
    fun waveSpeedMovesTheWaveAndDefaultsToOneWavelengthPerSecond() = tileScreenTest {
        suspend fun TileScreen.wave(speed: Int?, afterMillis: Long, progress: Float? = 0.5f) = looks(indicator(progress = progress, color = red, wavelength = 20, waveSpeed = speed), afterMillis)

        val alike = whenever {
            mapOf(
                "a speed of 0 stands still" to wave(0, 1600).sameAs(wave(0, 2000)),
                "the default speed stands still" to wave(null, 1600).sameAs(wave(null, 2000)),
                "the default is one wavelength per second" to wave(null, 1600).sameAs(wave(20, 1600)),
                "the default is two wavelengths per second" to wave(null, 1600).sameAs(wave(40, 1600)),
                "indeterminate, the default is one wavelength per second" to wave(null, 1600, progress = null).sameAs(wave(20, 1600, progress = null)),
                "indeterminate, the default is two wavelengths per second" to wave(null, 1600, progress = null).sameAs(wave(40, 1600, progress = null))
            )
        }

        then {
            assertEquals(
                mapOf(
                    "a speed of 0 stands still" to true,
                    "the default speed stands still" to false,
                    "the default is one wavelength per second" to true,
                    "the default is two wavelengths per second" to false,
                    "indeterminate, the default is one wavelength per second" to true,
                    "indeterminate, the default is two wavelengths per second" to false
                ),
                alike
            )
        }
    }

    @Test
    fun withoutProgressItIsIndeterminate() = tileScreenTest {
        whenever {
            mainClock.autoAdvance = false
            show(indicator())
        }

        then { node().assertRangeInfoEquals(ProgressBarRangeInfo.Indeterminate) }
    }

    @Test
    fun theProgressIsAnnouncedAndFollowsAnUpdate() = tileScreenTest {
        given {
            show(indicator(progress = 0.25f))
            node().assertRangeInfoEquals(ProgressBarRangeInfo(0.25f, 0f..1f))
        }

        whenever { update("progress" to 0.75f) }

        then { node().assertRangeInfoEquals(ProgressBarRangeInfo(0.75f, 0f..1f)) }
    }

    @Test
    fun itsEventsNeverFire() = tileScreenTest {
        given { show(indicator(progress = 0.5f)) }

        whenever {
            node().assert(isNotInteractive).performTouchInput { click() }
            waitForIdle()
        }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { indicator(progress = 0.5f, visibility = it) }
    }
}
