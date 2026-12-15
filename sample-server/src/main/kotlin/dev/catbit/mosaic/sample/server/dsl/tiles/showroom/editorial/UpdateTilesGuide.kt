package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.inlineData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.incomingTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

private val widthFull: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit = {
    size(width = fillHorizontally(), height = wrapVertically())
}

private fun TileSchemaBuilderScope.buttonRow(content: TileSchemaBuilderScope.() -> Unit) {
    FlowRow(
        style = widthFull,
        horizontalArrangement = arrangeHorizontallySpacedBy(8),
        verticalArrangement = arrangeVerticallySpacedBy(8),
        tiles = content
    )
}

private fun TileSchemaBuilderScope.actionButton(
    text: String,
    tonal: Boolean = true,
    events: EventSchemaBuilderScope.() -> Unit,
) {
    Button(
        text = text,
        buttonType = if (tonal) filledTonalButton() else textButton(),
        events = events
    )
}

private fun ref(name: String, kind: String, description: String) =
    ShowroomProperty(name = name, type = kind, default = "", description = description)

internal fun updateTilesGuide() = listOf(
    updatesGuide(),
    tileIdGuide(),
    inlineGuide(),
    styleGuide(),
    incomingGuide(),
    mappedGuide(),
    branchesTilesGuide(),
)

private fun updatesGuide() = ShowroomPropertyGuide(
    name = "updates",
    signature = "update(tileId, updateData) entries · required",
    description = "The list of patches, declared one update(...) call each. Every entry is attempted, in the order written, and a failing entry does not stop the next ones. " +
        "When two entries target the same tile and set the same field, the later one is applied last and is the one you see.",
    points = listOf(
        "One event can patch many tiles and many fields: that is the way to change several things from one click.",
        "onSuccess fires only when every entry was applied. onFailure fires once at the end when at least one entry failed, and it carries no data, so the chain cannot tell which one.",
    ),
    demo = {
        SimpleText(id = "ugu_a", text = "Panel A: idle", typography = typographyBodyMedium(), style = widthFull)
        SimpleText(id = "ugu_b", text = "Panel B: idle", typography = typographyBodyMedium(), style = widthFull)
        SimpleText(id = "ugu_result", text = "Nothing sent yet", typography = typographyTitleMedium(), style = widthFull)
        buttonRow {
            actionButton("Update A and B") {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("ugu_a", inlineTileUpdateData("text" to "Panel A: updated"))
                        update("ugu_b", inlineTileUpdateData("text" to "Panel B: updated"))
                    },
                    events = {
                        setText(EventTriggers.onSuccess(), "ugu_result", "onSuccess: every entry applied")
                        setText(EventTriggers.onFailure(), "ugu_result", "onFailure: at least one entry failed")
                    }
                )
            }
            actionButton("Update A, B and a tile that does not exist") {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("ugu_a", inlineTileUpdateData("text" to "Panel A: updated again"))
                        update("ugu_missing", inlineTileUpdateData("text" to "never shown"))
                        update("ugu_b", inlineTileUpdateData("text" to "Panel B: updated again"))
                    },
                    events = {
                        setText(EventTriggers.onSuccess(), "ugu_result", "onSuccess: every entry applied")
                        setText(EventTriggers.onFailure(), "ugu_result", "onFailure: A and B were still updated")
                    }
                )
            }
            actionButton("Reset", tonal = false) {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("ugu_a", inlineTileUpdateData("text" to "Panel A: idle"))
                        update("ugu_b", inlineTileUpdateData("text" to "Panel B: idle"))
                        update("ugu_result", inlineTileUpdateData("text" to "Nothing sent yet"))
                    }
                )
            }
        }
    },
    code = """
        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = {
                update("a", inlineTileUpdateData("text" to "Panel A: updated again"))
                update("missing", inlineTileUpdateData("text" to "never shown"))
                update("b", inlineTileUpdateData("text" to "Panel B: updated again"))
            },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onFailure(),
                    updates = { update("result", inlineTileUpdateData("text" to "A and B were still updated")) }
                )
            }
        )
    """.trimIndent()
)

private fun tileIdGuide() = ShowroomPropertyGuide(
    name = "tileId",
    signature = "String · required · the id of a tile on screen",
    description = "Which tile to patch. The id is the one you gave the tile in the DSL (id = \"...\"), and the tile can be anywhere on the screen, at any depth, including inside containers, lists and the tiles an event owns. " +
        "You can patch a tile that is not visible, and a tile that has not been given an id has a random one nobody can target, so give an id to every tile an event will change.",
    points = listOf(
        "Keep ids unique on a screen, so each update means one tile.",
        "An id nobody carries is a failure: onFailure fires, the error is logged, and the other entries still run.",
    ),
    demo = {
        Column(style = widthFull, arrangement = arrangeVerticallySpacedBy(4)) {
            Column(style = widthFull, arrangement = arrangeVerticallySpacedBy(4)) {
                Column(style = widthFull, arrangement = arrangeVerticallySpacedBy(4)) {
                    SimpleText(id = "ugt_deep", text = "A tile three containers deep", typography = typographyBodyMedium(), style = widthFull)
                }
            }
        }
        buttonRow {
            actionButton("Patch the deep tile") { setText(EventTriggers.onClick(), "ugt_deep", "Patched by id, from anywhere") }
            actionButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "ugt_deep", "A tile three containers deep") }
        }
    },
    code = """
        Column {
            Column {
                Column {
                    SimpleText(id = "deep", text = "A tile three containers deep")
                }
            }
        }
        Button(
            text = "Patch the deep tile",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("deep", inlineTileUpdateData("text" to "Patched by id, from anywhere")) }
                )
            }
        )
    """.trimIndent()
)

private val inlineReference = listOf(
    ref("\"text\" to \"...\"", "String", "Text-like fields take a String: text, label, supportingText, and so on."),
    ref("\"enabled\" to false", "Boolean", "Flags take true or false: enabled, checked, selected, loading, expanded."),
    ref("\"fontSize\" to 28f", "Number", "Numbers go in as numbers. A whole number is accepted where a decimal is expected."),
    ref("\"progress\" to 0.5f", "Number", "Progress and slider values are decimals between their range limits."),
    ref("\"visibility\" to \"GONE\"", "Enum name", "Enums go in as the constant name in capitals: VISIBLE, INVISIBLE or GONE for visibility."),
    ref("\"fontSize\" to null", "null", "null sets an optional field back to unset, so the tile falls back to its default."),
    ref("\"style\" to mapOf(...)", "Map", "Merged into the current style, not replaced. See the style card."),
)

private fun inlineGuide() = ShowroomPropertyGuide(
    name = "inlineTileUpdateData(vararg \"field\" to value)",
    signature = "Map of field name to value · fixed on the server",
    description = "A literal patch. The keys are the serial names of the tile's own fields, the same names the schema uses in JSON, and the values are plain data. " +
        "The patch is merged into the tile's current JSON and the result is decoded again, which is why any field of the tile can be changed, not only the visible ones. A value the tile cannot decode, such as text for a number, is not applied and counts as a failure, and a field the tile does not have is ignored.",
    points = listOf(
        "Only the fields you list change. Everything else on the tile, including its events and the state it keeps, stays.",
        "Which fields exist depends on the tile. Each tile's page lists them.",
        "A patch the tile cannot decode leaves the tile unchanged and fires onFailure, like a tile id that does not exist, a non-map incomingData or a template that throws. A field name the tile does not have is not an error: it is ignored and onSuccess fires.",
    ),
    reference = inlineReference,
    referenceHeaders = Triple("Entry", "Value type", "Effect"),
    demo = {
        Box(style = { size(width = fillHorizontally(), height = fixedVertically(48)) }) {
            Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(12)) {
                SimpleText(id = "ugi_target", text = "Target tile", typography = typographyBodyMedium())
                SimpleText(text = "| the next tile", typography = typographyBodyMedium())
            }
        }
        SimpleText(id = "ugi_result", text = "No update sent yet", typography = typographyTitleMedium(), style = widthFull)
        buttonRow {
            actionButton("Change text") { setText(EventTriggers.onClick(), "ugi_target", "The text changed") }
            actionButton("Bigger font") { setTileField(EventTriggers.onClick(), "ugi_target", "fontSize", 30f) }
            actionButton("Font back to default") {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ugi_target", inlineTileUpdateData("fontSize" to null)) }
                )
            }
            actionButton("INVISIBLE") { setTileField(EventTriggers.onClick(), "ugi_target", "visibility", "INVISIBLE") }
            actionButton("GONE") { setTileField(EventTriggers.onClick(), "ugi_target", "visibility", "GONE") }
            actionButton("VISIBLE") { setTileField(EventTriggers.onClick(), "ugi_target", "visibility", "VISIBLE") }
        }
        buttonRow {
            actionButton("Wrong type: fontSize = \"huge\"") {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ugi_target", inlineTileUpdateData("fontSize" to "huge")) },
                    events = {
                        setText(EventTriggers.onSuccess(), "ugi_result", "onSuccess")
                        setText(EventTriggers.onFailure(), "ugi_result", "onFailure: the value could not be applied and the tile did not change")
                    }
                )
            }
            actionButton("Unknown field: nonsense = 1") {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ugi_target", inlineTileUpdateData("nonsense" to 1)) },
                    events = {
                        setText(EventTriggers.onSuccess(), "ugi_result", "onSuccess, yet nothing changed: the unknown field was ignored")
                        setText(EventTriggers.onFailure(), "ugi_result", "onFailure")
                    }
                )
            }
            actionButton("Reset", tonal = false) {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("ugi_target", inlineTileUpdateData("text" to "Target tile", "fontSize" to null, "visibility" to "VISIBLE"))
                        update("ugi_result", inlineTileUpdateData("text" to "No update sent yet"))
                    }
                )
            }
        }
    },
    code = """
        Row {
            SimpleText(id = "target", text = "Target tile")
            SimpleText(text = "| the next tile")
        }

        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = { update("target", inlineTileUpdateData("text" to "The text changed")) }
        )
        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = { update("target", inlineTileUpdateData("fontSize" to 30f)) }
        )
        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = { update("target", inlineTileUpdateData("fontSize" to null)) }
        )
        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = { update("target", inlineTileUpdateData("visibility" to "GONE")) }
        )
        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = { update("target", inlineTileUpdateData("text" to "Target tile", "fontSize" to null, "visibility" to "VISIBLE")) }
        )
    """.trimIndent()
)

private fun styleGuide() = ShowroomPropertyGuide(
    name = "\"style\" inside a patch",
    signature = "Map · merged key by key, not replaced",
    description = "Every tile has a style, and a patch under the style key is merged into the current style instead of replacing it. " +
        "Changing the alpha leaves the size, padding and background as they were, and a second patch that sets the rotation keeps the alpha you set before. " +
        "To undo a style change, write the value that restores it, because a key you leave out is simply not touched.",
    points = listOf(
        "Style keys are the ones of the StyleSchema: size, margin, padding, background, border, clip, alpha, rotate, scale, translate, shadow, zIndex, blur and so on.",
        "Only the keys you list change. The rest of the style, and every other field of the tile, is untouched.",
    ),
    demo = {
        SimpleText(
            id = "ugs_target",
            text = "A styled tile",
            typography = typographyBodyMedium(),
            style = {
                size(width = wrapHorizontally(), height = wrapVertically())
                background(color(themeColorPrimaryContainer()))
                padding(horizontal = 24, vertical = 16)
                margin(vertical = 16)
            }
        )
        buttonRow {
            actionButton("Fade") {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ugs_target", inlineTileUpdateData("style" to mapOf("alpha" to 0.3f))) }
                )
            }
            actionButton("Rotate") {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ugs_target", inlineTileUpdateData("style" to mapOf("rotate" to 6f))) }
                )
            }
            actionButton("Fade and rotate together") {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ugs_target", inlineTileUpdateData("style" to mapOf("alpha" to 0.6f, "rotate" to -4f))) }
                )
            }
            actionButton("Reset", tonal = false) {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ugs_target", inlineTileUpdateData("style" to mapOf("alpha" to 1f, "rotate" to 0f))) }
                )
            }
        }
    },
    code = """
        SimpleText(
            id = "target",
            text = "A styled tile",
            style = {
                size(width = wrapHorizontally(), height = wrapVertically())
                background(color(themeColorPrimaryContainer()))
                padding(horizontal = 24, vertical = 16)
            }
        )

        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = { update("target", inlineTileUpdateData("style" to mapOf("alpha" to 0.3f))) }
        )
        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = { update("target", inlineTileUpdateData("style" to mapOf("alpha" to 1f, "rotate" to 0f))) }
        )
    """.trimIndent()
)

private val loadedProfile = inlineData("text" to "Loaded from a data source", "fontSize" to 22.0)

private fun incomingGuide() = ShowroomPropertyGuide(
    name = "incomingTileUpdateData()",
    signature = "No arguments · the incomingData is the patch",
    description = "Uses the data that reached the event as the patch itself. The incomingData has to be a map whose keys are field names: that is what a GetData reading in full gives, or a map that came from a request. " +
        "It is the shortest way to apply a payload to a tile when the keys already match the field names.",
    points = listOf(
        "If the incomingData is not a map, for example a String, that entry is skipped, the error is logged and onFailure fires.",
        "Mind what the map holds. Keys that are not fields of the tile are ignored, and values of the wrong type are not applied and fire onFailure, exactly as in an inline patch.",
    ),
    demo = {
        SimpleText(id = "ugc_target", text = "Waiting for data", typography = typographyBodyMedium(), style = widthFull)
        SimpleText(id = "ugc_result", text = "Nothing loaded yet", typography = typographyTitleMedium(), style = widthFull)
        buttonRow {
            actionButton("Load a map") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(dataSource = loadedProfile, accessMode = fullAccessMode()) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update("ugc_target", incomingTileUpdateData()) },
                            events = {
                                setText(EventTriggers.onSuccess(), "ugc_result", "onSuccess: the map was applied")
                                setText(EventTriggers.onFailure(), "ugc_result", "onFailure")
                            }
                        )
                    }
                )
            }
            actionButton("Load a single value, not a map") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(dataSource = loadedProfile, accessMode = singleAccessMode("text")) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update("ugc_target", incomingTileUpdateData()) },
                            events = {
                                setText(EventTriggers.onSuccess(), "ugc_result", "onSuccess")
                                setText(EventTriggers.onFailure(), "ugc_result", "onFailure: a String is not a map, nothing was applied")
                            }
                        )
                    }
                )
            }
            actionButton("Reset", tonal = false) {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("ugc_target", inlineTileUpdateData("text" to "Waiting for data", "fontSize" to null))
                        update("ugc_result", inlineTileUpdateData("text" to "Nothing loaded yet"))
                    }
                )
            }
        }
    },
    code = """
        val profile = inlineData("text" to "Loaded from a data source", "fontSize" to 22.0)

        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(dataSource = profile, accessMode = fullAccessMode()) },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update("target", incomingTileUpdateData()) }
                )
            }
        )
        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(dataSource = profile, accessMode = singleAccessMode("text")) },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update("target", incomingTileUpdateData()) },
                    events = { /* onFailure: a String is not a map */ }
                )
            }
        )
    """.trimIndent()
)

private val templateReference = listOf(
    ref("<|user.name|>", "Raw placeholder", "A dot path into the incomingData. When it is the whole template, the value keeps its own type: a number stays a number, a map stays a map."),
    ref("</user.name/>", "String placeholder", "The same path, but the value is always converted to text, even when it is the whole template."),
    ref("<|scores[1]|>", "Index", "Square brackets pick an element of a list, counting from zero."),
    ref("<||> and <//>", "Whole value", "An empty path is the incomingData itself, raw or as text."),
    ref("\"Hi <|user.name|>!\"", "Mixed text", "A placeholder inside text is replaced by its text form. A path that resolves to null inside text fails."),
)

private val mappedProfile = inlineData("user" to mapOf("name" to "Ana", "scores" to listOf(7, 9)), "size" to 24.0)

private fun mappedGuide() = ShowroomPropertyGuide(
    name = "mappedIncomingTileUpdateData(vararg \"field\" to \"template\")",
    signature = "Map of field name to template · resolved against incomingData",
    description = "A patch whose values are templates. Each one is resolved against the incomingData when the event runs, so you reshape a payload field by field on the way in, without a separate event to transform it. " +
        "It is the tool for turning a nested response into the flat fields a tile expects.",
    points = listOf(
        "A path that does not exist in the data, or a list index out of range, throws: the entry fails, onFailure fires and the tile is left as it was.",
        "Use the raw placeholder when the field needs a typed value (a font size), and the string placeholder or mixed text for text fields.",
    ),
    reference = templateReference,
    referenceHeaders = Triple("Template", "Kind", "Result"),
    demo = {
        SimpleText(id = "ugm_target", text = "Waiting for data", typography = typographyBodyMedium(), style = widthFull)
        SimpleText(id = "ugm_result", text = "Nothing applied yet", typography = typographyTitleMedium(), style = widthFull)
        buttonRow {
            actionButton("Apply the template") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(dataSource = mappedProfile, accessMode = fullAccessMode()) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = {
                                update(
                                    "ugm_target",
                                    mappedIncomingTileUpdateData("text" to "<|user.name|> scored <|user.scores[1]|>", "fontSize" to "<|size|>")
                                )
                            },
                            events = {
                                setText(EventTriggers.onSuccess(), "ugm_result", "onSuccess: text and a typed font size")
                                setText(EventTriggers.onFailure(), "ugm_result", "onFailure")
                            }
                        )
                    }
                )
            }
            actionButton("Whole value as text") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(dataSource = mappedProfile, accessMode = singleAccessMode("size")) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update("ugm_target", mappedIncomingTileUpdateData("text" to "<//>")) },
                            events = {
                                setText(EventTriggers.onSuccess(), "ugm_result", "onSuccess: the number became text")
                                setText(EventTriggers.onFailure(), "ugm_result", "onFailure")
                            }
                        )
                    }
                )
            }
            actionButton("A path that does not exist") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(dataSource = mappedProfile, accessMode = fullAccessMode()) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update("ugm_target", mappedIncomingTileUpdateData("text" to "<|user.age|>")) },
                            events = {
                                setText(EventTriggers.onSuccess(), "ugm_result", "onSuccess")
                                setText(EventTriggers.onFailure(), "ugm_result", "onFailure: user.age does not exist, the tile did not change")
                            }
                        )
                    }
                )
            }
            actionButton("Reset", tonal = false) {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("ugm_target", inlineTileUpdateData("text" to "Waiting for data", "fontSize" to null))
                        update("ugm_result", inlineTileUpdateData("text" to "Nothing applied yet"))
                    }
                )
            }
        }
    },
    code = """
        val profile = inlineData("user" to mapOf("name" to "Ana", "scores" to listOf(7, 9)), "size" to 24.0)

        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(dataSource = profile, accessMode = fullAccessMode()) },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onSuccess(),
                    updates = {
                        update(
                            "target",
                            mappedIncomingTileUpdateData(
                                "text" to "<|user.name|> scored <|user.scores[1]|>",
                                "fontSize" to "<|size|>"
                            )
                        )
                    }
                )
            }
        )
        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(dataSource = profile, accessMode = singleAccessMode("size")) },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update("target", mappedIncomingTileUpdateData("text" to "<//>")) }
                )
            }
        )
        UpdateTiles(
            trigger = EventTriggers.onSuccess(),
            updates = { update("target", mappedIncomingTileUpdateData("text" to "<|user.age|>")) },
            events = { /* onFailure: the path does not exist */ }
        )
    """.trimIndent()
)

private fun branchesTilesGuide() = ShowroomPropertyGuide(
    name = "trigger, events, id",
    signature = "EventTrigger · required · events and id optional",
    description = "trigger decides when the patch is sent, and any trigger works. events are the children, wired to onSuccess and onFailure, and neither passes data on, so a child that needs the incomingData cannot read it after an UpdateTiles. " +
        "That makes onSuccess a reliable way to sequence steps: the next step runs only when every patch was applied.",
    points = listOf(
        "Put a follow-up inside onSuccess to run it only after the screen changed, and a recovery step inside onFailure.",
        "The id is only needed to cancel the event or reference it, and defaults to a random one.",
    ),
    demo = {
        SimpleText(id = "ugb_first", text = "Step 1: waiting", typography = typographyBodyMedium(), style = widthFull)
        SimpleText(id = "ugb_second", text = "Step 2: waiting", typography = typographyBodyMedium(), style = widthFull)
        buttonRow {
            actionButton("Run both steps") {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ugb_first", inlineTileUpdateData("text" to "Step 1: done")) },
                    events = { setText(EventTriggers.onSuccess(), "ugb_second", "Step 2: ran after step 1 succeeded") }
                )
            }
            actionButton("Step 1 fails") {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ugb_nowhere", inlineTileUpdateData("text" to "x")) },
                    events = {
                        setText(EventTriggers.onSuccess(), "ugb_second", "Step 2: ran after step 1 succeeded")
                        setText(EventTriggers.onFailure(), "ugb_second", "Step 2: recovery ran because step 1 failed")
                    }
                )
            }
            actionButton("Reset", tonal = false) {
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = {
                        update("ugb_first", inlineTileUpdateData("text" to "Step 1: waiting"))
                        update("ugb_second", inlineTileUpdateData("text" to "Step 2: waiting"))
                    }
                )
            }
        }
    },
    code = """
        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = { update("first", inlineTileUpdateData("text" to "Step 1: done")) },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update("second", inlineTileUpdateData("text" to "Step 2: ran after step 1 succeeded")) }
                )
            }
        )
        UpdateTiles(
            trigger = EventTriggers.onClick(),
            updates = { update("nowhere", inlineTileUpdateData("text" to "x")) },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onFailure(),
                    updates = { update("second", inlineTileUpdateData("text" to "Step 2: recovery ran")) }
                )
            }
        )
    """.trimIndent()
)
