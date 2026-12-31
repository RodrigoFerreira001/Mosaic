package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.AspectRatioSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ClipSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TileModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class NestedNavigationGraphTileSchemaContractTest {

    @Test
    fun nestedNavigationGraphTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            NestedNavigationGraphTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
                style = StyleSchema(
                    size = SizeSchema(
                        width = SizeSchema.Behavior.Horizontal.Fill(
                            max = 8
                        ),
                        height = SizeSchema.Behavior.Vertical.Fill(
                            max = 9
                        )
                    ),
                    margin = MarginSchema(
                        top = 10,
                        end = 2,
                        bottom = 3,
                        start = 4
                    ),
                    padding = PaddingSchema(
                        top = 5,
                        end = 6,
                        bottom = 7,
                        start = 8
                    ),
                    background = BackgroundSchema.HorizontalGradient(
                        colorStops = persistentListOf(ColorStopSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            stop = 0.5f
                        )),
                        startX = 10,
                        endX = 2,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.875f
                    ),
                    border = BorderSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        thickness = 4,
                        radius = RadiusSchema(
                            topStart = 5,
                            topEnd = 6,
                            bottomStart = 7,
                            bottomEnd = 8
                        )
                    ),
                    clip = ClipSchema(
                        shape = ShapeSchema.Circle
                    ),
                    windowInsets = WindowInsetsSchema.CaptionBar,
                    align = AlignmentSchema.Horizontal.Center,
                    matchParentSize = true,
                    alpha = 0.75f,
                    rotate = 0.875f,
                    scale = ScaleSchema(
                        x = 0.125f,
                        y = 0.25f
                    ),
                    translate = TranslateSchema(
                        x = 4,
                        y = 5
                    ),
                    shadow = ShadowSchema(
                        elevation = ElevationSchema.Dp(
                            value = 6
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
                        ratio = 0.75f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.875f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.125f,
                                radius = 10
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                navigatorId = "navigatorId",
                entries = persistentListOf(NestedNavigationGraphTileSchema.Entry(
                    screenId = "screenId",
                    initialTiles = persistentListOf(Contract.tile),
                    initialEvents = persistentListOf(Contract.event),
                    failureTiles = persistentListOf(Contract.tile),
                    failureEvents = persistentListOf(Contract.event),
                    transition = ContentTransitionSchema(
                        enter = persistentListOf(EnterTransitionSchema.None),
                        exit = persistentListOf(ExitTransitionSchema.KeepUntilTransitionsFinished)
                    ),
                    popTransition = ContentTransitionSchema(
                        enter = persistentListOf(EnterTransitionSchema.None),
                        exit = persistentListOf(ExitTransitionSchema.KeepUntilTransitionsFinished)
                    ),
                    predictivePopTransition = ContentTransitionSchema(
                        enter = persistentListOf(EnterTransitionSchema.None),
                        exit = persistentListOf(ExitTransitionSchema.KeepUntilTransitionsFinished)
                    )
                )),
                startEntryId = "startEntryId",
                defaultTransition = ContentTransitionSchema(
                    enter = persistentListOf(EnterTransitionSchema.ExpandIn(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.375f,
                            stiffness = 0.5f
                        )
                    )),
                    exit = persistentListOf(ExitTransitionSchema.FadeOut(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.625f,
                            stiffness = 0.75f
                        ),
                        targetAlpha = 0.875f
                    ))
                ),
                defaultPopTransition = ContentTransitionSchema(
                    enter = persistentListOf(EnterTransitionSchema.ExpandIn(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.125f,
                            stiffness = 0.25f
                        )
                    )),
                    exit = persistentListOf(ExitTransitionSchema.FadeOut(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.375f,
                            stiffness = 0.5f
                        ),
                        targetAlpha = 0.625f
                    ))
                ),
                defaultPredictivePopTransition = ContentTransitionSchema(
                    enter = persistentListOf(EnterTransitionSchema.ExpandIn(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.75f,
                            stiffness = 0.875f
                        )
                    )),
                    exit = persistentListOf(ExitTransitionSchema.FadeOut(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.125f,
                            stiffness = 0.25f
                        ),
                        targetAlpha = 0.375f
                    ))
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "navigatorId", "entries", "startEntryId", "defaultTransition", "defaultPopTransition", "defaultPredictivePopTransition"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun nestedNavigationGraphTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"NestedNavigationGraph","id":"id","style":{"size":{"width":{"type":"fill","max":8},"height":{"type":"fill","max":9}},"margin":{"top":10,"end":2,"bottom":3,"start":4},"padding":{"top":5,"end":6,"bottom":7,"start":8},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.875}],"startX":10,"endX":2,"tileMode":"DECAL","alpha":0.375},"border":{"color":{"type":"hex","value":"value"},"thickness":4,"radius":{"topStart":5,"topEnd":6,"bottomStart":7,"bottomEnd":8}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.25,"rotate":0.375,"scale":{"x":0.5,"y":0.625},"translate":{"x":4,"y":5},"shadow":{"elevation":{"type":"dp","value":6},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.25,"matchHeightConstraintsFirst":true},"zIndex":0.375,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.5,"radius":10}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","navigatorId":"navigatorId","entries":[{"screenId":"screenId","initialTiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"initialEvents":[{"type":"TriggerEvent","id":"child-event","trigger":{"type":"OnClick"},"eventId":"target"}],"failureTiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"failureEvents":[{"type":"TriggerEvent","id":"child-event","trigger":{"type":"OnClick"},"eventId":"target"}],"transition":{"enter":[{"type":"noneEnter"}],"exit":[{"type":"keepUntilTransitionsFinished"}]},"popTransition":{"enter":[{"type":"noneEnter"}],"exit":[{"type":"keepUntilTransitionsFinished"}]},"predictivePopTransition":{"enter":[{"type":"noneEnter"}],"exit":[{"type":"keepUntilTransitionsFinished"}]}}],"startEntryId":"startEntryId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                NestedNavigationGraphTileSchema(
                    id = "id",
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 8
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 9
                            )
                        ),
                        margin = MarginSchema(
                            top = 10,
                            end = 2,
                            bottom = 3,
                            start = 4
                        ),
                        padding = PaddingSchema(
                            top = 5,
                            end = 6,
                            bottom = 7,
                            start = 8
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.875f
                            )),
                            startX = 10,
                            endX = 2,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.375f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 4,
                            radius = RadiusSchema(
                                topStart = 5,
                                topEnd = 6,
                                bottomStart = 7,
                                bottomEnd = 8
                            )
                        ),
                        clip = ClipSchema(
                            shape = ShapeSchema.Circle
                        ),
                        windowInsets = WindowInsetsSchema.CaptionBar,
                        align = AlignmentSchema.Horizontal.Center,
                        matchParentSize = true,
                        alpha = 0.25f,
                        rotate = 0.375f,
                        scale = ScaleSchema(
                            x = 0.5f,
                            y = 0.625f
                        ),
                        translate = TranslateSchema(
                            x = 4,
                            y = 5
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 6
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
                            ratio = 0.25f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.375f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.5f,
                                    radius = 10
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    navigatorId = "navigatorId",
                    entries = persistentListOf(NestedNavigationGraphTileSchema.Entry(
                        screenId = "screenId",
                        initialTiles = persistentListOf(Contract.tile),
                        initialEvents = persistentListOf(Contract.event),
                        failureTiles = persistentListOf(Contract.tile),
                        failureEvents = persistentListOf(Contract.event),
                        transition = ContentTransitionSchema(
                            enter = persistentListOf(EnterTransitionSchema.None),
                            exit = persistentListOf(ExitTransitionSchema.KeepUntilTransitionsFinished)
                        ),
                        popTransition = ContentTransitionSchema(
                            enter = persistentListOf(EnterTransitionSchema.None),
                            exit = persistentListOf(ExitTransitionSchema.KeepUntilTransitionsFinished)
                        ),
                        predictivePopTransition = ContentTransitionSchema(
                            enter = persistentListOf(EnterTransitionSchema.None),
                            exit = persistentListOf(ExitTransitionSchema.KeepUntilTransitionsFinished)
                        )
                    )),
                    startEntryId = "startEntryId",
                    defaultTransition = null,
                    defaultPopTransition = null,
                    defaultPredictivePopTransition = null
                ),
                decoded
            )
        }
    }

    @Test
    fun entryTravelsWithEveryField() = testCase {
        val schema = given {
            NestedNavigationGraphTileSchema.Entry(
                screenId = "screenId",
                initialTiles = persistentListOf(Contract.tile),
                initialEvents = persistentListOf(Contract.event),
                failureTiles = persistentListOf(Contract.tile),
                failureEvents = persistentListOf(Contract.event),
                transition = ContentTransitionSchema(
                    enter = persistentListOf(EnterTransitionSchema.ExpandIn(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.75f,
                            stiffness = 0.875f
                        )
                    )),
                    exit = persistentListOf(ExitTransitionSchema.FadeOut(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.125f,
                            stiffness = 0.25f
                        ),
                        targetAlpha = 0.375f
                    ))
                ),
                popTransition = ContentTransitionSchema(
                    enter = persistentListOf(EnterTransitionSchema.ExpandIn(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.5f,
                            stiffness = 0.625f
                        )
                    )),
                    exit = persistentListOf(ExitTransitionSchema.FadeOut(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.75f,
                            stiffness = 0.875f
                        ),
                        targetAlpha = 0.125f
                    ))
                ),
                predictivePopTransition = ContentTransitionSchema(
                    enter = persistentListOf(EnterTransitionSchema.ExpandIn(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.25f,
                            stiffness = 0.375f
                        )
                    )),
                    exit = persistentListOf(ExitTransitionSchema.FadeOut(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.5f,
                            stiffness = 0.625f
                        ),
                        targetAlpha = 0.75f
                    ))
                )
            )
        }

        val wire = whenever { Contract.roundTrip(NestedNavigationGraphTileSchema.Entry.serializer(), schema) }

        then {
            assertEquals(setOf("screenId", "initialTiles", "initialEvents", "failureTiles", "failureEvents", "transition", "popTransition", "predictivePopTransition"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun entryFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"screenId":"screenId","initialTiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"initialEvents":[{"type":"TriggerEvent","id":"child-event","trigger":{"type":"OnClick"},"eventId":"target"}],"failureTiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"failureEvents":[{"type":"TriggerEvent","id":"child-event","trigger":{"type":"OnClick"},"eventId":"target"}]}""" }

        val decoded = whenever { Contract.decode(NestedNavigationGraphTileSchema.Entry.serializer(), payload) }

        then {
            assertEquals(
                NestedNavigationGraphTileSchema.Entry(
                    screenId = "screenId",
                    initialTiles = persistentListOf(Contract.tile),
                    initialEvents = persistentListOf(Contract.event),
                    failureTiles = persistentListOf(Contract.tile),
                    failureEvents = persistentListOf(Contract.event),
                    transition = null,
                    popTransition = null,
                    predictivePopTransition = null
                ),
                decoded
            )
        }
    }
}
