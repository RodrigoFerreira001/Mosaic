package dev.catbit.mosaic.server.builder.event.builders.theme

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.theme.ResetThemeEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.theme.SetColorModeEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.theme.SetThemeEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.theme.SetThemeEventSchema.ColorScheme
import dev.catbit.mosaic.core.data.schemas.event.events.theme.SetThemeEventSchema.ColorsScheme
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThemeEventBuildersTest {

    private fun build(block: EventSchemaBuilderScope.() -> Unit) = EventSchemaBuilderScope().apply(block).build()

    private val child = TriggerEventEventSchema(id = "next", trigger = EventTriggers.onSuccess(), events = persistentListOf(), eventId = "save")

    private val children: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
    }

    private val light = colorScheme(
        primary = "#AA0000",
        onPrimary = "#AA0001",
        primaryContainer = "#AA0002",
        onPrimaryContainer = "#AA0003",
        inversePrimary = "#AA0004",
        secondary = "#AA0005",
        onSecondary = "#AA0006",
        secondaryContainer = "#AA0007",
        onSecondaryContainer = "#AA0008",
        tertiary = "#AA0009",
        onTertiary = "#AA000A",
        tertiaryContainer = "#AA000B",
        onTertiaryContainer = "#AA000C",
        background = "#AA000D",
        onBackground = "#AA000E",
        surface = "#AA000F",
        onSurface = "#AA0010",
        surfaceVariant = "#AA0011",
        onSurfaceVariant = "#AA0012",
        surfaceTint = "#AA0013",
        inverseSurface = "#AA0014",
        inverseOnSurface = "#AA0015",
        error = "#AA0016",
        onError = "#AA0017",
        errorContainer = "#AA0018",
        onErrorContainer = "#AA0019",
        outline = "#AA001A",
        outlineVariant = "#AA001B",
        scrim = "#AA001C",
        surfaceBright = "#AA001D",
        surfaceDim = "#AA001E",
        surfaceContainer = "#AA001F",
        surfaceContainerHigh = "#AA0020",
        surfaceContainerHighest = "#AA0021",
        surfaceContainerLow = "#AA0022",
        surfaceContainerLowest = "#AA0023",
        primaryFixed = "#AA0024",
        primaryFixedDim = "#AA0025",
        onPrimaryFixed = "#AA0026",
        onPrimaryFixedVariant = "#AA0027",
        secondaryFixed = "#AA0028",
        secondaryFixedDim = "#AA0029",
        onSecondaryFixed = "#AA002A",
        onSecondaryFixedVariant = "#AA002B",
        tertiaryFixed = "#AA002C",
        tertiaryFixedDim = "#AA002D",
        onTertiaryFixed = "#AA002E",
        onTertiaryFixedVariant = "#AA002F"
    )

    private val dark = colorScheme(
        primary = "#BB0000",
        onPrimary = "#BB0001",
        primaryContainer = "#BB0002",
        onPrimaryContainer = "#BB0003",
        inversePrimary = "#BB0004",
        secondary = "#BB0005",
        onSecondary = "#BB0006",
        secondaryContainer = "#BB0007",
        onSecondaryContainer = "#BB0008",
        tertiary = "#BB0009",
        onTertiary = "#BB000A",
        tertiaryContainer = "#BB000B",
        onTertiaryContainer = "#BB000C",
        background = "#BB000D",
        onBackground = "#BB000E",
        surface = "#BB000F",
        onSurface = "#BB0010",
        surfaceVariant = "#BB0011",
        onSurfaceVariant = "#BB0012",
        surfaceTint = "#BB0013",
        inverseSurface = "#BB0014",
        inverseOnSurface = "#BB0015",
        error = "#BB0016",
        onError = "#BB0017",
        errorContainer = "#BB0018",
        onErrorContainer = "#BB0019",
        outline = "#BB001A",
        outlineVariant = "#BB001B",
        scrim = "#BB001C",
        surfaceBright = "#BB001D",
        surfaceDim = "#BB001E",
        surfaceContainer = "#BB001F",
        surfaceContainerHigh = "#BB0020",
        surfaceContainerHighest = "#BB0021",
        surfaceContainerLow = "#BB0022",
        surfaceContainerLowest = "#BB0023",
        primaryFixed = "#BB0024",
        primaryFixedDim = "#BB0025",
        onPrimaryFixed = "#BB0026",
        onPrimaryFixedVariant = "#BB0027",
        secondaryFixed = "#BB0028",
        secondaryFixedDim = "#BB0029",
        onSecondaryFixed = "#BB002A",
        onSecondaryFixedVariant = "#BB002B",
        tertiaryFixed = "#BB002C",
        tertiaryFixedDim = "#BB002D",
        onTertiaryFixed = "#BB002E",
        onTertiaryFixedVariant = "#BB002F"
    )

    @Test
    fun colorSchemePutsEachColorInItsOwnField() = testCase {
        val scheme = whenever { light }

        then {
            assertEquals(
                ColorScheme(
                primary = "#AA0000",
                onPrimary = "#AA0001",
                primaryContainer = "#AA0002",
                onPrimaryContainer = "#AA0003",
                inversePrimary = "#AA0004",
                secondary = "#AA0005",
                onSecondary = "#AA0006",
                secondaryContainer = "#AA0007",
                onSecondaryContainer = "#AA0008",
                tertiary = "#AA0009",
                onTertiary = "#AA000A",
                tertiaryContainer = "#AA000B",
                onTertiaryContainer = "#AA000C",
                background = "#AA000D",
                onBackground = "#AA000E",
                surface = "#AA000F",
                onSurface = "#AA0010",
                surfaceVariant = "#AA0011",
                onSurfaceVariant = "#AA0012",
                surfaceTint = "#AA0013",
                inverseSurface = "#AA0014",
                inverseOnSurface = "#AA0015",
                error = "#AA0016",
                onError = "#AA0017",
                errorContainer = "#AA0018",
                onErrorContainer = "#AA0019",
                outline = "#AA001A",
                outlineVariant = "#AA001B",
                scrim = "#AA001C",
                surfaceBright = "#AA001D",
                surfaceDim = "#AA001E",
                surfaceContainer = "#AA001F",
                surfaceContainerHigh = "#AA0020",
                surfaceContainerHighest = "#AA0021",
                surfaceContainerLow = "#AA0022",
                surfaceContainerLowest = "#AA0023",
                primaryFixed = "#AA0024",
                primaryFixedDim = "#AA0025",
                onPrimaryFixed = "#AA0026",
                onPrimaryFixedVariant = "#AA0027",
                secondaryFixed = "#AA0028",
                secondaryFixedDim = "#AA0029",
                onSecondaryFixed = "#AA002A",
                onSecondaryFixedVariant = "#AA002B",
                tertiaryFixed = "#AA002C",
                tertiaryFixedDim = "#AA002D",
                onTertiaryFixed = "#AA002E",
                onTertiaryFixedVariant = "#AA002F"
                    ),
                scheme
            )
        }
    }

    @Test
    fun theThemeEventsCarryEveryParameter() = testCase {
        val result = whenever {
            build {
                    SetTheme(id = "theme", trigger = EventTriggers.onClick(), events = children, colorsScheme = colorsScheme(lightColorScheme = light, darkColorScheme = dark))
                    SetColorMode(id = "mode", trigger = EventTriggers.onClick(), events = children, colorMode = colorModeDark())
                    ResetTheme(id = "reset", trigger = EventTriggers.onClick(), events = children)
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    SetThemeEventSchema(id = "theme", trigger = EventTriggers.onClick(), events = persistentListOf(child), colorsScheme = ColorsScheme(lightColorScheme = light, darkColorScheme = dark)),
                    SetColorModeEventSchema(id = "mode", trigger = EventTriggers.onClick(), events = persistentListOf(child), colorMode = SetColorModeEventSchema.ColorMode.Dark),
                    ResetThemeEventSchema(id = "reset", trigger = EventTriggers.onClick(), events = persistentListOf(child))
                ), result)
        }
    }

    @Test
    fun theColorModeFollowsTheSystemByDefault() = testCase {
        val event = whenever { build { SetColorMode(trigger = EventTriggers.onClick()) }.single() as SetColorModeEventSchema }

        then {
            assertEquals(SetColorModeEventSchema.ColorMode.SystemDefault, event.colorMode)
            assertEquals(SetColorModeEventSchema.ColorMode.Light, colorModeLight())
            assertEquals(SetColorModeEventSchema.ColorMode.Dark, colorModeDark())
            assertEquals(SetColorModeEventSchema.ColorMode.SystemDefault, colorModeSystemDefault())
        }
    }

    @Test
    fun withOnlyTheRequiredParametersEachEventGetsARandomIdAndNoChildren() = testCase {
        val events = whenever {
            build {
                SetTheme(trigger = EventTriggers.onClick(), colorsScheme = colorsScheme(light, dark))
                SetColorMode(trigger = EventTriggers.onClick())
                ResetTheme(trigger = EventTriggers.onClick())
            }
        }

        then {
            assertTrue(events.all { it.id.isNotBlank() && it.events == emptyList<EventSchema>() }, events.toString())
            assertEquals(events.size, events.map { it.id }.toSet().size)
        }
    }
}
