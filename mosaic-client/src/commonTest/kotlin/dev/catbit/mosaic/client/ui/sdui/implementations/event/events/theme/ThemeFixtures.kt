package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.ui.theme.MosaicColors
import dev.catbit.mosaic.core.data.schemas.event.events.theme.SetThemeEventSchema
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

val colorRoles = listOf("primary", "onPrimary", "primaryContainer", "onPrimaryContainer", "inversePrimary", "secondary", "onSecondary", "secondaryContainer", "onSecondaryContainer", "tertiary", "onTertiary", "tertiaryContainer", "onTertiaryContainer", "background", "onBackground", "surface", "onSurface", "surfaceVariant", "onSurfaceVariant", "surfaceTint", "inverseSurface", "inverseOnSurface", "error", "onError", "errorContainer", "onErrorContainer", "outline", "outlineVariant", "scrim", "surfaceBright", "surfaceDim", "surfaceContainer", "surfaceContainerHigh", "surfaceContainerHighest", "surfaceContainerLow", "surfaceContainerLowest", "primaryFixed", "primaryFixedDim", "onPrimaryFixed", "onPrimaryFixedVariant", "secondaryFixed", "secondaryFixedDim", "onSecondaryFixed", "onSecondaryFixedVariant", "tertiaryFixed", "tertiaryFixedDim", "onTertiaryFixed", "onTertiaryFixedVariant", )

/** A scheme whose every role has its own color, [base] plus the role's position. */
fun distinctScheme(base: Int): SetThemeEventSchema.ColorScheme = Json.decodeFromJsonElement(
    SetThemeEventSchema.ColorScheme.serializer(),
    JsonObject(colorRoles.mapIndexed { index, role -> role to JsonPrimitive("#" + (base + index).toString(16).padStart(6, '0')) }.toMap())
)

/** The Material scheme with each role, by name, set to [color] of that role's name. */
fun materialScheme(color: (String) -> Color) = ColorScheme(
        primary = color("primary"),
        onPrimary = color("onPrimary"),
        primaryContainer = color("primaryContainer"),
        onPrimaryContainer = color("onPrimaryContainer"),
        inversePrimary = color("inversePrimary"),
        secondary = color("secondary"),
        onSecondary = color("onSecondary"),
        secondaryContainer = color("secondaryContainer"),
        onSecondaryContainer = color("onSecondaryContainer"),
        tertiary = color("tertiary"),
        onTertiary = color("onTertiary"),
        tertiaryContainer = color("tertiaryContainer"),
        onTertiaryContainer = color("onTertiaryContainer"),
        background = color("background"),
        onBackground = color("onBackground"),
        surface = color("surface"),
        onSurface = color("onSurface"),
        surfaceVariant = color("surfaceVariant"),
        onSurfaceVariant = color("onSurfaceVariant"),
        surfaceTint = color("surfaceTint"),
        inverseSurface = color("inverseSurface"),
        inverseOnSurface = color("inverseOnSurface"),
        error = color("error"),
        onError = color("onError"),
        errorContainer = color("errorContainer"),
        onErrorContainer = color("onErrorContainer"),
        outline = color("outline"),
        outlineVariant = color("outlineVariant"),
        scrim = color("scrim"),
        surfaceBright = color("surfaceBright"),
        surfaceDim = color("surfaceDim"),
        surfaceContainer = color("surfaceContainer"),
        surfaceContainerHigh = color("surfaceContainerHigh"),
        surfaceContainerHighest = color("surfaceContainerHighest"),
        surfaceContainerLow = color("surfaceContainerLow"),
        surfaceContainerLowest = color("surfaceContainerLowest"),
        primaryFixed = color("primaryFixed"),
        primaryFixedDim = color("primaryFixedDim"),
        onPrimaryFixed = color("onPrimaryFixed"),
        onPrimaryFixedVariant = color("onPrimaryFixedVariant"),
        secondaryFixed = color("secondaryFixed"),
        secondaryFixedDim = color("secondaryFixedDim"),
        onSecondaryFixed = color("onSecondaryFixed"),
        onSecondaryFixedVariant = color("onSecondaryFixedVariant"),
        tertiaryFixed = color("tertiaryFixed"),
        tertiaryFixedDim = color("tertiaryFixedDim"),
        onTertiaryFixed = color("onTertiaryFixed"),
        onTertiaryFixedVariant = color("onTertiaryFixedVariant")
)

/** The Material scheme [distinctScheme] of [base] must become. */
fun expectedScheme(base: Int) = materialScheme { role -> Color(0xFF000000 or (base + colorRoles.indexOf(role)).toLong()) }

val EventHarness.colors get() = screen.koin.get<MosaicColors>()
