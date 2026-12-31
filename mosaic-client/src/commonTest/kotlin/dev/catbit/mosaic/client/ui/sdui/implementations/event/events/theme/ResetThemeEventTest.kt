package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.theme

import dev.catbit.mosaic.core.data.schemas.event.events.theme.ResetThemeEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.theme.SetColorModeEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.theme.SetThemeEventSchema
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.theme.MosaicColorMode
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class ResetThemeEventTest {

    private val reset = ResetThemeEventSchema("reset", EventTriggers.onClick(), outcomes().toPersistentList())

    @Test
    fun theSchemesTheAppWasBuiltWithComeBackAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val light = given { harness.colors.lightColorScheme.toString() }
        val dark = given { harness.colors.darkColorScheme.toString() }

        whenever {
            harness.run(
                SetThemeEventSchema("theme", EventTriggers.onClick(), null, SetThemeEventSchema.ColorsScheme(distinctScheme(1), distinctScheme(2))),
                reset
            )
        }

        then {
            assertEquals(light, harness.colors.lightColorScheme.toString())
            assertEquals(dark, harness.colors.darkColorScheme.toString())
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun theColorModeStays() = eventTest { harness ->
        whenever { harness.run(SetColorModeEventSchema("mode", EventTriggers.onClick(), null, SetColorModeEventSchema.ColorMode.Dark), reset) }

        then { assertEquals(MosaicColorMode.ColorMode.DARK, harness.screen.koin.get<MosaicColorMode>().colorMode) }
    }

    @Test
    fun withNoEarlierSetThemeNothingChangesAndOnSuccessFires() = eventTest { harness ->
        val light = given { harness.colors.lightColorScheme.toString() }

        whenever { harness.run(reset) }

        then {
            assertEquals(light, harness.colors.lightColorScheme.toString())
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }
}
