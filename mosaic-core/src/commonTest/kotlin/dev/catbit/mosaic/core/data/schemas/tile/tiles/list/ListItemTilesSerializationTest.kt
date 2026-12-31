package dev.catbit.mosaic.core.data.schemas.tile.tiles.list

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ListItemTilesSerializationTest {

    private val json = MosaicSerializer().json
    private val tileSerializer = PolymorphicSerializer(TileSchema::class)
    private val optionalKeys = listOf(
        "overline", "supporting", "leading", "trailing", "colors", "tonalElevation", "shadowElevation", "elevation",
        "enabled", "selected", "checked", "verticalAlignment", "contentPadding", "onLongClickLabel"
    )

    private fun slot(id: String) = HorizontalDividerTileSchema(
        id, null, StyleSchema.default(), null, TileSchema.Visibility.VISIBLE
    )

    private fun listItem(full: Boolean = false, colors: ListItemColorsSchema? = null, shapes: ListItemShapesSchema? = null, elevation: ListItemElevationSchema? = null) =
        ListItemTileSchema(
            id = "l", events = null, style = StyleSchema.default(), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
            headline = slot("headline"),
            overline = slot("overline").takeIf { full }, supporting = slot("supporting").takeIf { full },
            leading = slot("leading").takeIf { full }, trailing = slot("trailing").takeIf { full },
            colors = colors, tonalElevation = ElevationSchema.Dp(1).takeIf { full }, shadowElevation = ElevationSchema.Dp(2).takeIf { full },
            elevation = elevation, shapes = shapes,
            enabled = false.takeIf { full }, selected = true.takeIf { full }, checked = false.takeIf { full },
            verticalAlignment = AlignmentSchema.Vertical.Top.takeIf { full },
            contentPadding = PaddingSchema(1, 2, 3, 4).takeIf { full }, onLongClickLabel = "label".takeIf { full }
        )

    private fun segmented(full: Boolean = false, shapes: ListItemShapesSchema = ListItemShapesSchema()) = SegmentedListItemTileSchema(
        id = "s", events = null, style = StyleSchema.default(), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        headline = slot("headline"),
        overline = slot("overline").takeIf { full }, supporting = slot("supporting").takeIf { full },
        leading = slot("leading").takeIf { full }, trailing = slot("trailing").takeIf { full },
        shapes = shapes, colors = ListItemColorsSchema(containerColor = ColorSchema.Hex("#112233")).takeIf { full },
        elevation = ListItemElevationSchema(ElevationSchema.Dp(3)).takeIf { full },
        enabled = false.takeIf { full }, selected = true.takeIf { full }, checked = false.takeIf { full },
        verticalAlignment = AlignmentSchema.Vertical.Bottom.takeIf { full },
        contentPadding = PaddingSchema(1, 2, 3, 4).takeIf { full }, onLongClickLabel = "label".takeIf { full }
    )

    private fun roundTrip(tile: TileSchema) =
        json.decodeFromString(tileSerializer, json.encodeToString(tileSerializer, tile))

    @Test
    fun eachTileRoundTripsWithEveryField() = testCase {
        val colors = given {
            ListItemColorsSchema(
                containerColor = ColorSchema.Hex("#010203"), disabledSupportingContentColor = ColorSchema.Hex("#040506"),
                selectedLeadingContentColor = ColorSchema.Hex("#070809"), draggedOverlineContentColor = ColorSchema.Hex("#0A0B0C")
            )
        }

        val shapes = given { ListItemShapesSchema(shape = ShapeSchema.Circle, selectedShape = ShapeSchema.Rectangle, draggedShape = ShapeSchema.Circle) }

        val l = given {
            listItem(full = true, colors = colors, shapes = shapes, elevation = ListItemElevationSchema(ElevationSchema.Dp(1), ElevationSchema.Dp(9)))
        }

        val s = given { segmented(full = true, shapes = shapes) }

        val results = whenever { listOf(roundTrip(l), roundTrip(s)) }

        then { assertEquals(listOf(l, s), results) }
    }

    @Test
    fun anUntouchedListItemEncodesNoneOfTheOptionalFields() = testCase {
        forEachCase(listOf(listItem(), segmented())) { item ->
            val encoded = whenever { json.encodeToString(tileSerializer, item) }

            then {
                optionalKeys.forEach { key -> assertFalse(encoded.contains("\"$key\""), "$key in $encoded") }
                assertEquals(item, roundTrip(item), "$item")
            }
        }
    }

    @Test
    fun anEmptyColorsShapesOrElevationRoundTrips() = testCase {
        val l = given { listItem(colors = ListItemColorsSchema(), shapes = ListItemShapesSchema(), elevation = ListItemElevationSchema()) }

        val result = whenever { roundTrip(l) }

        then { assertEquals(l, result) }
    }

    @Test
    fun theSegmentedItemAlwaysEncodesItsShapes() = testCase {
        val result = whenever { json.encodeToString(tileSerializer, segmented()).contains("\"shapes\"") }

        then { assertTrue(result) }
    }

    @Test
    fun theTilesUseTheComposeNamesOnTheWire() = testCase {
        val results = whenever {
            listOf(
                json.encodeToString(tileSerializer, listItem()).contains("\"ListItem\""),
                json.encodeToString(tileSerializer, segmented()).contains("\"SegmentedListItem\"")
            )
        }

        then { assertEquals(listOf(true, true), results) }
    }
}
