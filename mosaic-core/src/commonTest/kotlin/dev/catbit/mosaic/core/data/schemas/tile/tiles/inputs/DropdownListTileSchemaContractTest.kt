package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.AspectRatioSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ClipSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextSelectionColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TileModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DropdownListTileSchemaContractTest {

    @Test
    fun dropdownListTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DropdownListTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
                style = StyleSchema(
                    size = SizeSchema(
                        width = SizeSchema.Behavior.Horizontal.Fill(
                            max = 4
                        ),
                        height = SizeSchema.Behavior.Vertical.Fill(
                            max = 5
                        )
                    ),
                    margin = MarginSchema(
                        top = 6,
                        end = 7,
                        bottom = 8,
                        start = 9
                    ),
                    padding = PaddingSchema(
                        top = 10,
                        end = 2,
                        bottom = 3,
                        start = 4
                    ),
                    background = BackgroundSchema.HorizontalGradient(
                        colorStops = persistentListOf(ColorStopSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            stop = 0.125f
                        )),
                        startX = 6,
                        endX = 7,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.5f
                    ),
                    border = BorderSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        thickness = 9,
                        radius = RadiusSchema(
                            topStart = 10,
                            topEnd = 2,
                            bottomStart = 3,
                            bottomEnd = 4
                        )
                    ),
                    clip = ClipSchema(
                        shape = ShapeSchema.Circle
                    ),
                    windowInsets = WindowInsetsSchema.CaptionBar,
                    align = AlignmentSchema.Horizontal.Center,
                    matchParentSize = true,
                    alpha = 0.375f,
                    rotate = 0.5f,
                    scale = ScaleSchema(
                        x = 0.625f,
                        y = 0.75f
                    ),
                    translate = TranslateSchema(
                        x = 9,
                        y = 10
                    ),
                    shadow = ShadowSchema(
                        elevation = ElevationSchema.Dp(
                            value = 2
                        ),
                        shape = ShapeSchema.Circle,
                        clip = true,
                        ambientColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        spotColor = ColorSchema.Hex(
                            value = "value"
                        )
                    ),
                    aspectRatio = AspectRatioSchema(
                        ratio = 0.375f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.5f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.625f,
                                radius = 6
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                expanded = true,
                options = persistentListOf(DropdownListTileSchema.SelectOption(
                    id = "id",
                    label = "label",
                    leadingIcon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 7,
                        style = IconSchema.Style.SHARP
                    ),
                    trailingIcon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 8,
                        style = IconSchema.Style.SHARP
                    )
                )),
                selectedOptionId = "selectedOptionId",
                enabled = true,
                kind = DropdownListTileSchema.Kind.OUTLINED,
                supportingText = "supportingText",
                state = DropdownListTileSchema.State.ERROR,
                label = "label",
                placeholder = "placeholder",
                shape = ShapeSchema.Circle,
                colors = TextFieldColorsSchema(
                    focusedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    cursorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorCursorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectionColors = TextSelectionColorsSchema(
                        handleColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        backgroundColor = ColorSchema.Hex(
                            value = "value"
                        )
                    ),
                    focusedIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedSuffixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedSuffixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSuffixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorSuffixColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                menuShape = ShapeSchema.Circle,
                menuContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                menuTonalElevation = ElevationSchema.Dp(
                    value = 9
                ),
                menuShadowElevation = ElevationSchema.Dp(
                    value = 10
                ),
                menuBorder = BorderStrokeSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    thickness = 2
                ),
                menuMatchAnchorWidth = true,
                itemColors = MenuItemColorsSchema(
                    textColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    leadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    trailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                itemContentPadding = PaddingSchema(
                    top = 3,
                    end = 4,
                    bottom = 5,
                    start = 6
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "expanded", "options", "selectedOptionId", "enabled", "kind", "supportingText", "state", "label", "placeholder", "shape", "colors", "menuShape", "menuContainerColor", "menuTonalElevation", "menuShadowElevation", "menuBorder", "menuMatchAnchorWidth", "itemColors", "itemContentPadding"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun dropdownListTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DropdownList","id":"id","style":{"size":{"width":{"type":"fill","max":7},"height":{"type":"fill","max":8}},"margin":{"top":9,"end":10,"bottom":2,"start":3},"padding":{"top":4,"end":5,"bottom":6,"start":7},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.625}],"startX":9,"endX":10,"tileMode":"DECAL","alpha":0.125},"border":{"color":{"type":"hex","value":"value"},"thickness":3,"radius":{"topStart":4,"topEnd":5,"bottomStart":6,"bottomEnd":7}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.875,"rotate":0.125,"scale":{"x":0.25,"y":0.375},"translate":{"x":3,"y":4},"shadow":{"elevation":{"type":"dp","value":5},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.875,"matchHeightConstraintsFirst":true},"zIndex":0.125,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.25,"radius":9}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","expanded":true,"options":[{"id":"id","label":"label","leadingIcon":{"name":"name","color":{"type":"hex","value":"value"},"size":10,"style":"SHARP"},"trailingIcon":{"name":"name","color":{"type":"hex","value":"value"},"size":2,"style":"SHARP"}}],"selectedOptionId":"selectedOptionId","enabled":true,"kind":"OUTLINED","state":"ERROR"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                DropdownListTileSchema(
                    id = "id",
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 7
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 8
                            )
                        ),
                        margin = MarginSchema(
                            top = 9,
                            end = 10,
                            bottom = 2,
                            start = 3
                        ),
                        padding = PaddingSchema(
                            top = 4,
                            end = 5,
                            bottom = 6,
                            start = 7
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.625f
                            )),
                            startX = 9,
                            endX = 10,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.125f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 3,
                            radius = RadiusSchema(
                                topStart = 4,
                                topEnd = 5,
                                bottomStart = 6,
                                bottomEnd = 7
                            )
                        ),
                        clip = ClipSchema(
                            shape = ShapeSchema.Circle
                        ),
                        windowInsets = WindowInsetsSchema.CaptionBar,
                        align = AlignmentSchema.Horizontal.Center,
                        matchParentSize = true,
                        alpha = 0.875f,
                        rotate = 0.125f,
                        scale = ScaleSchema(
                            x = 0.25f,
                            y = 0.375f
                        ),
                        translate = TranslateSchema(
                            x = 3,
                            y = 4
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 5
                            ),
                            shape = ShapeSchema.Circle,
                            clip = true,
                            ambientColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            spotColor = ColorSchema.Hex(
                                value = "value"
                            )
                        ),
                        aspectRatio = AspectRatioSchema(
                            ratio = 0.875f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.125f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.25f,
                                    radius = 9
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    expanded = true,
                    options = persistentListOf(DropdownListTileSchema.SelectOption(
                        id = "id",
                        label = "label",
                        leadingIcon = IconSchema(
                            name = "name",
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            size = 10,
                            style = IconSchema.Style.SHARP
                        ),
                        trailingIcon = IconSchema(
                            name = "name",
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            size = 2,
                            style = IconSchema.Style.SHARP
                        )
                    )),
                    selectedOptionId = "selectedOptionId",
                    enabled = true,
                    kind = DropdownListTileSchema.Kind.OUTLINED,
                    supportingText = null,
                    state = DropdownListTileSchema.State.ERROR,
                    label = null,
                    placeholder = null,
                    shape = null,
                    colors = null,
                    menuShape = null,
                    menuContainerColor = null,
                    menuTonalElevation = null,
                    menuShadowElevation = null,
                    menuBorder = null,
                    menuMatchAnchorWidth = null,
                    itemColors = null,
                    itemContentPadding = null
                ),
                decoded
            )
        }
    }

    @Test
    fun selectOptionTravelsWithEveryField() = testCase {
        val schema = given {
            DropdownListTileSchema.SelectOption(
                id = "id",
                label = "label",
                leadingIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 3,
                    style = IconSchema.Style.SHARP
                ),
                trailingIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 4,
                    style = IconSchema.Style.SHARP
                )
            )
        }

        val wire = whenever { Contract.roundTrip(DropdownListTileSchema.SelectOption.serializer(), schema) }

        then {
            assertEquals(setOf("id", "label", "leadingIcon", "trailingIcon"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun selectOptionFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"id":"id","label":"label"}""" }

        val decoded = whenever { Contract.decode(DropdownListTileSchema.SelectOption.serializer(), payload) }

        then {
            assertEquals(
                DropdownListTileSchema.SelectOption(
                    id = "id",
                    label = "label",
                    leadingIcon = null,
                    trailingIcon = null
                ),
                decoded
            )
        }
    }

    @Test
    fun kindTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(KindWire.serializer(), ::KindWire, KindWire::value, DropdownListTileSchema.Kind.entries) }

        then {
            assertEquals(
                mapOf(
                    DropdownListTileSchema.Kind.FILLED to "FILLED",
                    DropdownListTileSchema.Kind.OUTLINED to "OUTLINED"
                ),
                wire.names
            )
            assertEquals(DropdownListTileSchema.Kind.entries, wire.decoded)
        }
    }

    @Test
    fun stateTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(StateWire.serializer(), ::StateWire, StateWire::value, DropdownListTileSchema.State.entries) }

        then {
            assertEquals(
                mapOf(
                    DropdownListTileSchema.State.NORMAL to "NORMAL",
                    DropdownListTileSchema.State.ERROR to "ERROR"
                ),
                wire.names
            )
            assertEquals(DropdownListTileSchema.State.entries, wire.decoded)
        }
    }

    @Serializable
    private class KindWire(val value: DropdownListTileSchema.Kind)

    @Serializable
    private class StateWire(val value: DropdownListTileSchema.State)
}
