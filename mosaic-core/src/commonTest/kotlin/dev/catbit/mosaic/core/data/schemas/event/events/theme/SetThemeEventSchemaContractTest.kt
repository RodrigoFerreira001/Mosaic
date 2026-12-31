package dev.catbit.mosaic.core.data.schemas.event.events.theme

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class SetThemeEventSchemaContractTest {

    @Test
    fun setThemeEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SetThemeEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                colorsScheme = SetThemeEventSchema.ColorsScheme(
                    lightColorScheme = SetThemeEventSchema.ColorScheme(
                        primary = "primary",
                        onPrimary = "onPrimary",
                        primaryContainer = "primaryContainer",
                        onPrimaryContainer = "onPrimaryContainer",
                        inversePrimary = "inversePrimary",
                        secondary = "secondary",
                        onSecondary = "onSecondary",
                        secondaryContainer = "secondaryContainer",
                        onSecondaryContainer = "onSecondaryContainer",
                        tertiary = "tertiary",
                        onTertiary = "onTertiary",
                        tertiaryContainer = "tertiaryContainer",
                        onTertiaryContainer = "onTertiaryContainer",
                        background = "background",
                        onBackground = "onBackground",
                        surface = "surface",
                        onSurface = "onSurface",
                        surfaceVariant = "surfaceVariant",
                        onSurfaceVariant = "onSurfaceVariant",
                        surfaceTint = "surfaceTint",
                        inverseSurface = "inverseSurface",
                        inverseOnSurface = "inverseOnSurface",
                        error = "error",
                        onError = "onError",
                        errorContainer = "errorContainer",
                        onErrorContainer = "onErrorContainer",
                        outline = "outline",
                        outlineVariant = "outlineVariant",
                        scrim = "scrim",
                        surfaceBright = "surfaceBright",
                        surfaceDim = "surfaceDim",
                        surfaceContainer = "surfaceContainer",
                        surfaceContainerHigh = "surfaceContainerHigh",
                        surfaceContainerHighest = "surfaceContainerHighest",
                        surfaceContainerLow = "surfaceContainerLow",
                        surfaceContainerLowest = "surfaceContainerLowest",
                        primaryFixed = "primaryFixed",
                        primaryFixedDim = "primaryFixedDim",
                        onPrimaryFixed = "onPrimaryFixed",
                        onPrimaryFixedVariant = "onPrimaryFixedVariant",
                        secondaryFixed = "secondaryFixed",
                        secondaryFixedDim = "secondaryFixedDim",
                        onSecondaryFixed = "onSecondaryFixed",
                        onSecondaryFixedVariant = "onSecondaryFixedVariant",
                        tertiaryFixed = "tertiaryFixed",
                        tertiaryFixedDim = "tertiaryFixedDim",
                        onTertiaryFixed = "onTertiaryFixed",
                        onTertiaryFixedVariant = "onTertiaryFixedVariant"
                    ),
                    darkColorScheme = SetThemeEventSchema.ColorScheme(
                        primary = "primary",
                        onPrimary = "onPrimary",
                        primaryContainer = "primaryContainer",
                        onPrimaryContainer = "onPrimaryContainer",
                        inversePrimary = "inversePrimary",
                        secondary = "secondary",
                        onSecondary = "onSecondary",
                        secondaryContainer = "secondaryContainer",
                        onSecondaryContainer = "onSecondaryContainer",
                        tertiary = "tertiary",
                        onTertiary = "onTertiary",
                        tertiaryContainer = "tertiaryContainer",
                        onTertiaryContainer = "onTertiaryContainer",
                        background = "background",
                        onBackground = "onBackground",
                        surface = "surface",
                        onSurface = "onSurface",
                        surfaceVariant = "surfaceVariant",
                        onSurfaceVariant = "onSurfaceVariant",
                        surfaceTint = "surfaceTint",
                        inverseSurface = "inverseSurface",
                        inverseOnSurface = "inverseOnSurface",
                        error = "error",
                        onError = "onError",
                        errorContainer = "errorContainer",
                        onErrorContainer = "onErrorContainer",
                        outline = "outline",
                        outlineVariant = "outlineVariant",
                        scrim = "scrim",
                        surfaceBright = "surfaceBright",
                        surfaceDim = "surfaceDim",
                        surfaceContainer = "surfaceContainer",
                        surfaceContainerHigh = "surfaceContainerHigh",
                        surfaceContainerHighest = "surfaceContainerHighest",
                        surfaceContainerLow = "surfaceContainerLow",
                        surfaceContainerLowest = "surfaceContainerLowest",
                        primaryFixed = "primaryFixed",
                        primaryFixedDim = "primaryFixedDim",
                        onPrimaryFixed = "onPrimaryFixed",
                        onPrimaryFixedVariant = "onPrimaryFixedVariant",
                        secondaryFixed = "secondaryFixed",
                        secondaryFixedDim = "secondaryFixedDim",
                        onSecondaryFixed = "onSecondaryFixed",
                        onSecondaryFixedVariant = "onSecondaryFixedVariant",
                        tertiaryFixed = "tertiaryFixed",
                        tertiaryFixedDim = "tertiaryFixedDim",
                        onTertiaryFixed = "onTertiaryFixed",
                        onTertiaryFixedVariant = "onTertiaryFixedVariant"
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "colorsScheme"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun setThemeEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"SetTheme","id":"id","trigger":{"type":"OnClick"},"colorsScheme":{"lightColorScheme":{"primary":"primary","onPrimary":"onPrimary","primaryContainer":"primaryContainer","onPrimaryContainer":"onPrimaryContainer","inversePrimary":"inversePrimary","secondary":"secondary","onSecondary":"onSecondary","secondaryContainer":"secondaryContainer","onSecondaryContainer":"onSecondaryContainer","tertiary":"tertiary","onTertiary":"onTertiary","tertiaryContainer":"tertiaryContainer","onTertiaryContainer":"onTertiaryContainer","background":"background","onBackground":"onBackground","surface":"surface","onSurface":"onSurface","surfaceVariant":"surfaceVariant","onSurfaceVariant":"onSurfaceVariant","surfaceTint":"surfaceTint","inverseSurface":"inverseSurface","inverseOnSurface":"inverseOnSurface","error":"error","onError":"onError","errorContainer":"errorContainer","onErrorContainer":"onErrorContainer","outline":"outline","outlineVariant":"outlineVariant","scrim":"scrim","surfaceBright":"surfaceBright","surfaceDim":"surfaceDim","surfaceContainer":"surfaceContainer","surfaceContainerHigh":"surfaceContainerHigh","surfaceContainerHighest":"surfaceContainerHighest","surfaceContainerLow":"surfaceContainerLow","surfaceContainerLowest":"surfaceContainerLowest","primaryFixed":"primaryFixed","primaryFixedDim":"primaryFixedDim","onPrimaryFixed":"onPrimaryFixed","onPrimaryFixedVariant":"onPrimaryFixedVariant","secondaryFixed":"secondaryFixed","secondaryFixedDim":"secondaryFixedDim","onSecondaryFixed":"onSecondaryFixed","onSecondaryFixedVariant":"onSecondaryFixedVariant","tertiaryFixed":"tertiaryFixed","tertiaryFixedDim":"tertiaryFixedDim","onTertiaryFixed":"onTertiaryFixed","onTertiaryFixedVariant":"onTertiaryFixedVariant"},"darkColorScheme":{"primary":"primary","onPrimary":"onPrimary","primaryContainer":"primaryContainer","onPrimaryContainer":"onPrimaryContainer","inversePrimary":"inversePrimary","secondary":"secondary","onSecondary":"onSecondary","secondaryContainer":"secondaryContainer","onSecondaryContainer":"onSecondaryContainer","tertiary":"tertiary","onTertiary":"onTertiary","tertiaryContainer":"tertiaryContainer","onTertiaryContainer":"onTertiaryContainer","background":"background","onBackground":"onBackground","surface":"surface","onSurface":"onSurface","surfaceVariant":"surfaceVariant","onSurfaceVariant":"onSurfaceVariant","surfaceTint":"surfaceTint","inverseSurface":"inverseSurface","inverseOnSurface":"inverseOnSurface","error":"error","onError":"onError","errorContainer":"errorContainer","onErrorContainer":"onErrorContainer","outline":"outline","outlineVariant":"outlineVariant","scrim":"scrim","surfaceBright":"surfaceBright","surfaceDim":"surfaceDim","surfaceContainer":"surfaceContainer","surfaceContainerHigh":"surfaceContainerHigh","surfaceContainerHighest":"surfaceContainerHighest","surfaceContainerLow":"surfaceContainerLow","surfaceContainerLowest":"surfaceContainerLowest","primaryFixed":"primaryFixed","primaryFixedDim":"primaryFixedDim","onPrimaryFixed":"onPrimaryFixed","onPrimaryFixedVariant":"onPrimaryFixedVariant","secondaryFixed":"secondaryFixed","secondaryFixedDim":"secondaryFixedDim","onSecondaryFixed":"onSecondaryFixed","onSecondaryFixedVariant":"onSecondaryFixedVariant","tertiaryFixed":"tertiaryFixed","tertiaryFixedDim":"tertiaryFixedDim","onTertiaryFixed":"onTertiaryFixed","onTertiaryFixedVariant":"onTertiaryFixedVariant"}}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                SetThemeEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    colorsScheme = SetThemeEventSchema.ColorsScheme(
                        lightColorScheme = SetThemeEventSchema.ColorScheme(
                            primary = "primary",
                            onPrimary = "onPrimary",
                            primaryContainer = "primaryContainer",
                            onPrimaryContainer = "onPrimaryContainer",
                            inversePrimary = "inversePrimary",
                            secondary = "secondary",
                            onSecondary = "onSecondary",
                            secondaryContainer = "secondaryContainer",
                            onSecondaryContainer = "onSecondaryContainer",
                            tertiary = "tertiary",
                            onTertiary = "onTertiary",
                            tertiaryContainer = "tertiaryContainer",
                            onTertiaryContainer = "onTertiaryContainer",
                            background = "background",
                            onBackground = "onBackground",
                            surface = "surface",
                            onSurface = "onSurface",
                            surfaceVariant = "surfaceVariant",
                            onSurfaceVariant = "onSurfaceVariant",
                            surfaceTint = "surfaceTint",
                            inverseSurface = "inverseSurface",
                            inverseOnSurface = "inverseOnSurface",
                            error = "error",
                            onError = "onError",
                            errorContainer = "errorContainer",
                            onErrorContainer = "onErrorContainer",
                            outline = "outline",
                            outlineVariant = "outlineVariant",
                            scrim = "scrim",
                            surfaceBright = "surfaceBright",
                            surfaceDim = "surfaceDim",
                            surfaceContainer = "surfaceContainer",
                            surfaceContainerHigh = "surfaceContainerHigh",
                            surfaceContainerHighest = "surfaceContainerHighest",
                            surfaceContainerLow = "surfaceContainerLow",
                            surfaceContainerLowest = "surfaceContainerLowest",
                            primaryFixed = "primaryFixed",
                            primaryFixedDim = "primaryFixedDim",
                            onPrimaryFixed = "onPrimaryFixed",
                            onPrimaryFixedVariant = "onPrimaryFixedVariant",
                            secondaryFixed = "secondaryFixed",
                            secondaryFixedDim = "secondaryFixedDim",
                            onSecondaryFixed = "onSecondaryFixed",
                            onSecondaryFixedVariant = "onSecondaryFixedVariant",
                            tertiaryFixed = "tertiaryFixed",
                            tertiaryFixedDim = "tertiaryFixedDim",
                            onTertiaryFixed = "onTertiaryFixed",
                            onTertiaryFixedVariant = "onTertiaryFixedVariant"
                        ),
                        darkColorScheme = SetThemeEventSchema.ColorScheme(
                            primary = "primary",
                            onPrimary = "onPrimary",
                            primaryContainer = "primaryContainer",
                            onPrimaryContainer = "onPrimaryContainer",
                            inversePrimary = "inversePrimary",
                            secondary = "secondary",
                            onSecondary = "onSecondary",
                            secondaryContainer = "secondaryContainer",
                            onSecondaryContainer = "onSecondaryContainer",
                            tertiary = "tertiary",
                            onTertiary = "onTertiary",
                            tertiaryContainer = "tertiaryContainer",
                            onTertiaryContainer = "onTertiaryContainer",
                            background = "background",
                            onBackground = "onBackground",
                            surface = "surface",
                            onSurface = "onSurface",
                            surfaceVariant = "surfaceVariant",
                            onSurfaceVariant = "onSurfaceVariant",
                            surfaceTint = "surfaceTint",
                            inverseSurface = "inverseSurface",
                            inverseOnSurface = "inverseOnSurface",
                            error = "error",
                            onError = "onError",
                            errorContainer = "errorContainer",
                            onErrorContainer = "onErrorContainer",
                            outline = "outline",
                            outlineVariant = "outlineVariant",
                            scrim = "scrim",
                            surfaceBright = "surfaceBright",
                            surfaceDim = "surfaceDim",
                            surfaceContainer = "surfaceContainer",
                            surfaceContainerHigh = "surfaceContainerHigh",
                            surfaceContainerHighest = "surfaceContainerHighest",
                            surfaceContainerLow = "surfaceContainerLow",
                            surfaceContainerLowest = "surfaceContainerLowest",
                            primaryFixed = "primaryFixed",
                            primaryFixedDim = "primaryFixedDim",
                            onPrimaryFixed = "onPrimaryFixed",
                            onPrimaryFixedVariant = "onPrimaryFixedVariant",
                            secondaryFixed = "secondaryFixed",
                            secondaryFixedDim = "secondaryFixedDim",
                            onSecondaryFixed = "onSecondaryFixed",
                            onSecondaryFixedVariant = "onSecondaryFixedVariant",
                            tertiaryFixed = "tertiaryFixed",
                            tertiaryFixedDim = "tertiaryFixedDim",
                            onTertiaryFixed = "onTertiaryFixed",
                            onTertiaryFixedVariant = "onTertiaryFixedVariant"
                        )
                    )
                ),
                decoded
            )
        }
    }

    @Test
    fun colorsSchemeTravelsWithEveryField() = testCase {
        val schema = given {
            SetThemeEventSchema.ColorsScheme(
                lightColorScheme = SetThemeEventSchema.ColorScheme(
                    primary = "primary",
                    onPrimary = "onPrimary",
                    primaryContainer = "primaryContainer",
                    onPrimaryContainer = "onPrimaryContainer",
                    inversePrimary = "inversePrimary",
                    secondary = "secondary",
                    onSecondary = "onSecondary",
                    secondaryContainer = "secondaryContainer",
                    onSecondaryContainer = "onSecondaryContainer",
                    tertiary = "tertiary",
                    onTertiary = "onTertiary",
                    tertiaryContainer = "tertiaryContainer",
                    onTertiaryContainer = "onTertiaryContainer",
                    background = "background",
                    onBackground = "onBackground",
                    surface = "surface",
                    onSurface = "onSurface",
                    surfaceVariant = "surfaceVariant",
                    onSurfaceVariant = "onSurfaceVariant",
                    surfaceTint = "surfaceTint",
                    inverseSurface = "inverseSurface",
                    inverseOnSurface = "inverseOnSurface",
                    error = "error",
                    onError = "onError",
                    errorContainer = "errorContainer",
                    onErrorContainer = "onErrorContainer",
                    outline = "outline",
                    outlineVariant = "outlineVariant",
                    scrim = "scrim",
                    surfaceBright = "surfaceBright",
                    surfaceDim = "surfaceDim",
                    surfaceContainer = "surfaceContainer",
                    surfaceContainerHigh = "surfaceContainerHigh",
                    surfaceContainerHighest = "surfaceContainerHighest",
                    surfaceContainerLow = "surfaceContainerLow",
                    surfaceContainerLowest = "surfaceContainerLowest",
                    primaryFixed = "primaryFixed",
                    primaryFixedDim = "primaryFixedDim",
                    onPrimaryFixed = "onPrimaryFixed",
                    onPrimaryFixedVariant = "onPrimaryFixedVariant",
                    secondaryFixed = "secondaryFixed",
                    secondaryFixedDim = "secondaryFixedDim",
                    onSecondaryFixed = "onSecondaryFixed",
                    onSecondaryFixedVariant = "onSecondaryFixedVariant",
                    tertiaryFixed = "tertiaryFixed",
                    tertiaryFixedDim = "tertiaryFixedDim",
                    onTertiaryFixed = "onTertiaryFixed",
                    onTertiaryFixedVariant = "onTertiaryFixedVariant"
                ),
                darkColorScheme = SetThemeEventSchema.ColorScheme(
                    primary = "primary",
                    onPrimary = "onPrimary",
                    primaryContainer = "primaryContainer",
                    onPrimaryContainer = "onPrimaryContainer",
                    inversePrimary = "inversePrimary",
                    secondary = "secondary",
                    onSecondary = "onSecondary",
                    secondaryContainer = "secondaryContainer",
                    onSecondaryContainer = "onSecondaryContainer",
                    tertiary = "tertiary",
                    onTertiary = "onTertiary",
                    tertiaryContainer = "tertiaryContainer",
                    onTertiaryContainer = "onTertiaryContainer",
                    background = "background",
                    onBackground = "onBackground",
                    surface = "surface",
                    onSurface = "onSurface",
                    surfaceVariant = "surfaceVariant",
                    onSurfaceVariant = "onSurfaceVariant",
                    surfaceTint = "surfaceTint",
                    inverseSurface = "inverseSurface",
                    inverseOnSurface = "inverseOnSurface",
                    error = "error",
                    onError = "onError",
                    errorContainer = "errorContainer",
                    onErrorContainer = "onErrorContainer",
                    outline = "outline",
                    outlineVariant = "outlineVariant",
                    scrim = "scrim",
                    surfaceBright = "surfaceBright",
                    surfaceDim = "surfaceDim",
                    surfaceContainer = "surfaceContainer",
                    surfaceContainerHigh = "surfaceContainerHigh",
                    surfaceContainerHighest = "surfaceContainerHighest",
                    surfaceContainerLow = "surfaceContainerLow",
                    surfaceContainerLowest = "surfaceContainerLowest",
                    primaryFixed = "primaryFixed",
                    primaryFixedDim = "primaryFixedDim",
                    onPrimaryFixed = "onPrimaryFixed",
                    onPrimaryFixedVariant = "onPrimaryFixedVariant",
                    secondaryFixed = "secondaryFixed",
                    secondaryFixedDim = "secondaryFixedDim",
                    onSecondaryFixed = "onSecondaryFixed",
                    onSecondaryFixedVariant = "onSecondaryFixedVariant",
                    tertiaryFixed = "tertiaryFixed",
                    tertiaryFixedDim = "tertiaryFixedDim",
                    onTertiaryFixed = "onTertiaryFixed",
                    onTertiaryFixedVariant = "onTertiaryFixedVariant"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(SetThemeEventSchema.ColorsScheme.serializer(), schema) }

        then {
            assertEquals(setOf("lightColorScheme", "darkColorScheme"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun colorSchemeTravelsWithEveryField() = testCase {
        val schema = given {
            SetThemeEventSchema.ColorScheme(
                primary = "primary",
                onPrimary = "onPrimary",
                primaryContainer = "primaryContainer",
                onPrimaryContainer = "onPrimaryContainer",
                inversePrimary = "inversePrimary",
                secondary = "secondary",
                onSecondary = "onSecondary",
                secondaryContainer = "secondaryContainer",
                onSecondaryContainer = "onSecondaryContainer",
                tertiary = "tertiary",
                onTertiary = "onTertiary",
                tertiaryContainer = "tertiaryContainer",
                onTertiaryContainer = "onTertiaryContainer",
                background = "background",
                onBackground = "onBackground",
                surface = "surface",
                onSurface = "onSurface",
                surfaceVariant = "surfaceVariant",
                onSurfaceVariant = "onSurfaceVariant",
                surfaceTint = "surfaceTint",
                inverseSurface = "inverseSurface",
                inverseOnSurface = "inverseOnSurface",
                error = "error",
                onError = "onError",
                errorContainer = "errorContainer",
                onErrorContainer = "onErrorContainer",
                outline = "outline",
                outlineVariant = "outlineVariant",
                scrim = "scrim",
                surfaceBright = "surfaceBright",
                surfaceDim = "surfaceDim",
                surfaceContainer = "surfaceContainer",
                surfaceContainerHigh = "surfaceContainerHigh",
                surfaceContainerHighest = "surfaceContainerHighest",
                surfaceContainerLow = "surfaceContainerLow",
                surfaceContainerLowest = "surfaceContainerLowest",
                primaryFixed = "primaryFixed",
                primaryFixedDim = "primaryFixedDim",
                onPrimaryFixed = "onPrimaryFixed",
                onPrimaryFixedVariant = "onPrimaryFixedVariant",
                secondaryFixed = "secondaryFixed",
                secondaryFixedDim = "secondaryFixedDim",
                onSecondaryFixed = "onSecondaryFixed",
                onSecondaryFixedVariant = "onSecondaryFixedVariant",
                tertiaryFixed = "tertiaryFixed",
                tertiaryFixedDim = "tertiaryFixedDim",
                onTertiaryFixed = "onTertiaryFixed",
                onTertiaryFixedVariant = "onTertiaryFixedVariant"
            )
        }

        val wire = whenever { Contract.roundTrip(SetThemeEventSchema.ColorScheme.serializer(), schema) }

        then {
            assertEquals(setOf("primary", "onPrimary", "primaryContainer", "onPrimaryContainer", "inversePrimary", "secondary", "onSecondary", "secondaryContainer", "onSecondaryContainer", "tertiary", "onTertiary", "tertiaryContainer", "onTertiaryContainer", "background", "onBackground", "surface", "onSurface", "surfaceVariant", "onSurfaceVariant", "surfaceTint", "inverseSurface", "inverseOnSurface", "error", "onError", "errorContainer", "onErrorContainer", "outline", "outlineVariant", "scrim", "surfaceBright", "surfaceDim", "surfaceContainer", "surfaceContainerHigh", "surfaceContainerHighest", "surfaceContainerLow", "surfaceContainerLowest", "primaryFixed", "primaryFixedDim", "onPrimaryFixed", "onPrimaryFixedVariant", "secondaryFixed", "secondaryFixedDim", "onSecondaryFixed", "onSecondaryFixedVariant", "tertiaryFixed", "tertiaryFixedDim", "onTertiaryFixed", "onTertiaryFixedVariant"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
