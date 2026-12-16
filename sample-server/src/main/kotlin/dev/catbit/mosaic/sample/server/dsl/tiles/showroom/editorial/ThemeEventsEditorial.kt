package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders.oceanTheme
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorOnError
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondary
import dev.catbit.mosaic.server.builder.color.themeColorOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondary
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurface
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.theme.ResetTheme
import dev.catbit.mosaic.server.builder.event.builders.theme.SetColorMode
import dev.catbit.mosaic.server.builder.event.builders.theme.SetTheme
import dev.catbit.mosaic.server.builder.event.builders.theme.colorModeDark
import dev.catbit.mosaic.server.builder.event.builders.theme.colorModeLight
import dev.catbit.mosaic.server.builder.event.builders.theme.colorModeSystemDefault
import dev.catbit.mosaic.server.builder.event.builders.theme.colorsScheme
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge

internal fun themeEventsEditorial() = mapOf(
    "SetTheme" to setThemeEditorial(),
    "ResetTheme" to resetThemeEditorial(),
    "SetColorMode" to setColorModeEditorial(),
)

private val emberLight = oceanTheme.lightColorScheme.copy(
    primary = "#A33B00", onPrimary = "#FFFFFF", primaryContainer = "#FFDBCC", onPrimaryContainer = "#360F00",
    inversePrimary = "#FFB599", secondary = "#77574A", secondaryContainer = "#FFDBCC", onSecondaryContainer = "#2B160D",
    tertiary = "#6A5E2F", tertiaryContainer = "#F3E2A7", onTertiaryContainer = "#221B00", surfaceTint = "#A33B00",
)

private val emberDark = oceanTheme.darkColorScheme.copy(
    primary = "#FFB599", onPrimary = "#591D00", primaryContainer = "#7E2B00", onPrimaryContainer = "#FFDBCC",
    inversePrimary = "#A33B00", secondary = "#E7BDAE", secondaryContainer = "#5D4034", onSecondaryContainer = "#FFDBCC",
    tertiary = "#D6C68D", tertiaryContainer = "#524619", onTertiaryContainer = "#F3E2A7", surfaceTint = "#FFB599",
)

private val emberTheme = colorsScheme(lightColorScheme = emberLight, darkColorScheme = emberDark)

private val emberLightOceanDark = colorsScheme(lightColorScheme = emberLight, darkColorScheme = oceanTheme.darkColorScheme)

private fun EventSchemaBuilderScope.applyOcean(prefix: String) {
    SetTheme(
        trigger = EventTriggers.onClick(),
        colorsScheme = oceanTheme,
        events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "Ocean applied · onSuccess") }
    )
}

private fun EventSchemaBuilderScope.applyEmber(prefix: String) {
    SetTheme(
        trigger = EventTriggers.onClick(),
        colorsScheme = emberTheme,
        events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "Ember applied · onSuccess") }
    )
}

private fun EventSchemaBuilderScope.backToDefault(prefix: String) {
    ResetTheme(
        trigger = EventTriggers.onClick(),
        events = {
            SetColorMode(
                trigger = EventTriggers.onSuccess(),
                colorMode = colorModeLight(),
                events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "Back to the default theme and light mode") }
            )
        }
    )
}

private fun TileSchemaBuilderScope.chip(label: String, background: ColorSchema, content: ColorSchema, width: Int = 88) {
    Box(
        alignment = alignToCenter(),
        style = {
            size(width = fixedHorizontally(width), height = fixedVertically(40))
            background(background)
            clip(roundedCornerShape(12))
        }
    ) { SimpleText(text = label, typography = typographyLabelLarge(), color = content) }
}

private fun TileSchemaBuilderScope.swatches() {
    FlowRow(
        style = editFull,
        horizontalArrangement = arrangeHorizontallySpacedBy(8),
        verticalArrangement = arrangeVerticallySpacedBy(8),
    ) {
        chip("Primary", color(themeColorPrimary()), color(themeColorOnPrimary()))
        chip("Secondary", color(themeColorSecondary()), color(themeColorOnSecondary()))
        chip("Tertiary", color(themeColorTertiary()), color(themeColorOnTertiary()))
        chip("Surface", color(themeColorSurfaceContainerHighest()), color(themeColorOnSurface()))
        chip("Error", color(themeColorError()), color(themeColorOnError()))
    }
}

private fun TileSchemaBuilderScope.containerSwatches() {
    FlowRow(
        style = editFull,
        horizontalArrangement = arrangeHorizontallySpacedBy(8),
        verticalArrangement = arrangeVerticallySpacedBy(8),
    ) {
        chip("Primary container", color(themeColorPrimaryContainer()), color(themeColorOnPrimaryContainer()), width = 150)
        chip("Secondary container", color(themeColorSecondaryContainer()), color(themeColorOnSecondaryContainer()), width = 160)
        chip("Tertiary container", color(themeColorTertiaryContainer()), color(themeColorOnTertiaryContainer()), width = 150)
        chip("Surface", color(themeColorSurface()), color(themeColorOnSurface()), width = 100)
    }
}

private fun TileSchemaBuilderScope.themeStage(prefix: String, line: String = "Default theme", withContainers: Boolean = false) {
    SimpleText(id = "${prefix}_result", text = line, typography = typographyBodyMedium(), style = editFull)
    swatches()
    if (withContainers) containerSwatches()
}

private fun EventSchemaBuilderScope.modeButtonEvent(prefix: String, mode: String) {
    when (mode) {
        "Light" -> SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeLight(), events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "Light · onSuccess") })
        "Dark" -> SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeDark(), events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "Dark · onSuccess") })
        else -> SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeSystemDefault(), events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "SystemDefault · onSuccess") })
    }
}

private fun TileSchemaBuilderScope.modeButtons(prefix: String) {
    editButton("Light") { modeButtonEvent(prefix, "Light") }
    editButton("Dark", tonal = false) { modeButtonEvent(prefix, "Dark") }
    editButton("SystemDefault", tonal = false) { modeButtonEvent(prefix, "SystemDefault") }
}

private val fullSchemeCode = """
    colorScheme(
        primary = "#006874", onPrimary = "#FFFFFF", primaryContainer = "#9EEFFD", onPrimaryContainer = "#001F24", inversePrimary = "#83D2E0",
        secondary = "#4A6267", onSecondary = "#FFFFFF", secondaryContainer = "#CDE7EC", onSecondaryContainer = "#051F23",
        tertiary = "#535D7E", onTertiary = "#FFFFFF", tertiaryContainer = "#DAE1FF", onTertiaryContainer = "#101A37",
        background = "#FAFDFD", onBackground = "#191C1D", surface = "#FAFDFD", onSurface = "#191C1D",
        surfaceVariant = "#DBE4E6", onSurfaceVariant = "#3F484A", surfaceTint = "#006874",
        inverseSurface = "#2E3132", inverseOnSurface = "#EFF1F1",
        error = "#BA1A1A", onError = "#FFFFFF", errorContainer = "#FFDAD6", onErrorContainer = "#410002",
        outline = "#6F797A", outlineVariant = "#BFC8CA", scrim = "#000000",
        surfaceBright = "#FAFDFD", surfaceDim = "#DAD9D9",
        surfaceContainer = "#EEF0F0", surfaceContainerHigh = "#E8EBEB", surfaceContainerHighest = "#E2E5E5",
        surfaceContainerLow = "#F4F6F6", surfaceContainerLowest = "#FFFFFF",
        primaryFixed = "#9EEFFD", primaryFixedDim = "#83D2E0", onPrimaryFixed = "#001F24", onPrimaryFixedVariant = "#004F58",
        secondaryFixed = "#CDE7EC", secondaryFixedDim = "#B1CBD0", onSecondaryFixed = "#051F23", onSecondaryFixedVariant = "#334B4F",
        tertiaryFixed = "#DAE1FF", tertiaryFixedDim = "#BBC6EA", onTertiaryFixed = "#101A37", onTertiaryFixedVariant = "#3C4664",
    )
""".trimIndent()

private fun setThemeEditorial() = ShowroomEditorial(
    summary = "Replaces the colors of the whole app, light and dark, at runtime.",
    overview = "SetTheme installs a complete pair of Material 3 color schemes, one for light and one for dark, in the app. Every tile that draws with a theme role (color(themeColorPrimary()) and the others) changes at once, on every screen, not only the one that fired the event. Tiles with a fixed hex color do not change.\n\n" +
        "The pair is a full replacement: each scheme has all 48 roles, as hex strings, with no defaults, so nothing is inherited from the previous theme or from the app's own colors. The mode is untouched: if the app follows the system, it keeps following it, and only the values each mode resolves to change. onSuccess is the only trigger and fires every time, after the schemes were applied.\n\n" +
        "The theme lives in memory in the client. It survives navigating between screens and is gone when the page or the app restarts, or when ResetTheme runs.",
    use = listOf(
        "Branding that depends on who signed in.",
        "A theme the user picks in settings.",
        "A campaign or season that recolors the app without a release.",
    ),
    avoid = listOf(
        "Choosing light or dark: SetColorMode does that without sending colors.",
        "Coloring one tile: a hex color in its own style is enough.",
        "Sending a partial scheme: all 48 roles of both modes are required.",
    ),
    mainDemo = {
        themeStage("sth_m")
        editButtons {
            editButton("Apply ocean") { applyOcean("sth_m") }
            editButton("Apply ember", tonal = false) { applyEmber("sth_m") }
            editButton("Back to default", tonal = false) { backToDefault("sth_m") }
        }
    },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "colorsScheme",
            signature = "colorsScheme = colorsScheme(lightColorScheme, darkColorScheme)",
            description = "The pair of schemes to install, built with colorsScheme(lightColorScheme, darkColorScheme). Both are required and both are installed in the same call. Applying a second pair replaces the first completely: press Ocean and then Ember, and nothing of the ocean stays. Applying the same pair twice changes nothing and still fires onSuccess. The swatches below are tiles that use theme roles, and the page itself, its buttons and cards change too.",
            demo = {
                themeStage("sth_c", withContainers = true)
                editButtons {
                    editButton("Ocean") { applyOcean("sth_c") }
                    editButton("Ember", tonal = false) { applyEmber("sth_c") }
                    editButton("Ember again", tonal = false) { applyEmber("sth_c") }
                    editButton("Back to default", tonal = false) { backToDefault("sth_c") }
                }
            },
            code = """
                SetTheme(
                    trigger = EventTriggers.onClick(),
                    colorsScheme = colorsScheme(
                        lightColorScheme = emberLight,
                        darkColorScheme = emberDark
                    )
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "lightColorScheme and darkColorScheme",
            signature = "lightColorScheme: ColorScheme, darkColorScheme: ColorScheme",
            description = "The two halves of the pair. Only the half of the active mode is visible at a time: light shows the light one and dark shows the dark one, and the app switches between them without another SetTheme. In this demo the pair has the ember colors in the light half and the ocean colors in the dark half. Press Apply, then Light and Dark below and read the swatches: warm in light, teal in dark. SystemDefault follows the system of the device or browser.",
            demo = {
                themeStage("sth_h", withContainers = true)
                editButtons {
                    editButton("Apply the mixed pair") {
                        SetTheme(
                            trigger = EventTriggers.onClick(),
                            colorsScheme = emberLightOceanDark,
                            events = { setText(EventTriggers.onSuccess(), "sth_h_result", "Mixed pair applied · onSuccess") }
                        )
                    }
                    modeButtons("sth_h")
                    editButton("Back to default", tonal = false) { backToDefault("sth_h") }
                }
            },
            code = """
                SetTheme(
                    trigger = EventTriggers.onClick(),
                    colorsScheme = colorsScheme(
                        lightColorScheme = emberLight,
                        darkColorScheme = oceanDark
                    )
                )
                SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeDark())
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "colorScheme: the 48 roles",
            signature = "colorScheme(primary, onPrimary, ... 48 hex strings)",
            description = "One complete Material 3 scheme. Every parameter is required, because a missing role has no sensible default: the function has no defaults and the event has no partial form. The roles come in families, and each on-role is the color of the content drawn over its role, so a pair has to keep enough contrast. The easiest way to build a new theme is to copy a scheme that works and change the accent families, which is what the ember theme does with the ocean one. The container demo below shows the pairs of the active theme.",
            reference = listOf(
                ShowroomProperty("primary family", "5 roles", "required", "primary, onPrimary, primaryContainer, onPrimaryContainer, inversePrimary. The main accent: filled buttons, selected states and key actions."),
                ShowroomProperty("secondary family", "4 roles", "required", "secondary, onSecondary, secondaryContainer, onSecondaryContainer. A quieter accent, used by tonal buttons and chips."),
                ShowroomProperty("tertiary family", "4 roles", "required", "tertiary, onTertiary, tertiaryContainer, onTertiaryContainer. A contrasting accent for highlights."),
                ShowroomProperty("background and surface", "9 roles", "required", "background, onBackground, surface, onSurface, surfaceVariant, onSurfaceVariant, surfaceTint, inverseSurface, inverseOnSurface. The page and the content over it."),
                ShowroomProperty("error family", "4 roles", "required", "error, onError, errorContainer, onErrorContainer. Failures and destructive actions."),
                ShowroomProperty("outline and scrim", "3 roles", "required", "outline, outlineVariant, scrim. Borders, dividers and the veil behind dialogs."),
                ShowroomProperty("surface tones", "7 roles", "required", "surfaceBright, surfaceDim, surfaceContainer, surfaceContainerHigh, surfaceContainerHighest, surfaceContainerLow, surfaceContainerLowest. The elevation steps of cards and sheets."),
                ShowroomProperty("fixed accents", "12 roles", "required", "primaryFixed, primaryFixedDim, onPrimaryFixed, onPrimaryFixedVariant, and the same four for secondary and tertiary. Colors that stay the same in light and dark."),
            ),
            referenceHeaders = Triple("Family", "Count", "Roles and what they are for"),
            demo = {
                themeStage("sth_r", withContainers = true)
                editButtons {
                    editButton("Ocean") { applyOcean("sth_r") }
                    editButton("Ember", tonal = false) { applyEmber("sth_r") }
                    editButton("Back to default", tonal = false) { backToDefault("sth_r") }
                }
            },
            code = fullSchemeCode
        ),
        ShowroomPropertyGuide(
            name = "The hex strings",
            signature = "\"#RRGGBB\", \"RRGGBB\", \"#AARRGGBB\"",
            description = "Each role is a string. The # is optional. Six digits are an opaque color, and eight digits are alpha first (AARRGGBB). A string the client cannot parse as hex becomes an unspecified color instead of failing the event, so onSuccess still fires and the role simply has no color. Other lengths are read as a raw number, so \"FFF\" is not white: it becomes the color 0x00000FFF, which is fully transparent. These buttons write the same ember scheme but change only the tertiary role, so the Tertiary swatch is the one to read. The last two buttons show the invalid text and the three-digit form, and both leave the swatch with no background.",
            demo = {
                themeStage("sth_x")
                editButtons {
                    editButton("#RRGGBB") { hexTertiary("sth_x", "#C2185B", "#FF80AB", "#RRGGBB") }
                    editButton("RRGGBB, no #", tonal = false) { hexTertiary("sth_x", "C2185B", "FF80AB", "RRGGBB") }
                    editButton("#AARRGGBB, half alpha", tonal = false) { hexTertiary("sth_x", "#80C2185B", "#80FF80AB", "#AARRGGBB") }
                    editButton("Invalid text", tonal = false) { hexTertiary("sth_x", "not-a-color", "not-a-color", "Invalid text") }
                    editButton("Three digits, FFF", tonal = false) { hexTertiary("sth_x", "FFF", "FFF", "FFF") }
                    editButton("Back to default", tonal = false) { backToDefault("sth_x") }
                }
            },
            code = """
                SetTheme(
                    trigger = EventTriggers.onClick(),
                    colorsScheme = colorsScheme(
                        lightColorScheme = emberLight.copy(tertiary = "#80C2185B"),
                        darkColorScheme = emberDark.copy(tertiary = "#80FF80AB")
                    )
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "onSuccess",
            signature = "onSuccess",
            description = "The only trigger. It fires after the schemes were applied, always, and carries no data. There is no onFailure: the runner has nothing that can fail, and an invalid color does not throw. Use it for what should follow the change, like confirming to the user. The line under the buttons is written by an UpdateTiles that hangs on onSuccess.",
            demo = {
                themeStage("sth_s", "Nothing applied yet")
                editButtons {
                    editButton("Apply ember") { applyEmber("sth_s") }
                    editButton("Back to default", tonal = false) { backToDefault("sth_s") }
                }
            },
            code = """
                SetTheme(
                    trigger = EventTriggers.onClick(),
                    colorsScheme = emberTheme,
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Ember applied")) })
                    }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "A theme picker in settings",
            scenario = "Three choices: the default, ocean and ember. Each button installs its theme and writes which one is active, and the line starts on Default, so it is never blank. Default uses ResetTheme, because the default scheme is the one the app was built with, not one the server knows.",
            code = """
                Button(text = "Ocean", events = {
                    SetTheme(trigger = EventTriggers.onClick(), colorsScheme = oceanTheme, events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("current", inlineTileUpdateData("text" to "Current: Ocean")) })
                    })
                })
                Button(text = "Default", events = {
                    ResetTheme(trigger = EventTriggers.onClick(), events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("current", inlineTileUpdateData("text" to "Current: Default")) })
                    })
                })
            """.trimIndent(),
            demo = {
                SimpleText(id = "sth_u1_result", text = "Current: Default", typography = typographyBodyMedium(), style = editFull)
                editButtons {
                    editButton("Default", tonal = false) {
                        ResetTheme(trigger = EventTriggers.onClick(), events = { setText(EventTriggers.onSuccess(), "sth_u1_result", "Current: Default") })
                    }
                    editButton("Ocean") {
                        SetTheme(trigger = EventTriggers.onClick(), colorsScheme = oceanTheme, events = { setText(EventTriggers.onSuccess(), "sth_u1_result", "Current: Ocean") })
                    }
                    editButton("Ember") {
                        SetTheme(trigger = EventTriggers.onClick(), colorsScheme = emberTheme, events = { setText(EventTriggers.onSuccess(), "sth_u1_result", "Current: Ember") })
                    }
                }
            }
        ),
        ShowroomUseCase(
            title = "Branding that follows the account",
            scenario = "Signing in as the Acme account installs its brand colors, and signing out removes them, so the next person sees the default. The line starts on Signed out and always says which of the two states is active.",
            code = """
                Button(text = "Sign in as Acme", events = {
                    SetTheme(trigger = EventTriggers.onClick(), colorsScheme = emberTheme, events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("account", inlineTileUpdateData("text" to "Signed in as Acme")) })
                    })
                })
                Button(text = "Sign out", events = {
                    ResetTheme(trigger = EventTriggers.onClick(), events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("account", inlineTileUpdateData("text" to "Signed out")) })
                    })
                })
            """.trimIndent(),
            demo = {
                SimpleText(id = "sth_u2_result", text = "Signed out", typography = typographyBodyMedium(), style = editFull)
                editButtons {
                    editButton("Sign in as Acme") {
                        SetTheme(trigger = EventTriggers.onClick(), colorsScheme = emberTheme, events = { setText(EventTriggers.onSuccess(), "sth_u2_result", "Signed in as Acme") })
                    }
                    editButton("Sign out", tonal = false) {
                        ResetTheme(trigger = EventTriggers.onClick(), events = { setText(EventTriggers.onSuccess(), "sth_u2_result", "Signed out") })
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The change is global: every screen and every tile that uses theme roles follows it, and so does this page. Use Back to default whenever you want the showroom colors again."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A role that is not valid hex becomes an unspecified color, with no error and onSuccess still firing. Validate the strings on the server."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The theme is kept in memory only. Reloading the page or restarting the app goes back to the colors the app was built with."),
    ),
    related = listOf(
        eventRelation("ResetTheme", "Drops what SetTheme installed"),
        eventRelation("SetColorMode", "Picks light, dark or the system"),
        tileRelation("Button", "A tile that follows the theme roles"),
    ),
)

private fun EventSchemaBuilderScope.hexTertiary(prefix: String, light: String, dark: String, label: String) {
    SetTheme(
        trigger = EventTriggers.onClick(),
        colorsScheme = colorsScheme(
            lightColorScheme = emberLight.copy(tertiary = light),
            darkColorScheme = emberDark.copy(tertiary = dark)
        ),
        events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "Tertiary written as $label · onSuccess") }
    )
}

private fun resetThemeEditorial() = ShowroomEditorial(
    summary = "Drops the colors SetTheme installed and goes back to the app's own.",
    overview = "ResetTheme puts both color schemes back to the ones the app started with, which are the colors the client application was built with, not anything the server sent. It takes no parameters, does not read incoming data, and fires onSuccess every time, with no data.\n\n" +
        "It only touches the colors. The color mode is a separate setting: if a SetColorMode forced dark, the app stays dark after the reset, now with the default dark scheme. And when no SetTheme ran before, there is nothing to drop: the event does nothing visible and still fires onSuccess.",
    use = listOf(
        "Signing out of an account that had its own brand colors.",
        "A Default option in a theme picker.",
        "Leaving a temporary campaign theme.",
    ),
    avoid = listOf(
        "Going back to light or system mode: SetColorMode does that.",
        "Installing a known theme: SetTheme with that theme.",
        "Expecting it to undo a color mode.",
    ),
    mainDemo = {
        themeStage("rst_m")
        editButtons {
            editButton("Apply ember") { applyEmber("rst_m") }
            editButton("ResetTheme", tonal = false) {
                ResetTheme(trigger = EventTriggers.onClick(), events = { setText(EventTriggers.onSuccess(), "rst_m_result", "ResetTheme · onSuccess") })
            }
        }
    },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "What it resets",
            signature = "colors only, not the mode",
            description = "The two color schemes return to the app's defaults. The color mode stays. Press Dark, then Apply ember, then ResetTheme: the swatches lose the ember colors but the app stays dark, now with the default dark scheme. Back to light mode, and the default theme, with the last button.",
            demo = {
                themeStage("rst_k", withContainers = true)
                editButtons {
                    editButton("Dark") { modeButtonEvent("rst_k", "Dark") }
                    editButton("Apply ember", tonal = false) { applyEmber("rst_k") }
                    editButton("ResetTheme", tonal = false) {
                        ResetTheme(trigger = EventTriggers.onClick(), events = { setText(EventTriggers.onSuccess(), "rst_k_result", "ResetTheme · onSuccess, the mode was not touched") })
                    }
                    editButton("Back to default and light", tonal = false) { backToDefault("rst_k") }
                }
            },
            code = """
                SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeDark())
                SetTheme(trigger = EventTriggers.onClick(), colorsScheme = emberTheme)
                ResetTheme(trigger = EventTriggers.onClick())
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "With nothing to reset, and repeated",
            signature = "ResetTheme twice, or before any SetTheme",
            description = "The event is safe to run any number of times. With the default theme already active it changes nothing and still fires onSuccess, and pressing it twice in a row does the same as once. The line says onSuccess both times, with the swatches unchanged.",
            demo = {
                themeStage("rst_e", "Default theme, nothing applied")
                editButtons {
                    editButton("ResetTheme") {
                        ResetTheme(trigger = EventTriggers.onClick(), events = { setText(EventTriggers.onSuccess(), "rst_e_result", "ResetTheme · onSuccess, nothing changed") })
                    }
                    editButton("Apply ember", tonal = false) { applyEmber("rst_e") }
                }
            },
            code = """
                ResetTheme(
                    trigger = EventTriggers.onClick(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Reset")) })
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "onSuccess",
            signature = "onSuccess",
            description = "The only trigger. It fires after the reset, always, with no data, and nothing in the runner can fail, so there is no onFailure. Chain what should follow the reset onto it, like a confirmation.",
            demo = {
                themeStage("rst_s", "Nothing sent yet")
                editButtons {
                    editButton("Apply ember") { applyEmber("rst_s") }
                    editButton("ResetTheme", tonal = false) {
                        ResetTheme(trigger = EventTriggers.onClick(), events = { setText(EventTriggers.onSuccess(), "rst_s_result", "Reset done · onSuccess") })
                    }
                }
            },
            code = """
                ResetTheme(
                    trigger = EventTriggers.onClick(),
                    events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Colors restored") }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Sign out removes the brand",
            scenario = "Signed in as Acme the app wears the brand colors. Sign out drops them and writes Signed out, so the next person starts on the default. The line starts on Signed out.",
            code = """
                Button(text = "Sign out", events = {
                    ResetTheme(trigger = EventTriggers.onClick(), events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("account", inlineTileUpdateData("text" to "Signed out")) })
                    })
                })
            """.trimIndent(),
            demo = {
                SimpleText(id = "rst_u_result", text = "Signed out", typography = typographyBodyMedium(), style = editFull)
                editButtons {
                    editButton("Sign in as Acme") {
                        SetTheme(trigger = EventTriggers.onClick(), colorsScheme = emberTheme, events = { setText(EventTriggers.onSuccess(), "rst_u_result", "Signed in as Acme") })
                    }
                    editButton("Sign out", tonal = false) {
                        ResetTheme(trigger = EventTriggers.onClick(), events = { setText(EventTriggers.onSuccess(), "rst_u_result", "Signed out") })
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "It resets to the colors the client app was built with. The server does not know them, which is why this event exists next to SetTheme."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "To go back to the mode the app starts with as well, chain SetColorMode onto its onSuccess, as the Back to default buttons do. They use colorModeLight(), the mode this showroom starts in."),
    ),
    related = listOf(
        eventRelation("SetTheme", "Installs the colors this one drops"),
        eventRelation("SetColorMode", "The mode, which this event leaves alone"),
    ),
)

private fun setColorModeEditorial() = ShowroomEditorial(
    summary = "Chooses light, dark or the system setting for the whole app.",
    overview = "SetColorMode decides which of the two installed schemes is active: Light, Dark, or SystemDefault, which follows the device or the browser. It does not send colors, which is what separates it from SetTheme: the schemes stay as they are, only the active half changes. It does not read incoming data and fires onSuccess every time, with no data.\n\n" +
        "The mode is global and lives in memory, like the theme: every screen follows it at once, and a reload or restart goes back to the mode the app starts with, SystemDefault in the framework and Light in this showroom. The parameter has a default of colorModeSystemDefault(), so SetColorMode(trigger = ...) alone hands control back to the system.",
    use = listOf(
        "A light, dark or automatic choice in settings.",
        "Forcing dark for a screen that only reads well on dark.",
        "Handing control back to the system after a forced mode.",
    ),
    avoid = listOf(
        "Changing the colors themselves: SetTheme.",
        "Keeping the choice between visits: nothing is stored.",
        "Switching per tile: the mode is for the whole app.",
    ),
    mainDemo = {
        themeStage("scm_m", "Light")
        editButtons {
            modeButtons("scm_m")
            editButton("Back to default", tonal = false) { backToDefault("scm_m") }
        }
    },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "colorMode",
            signature = "colorMode: colorModeLight() | colorModeDark() | colorModeSystemDefault()",
            description = "Three values. Light always uses the light scheme and Dark always uses the dark one, whatever the system says. SystemDefault uses whichever the device or browser reports, and updates with it. The default of the parameter is SystemDefault. Press each button and read the swatches and the page itself: the surfaces go dark and light, and the line says which value was sent. Repeating the same value changes nothing and still fires onSuccess.",
            demo = {
                themeStage("scm_c", "Light", withContainers = true)
                editButtons {
                    modeButtons("scm_c")
                    editButton("Dark again", tonal = false) { modeButtonEvent("scm_c", "Dark") }
                    editButton("Back to default", tonal = false) { backToDefault("scm_c") }
                }
            },
            code = """
                SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeLight())
                SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeDark())
                SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeSystemDefault())
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "With SetTheme",
            signature = "SetColorMode after SetTheme",
            description = "The mode picks a half of the installed pair. Apply ember and switch between Light and Dark: both halves are ember, one light and one dark, and the swatches change between them without another SetTheme. ResetTheme does not change the mode, and SetColorMode does not change the colors.",
            demo = {
                themeStage("scm_t", "Default theme", withContainers = true)
                editButtons {
                    editButton("Apply ember") { applyEmber("scm_t") }
                    modeButtons("scm_t")
                    editButton("Back to default", tonal = false) { backToDefault("scm_t") }
                }
            },
            code = """
                SetTheme(trigger = EventTriggers.onClick(), colorsScheme = emberTheme)
                SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeDark())
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "onSuccess",
            signature = "onSuccess",
            description = "The only trigger. It fires after the mode was applied, always, with no data. Nothing in the runner can fail, so there is no onFailure. Use it to confirm the choice or to chain the next event.",
            demo = {
                themeStage("scm_s", "Nothing sent yet")
                editButtons {
                    editButton("Dark") { modeButtonEvent("scm_s", "Dark") }
                    editButton("Back to default", tonal = false) { backToDefault("scm_s") }
                }
            },
            code = """
                SetColorMode(
                    trigger = EventTriggers.onClick(),
                    colorMode = colorModeDark(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Dark")) })
                    }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Appearance in settings",
            scenario = "Three options, Light, Dark and Automatic. Each button sets the mode and the line says which one is active. Automatic hands control back to the system. The line starts on Light, so it is never blank.",
            code = """
                Button(text = "Light", events = {
                    SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeLight(), events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("appearance", inlineTileUpdateData("text" to "Appearance: Light")) })
                    })
                })
                Button(text = "Automatic", events = {
                    SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeSystemDefault(), events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("appearance", inlineTileUpdateData("text" to "Appearance: Automatic")) })
                    })
                })
            """.trimIndent(),
            demo = {
                SimpleText(id = "scm_u_result", text = "Appearance: Light", typography = typographyBodyMedium(), style = editFull)
                editButtons {
                    editButton("Light") {
                        SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeLight(), events = { setText(EventTriggers.onSuccess(), "scm_u_result", "Appearance: Light") })
                    }
                    editButton("Dark", tonal = false) {
                        SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeDark(), events = { setText(EventTriggers.onSuccess(), "scm_u_result", "Appearance: Dark") })
                    }
                    editButton("Automatic", tonal = false) {
                        SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeSystemDefault(), events = { setText(EventTriggers.onSuccess(), "scm_u_result", "Appearance: Automatic") })
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The mode is global and held in memory. It goes back to the mode the app starts with when the page or the app restarts: SystemDefault in the framework, Light in this showroom."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "The Home screen of this showroom has its own light and dark buttons, which fire this same event."),
    ),
    related = listOf(
        eventRelation("SetTheme", "Changes the colors of each mode"),
        eventRelation("ResetTheme", "Drops the colors, keeps the mode"),
    ),
)
