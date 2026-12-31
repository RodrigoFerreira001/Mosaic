package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.theme

import androidx.compose.ui.graphics.Color
import dev.catbit.mosaic.core.data.schemas.event.events.theme.SetThemeEventSchema
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class SetThemeEventTest {

    private fun setTheme(light: SetThemeEventSchema.ColorScheme, dark: SetThemeEventSchema.ColorScheme) = SetThemeEventSchema(
        "theme", EventTriggers.onClick(), outcomes().toPersistentList(), SetThemeEventSchema.ColorsScheme(light, dark)
    )

    @Test
    fun everyRoleOfBothSchemesLandsOnTheMaterialRoleOfTheSameName() = eventTest { harness ->
        whenever { harness.run(setTheme(distinctScheme(0x100000), distinctScheme(0x200000))) }

        then {
            assertEquals(expectedScheme(0x100000).toString(), harness.colors.lightColorScheme.toString())
            assertEquals(expectedScheme(0x200000).toString(), harness.colors.darkColorScheme.toString())
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun eightDigitsCarryAlphaAndTheHashIsOptional() = eventTest { harness ->
        val scheme = given { distinctScheme(0x100000).copy(primary = "80112233", secondary = "445566") }

        whenever { harness.run(setTheme(scheme, scheme)) }

        then {
            assertEquals(Color(0x80112233), harness.colors.lightColorScheme.primary)
            assertEquals(Color(0xFF445566), harness.colors.darkColorScheme.secondary)
        }
    }

    @Test
    fun textThatDoesNotParseBecomesUnspecifiedAndTheEventStillSucceeds() = eventTest { harness ->
        val scheme = given { distinctScheme(0x100000).copy(primary = "blue", onPrimary = "#12", secondary = "#FFF") }

        whenever { harness.run(setTheme(scheme, scheme)) }

        then {
            assertEquals(Color.Unspecified, harness.colors.lightColorScheme.primary)
            assertEquals(Color.Unspecified, harness.colors.lightColorScheme.onPrimary)
            assertEquals(Color.Unspecified, harness.colors.lightColorScheme.secondary)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }
}
