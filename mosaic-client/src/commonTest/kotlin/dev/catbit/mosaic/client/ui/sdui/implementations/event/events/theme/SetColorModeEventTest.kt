package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.theme

import dev.catbit.mosaic.core.data.schemas.event.events.theme.SetColorModeEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.theme.SetColorModeEventSchema.ColorMode
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.theme.MosaicColorMode
import dev.catbit.mosaic.client.ui.theme.MosaicColors
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class SetColorModeEventTest {

    private fun mode(mode: ColorMode) = SetColorModeEventSchema("mode", EventTriggers.onClick(), outcomes().toPersistentList(), mode)

    private val EventHarness.current get() = screen.koin.get<MosaicColorMode>().colorMode

    @Test
    fun theAppStartsFollowingTheSystem() = eventTest { harness ->
        val mode = whenever { harness.current }

        then { assertEquals(MosaicColorMode.ColorMode.SYSTEM_DEFAULT, mode) }
    }

    @Test
    fun eachModeIsAppliedOverThePreviousOneAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val table = given {
            mapOf(
                ColorMode.Dark to MosaicColorMode.ColorMode.DARK,
                ColorMode.Light to MosaicColorMode.ColorMode.LIGHT,
                ColorMode.SystemDefault to MosaicColorMode.ColorMode.SYSTEM_DEFAULT
            )
        }

        forEachCase(table) { (mode, expected) ->
            whenever { harness.run(mode(mode)) }

            then { assertEquals(expected, harness.current) }
        }

        then { assertEquals<List<Pair<String, Any?>>>(List(3) { "onSuccess" to null }, harness.received) }
    }

    @Test
    fun theColorSchemesStay() = eventTest { harness ->
        val light = given { harness.screen.koin.get<MosaicColors>().lightColorScheme.toString() }

        whenever { harness.run(mode(ColorMode.Dark)) }

        then { assertEquals(light, harness.screen.koin.get<MosaicColors>().lightColorScheme.toString()) }
    }
}
