package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabDividerSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabIndicatorSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class TabsTileSchemaSerializationTest {

    private val json = MosaicSerializer().json

    private val style = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)
    )

    private fun tabs(full: Boolean) = TabsTileSchema(
        id = "tabs", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, selectedTabId = "a", tabType = TabsTileSchema.Type.PRIMARY,
        scrollable = true,
        tabItems = persistentListOf(TabsTileSchema.TabItem("a", "A", null, null, enabled = false.takeIf { full })),
        containerColor = ColorSchema.Hex("#112233").takeIf { full },
        contentColor = ColorSchema.Hex("#445566").takeIf { full },
        selectedContentColor = ColorSchema.Hex("#778899").takeIf { full },
        unselectedContentColor = ColorSchema.Hex("#99AABB").takeIf { full },
        indicator = TabIndicatorSchema(ColorSchema.Hex("#FF0000"), 24, 4, ShapeSchema.Rectangle).takeIf { full },
        divider = TabDividerSchema(visible = false, color = ColorSchema.Hex("#00FF00"), thickness = 2).takeIf { full },
        iconPosition = TabsTileSchema.IconPosition.START.takeIf { full },
        edgePadding = 16.takeIf { full },
        minTabWidth = 80.takeIf { full }
    )

    private fun encode(t: TabsTileSchema) = json.encodeToString(TabsTileSchema.serializer(), t)

    @Test
    fun anUntouchedTileEncodesNoneOfTheNewKeys() = testCase {
        forEachCase(listOf("containerColor", "contentColor", "selectedContentColor", "unselectedContentColor", "indicator", "divider", "iconPosition", "edgePadding", "minTabWidth", "enabled")
            ) { key ->
            val result = whenever { encode(tabs(false)).contains("\"$key\"") }

            then { assertFalse(result, key) }
        }
    }

    @Test
    fun aTileWithEveryNewFieldRoundTrips() = testCase {
        val result = whenever { json.decodeFromString(TabsTileSchema.serializer(), encode(tabs(true))) }

        then { assertEquals(tabs(true), result) }
    }

    @Test
    fun everyIconPositionRoundTrips() = testCase {
        forEachCase(TabsTileSchema.IconPosition.entries) { position ->
            val t = given { tabs(false).copy(iconPosition = position) }

            val result = whenever { json.decodeFromString(TabsTileSchema.serializer(), encode(t)).iconPosition }

            then { assertEquals(position, result, "$position") }
        }
    }

    @Test
    fun theIndicatorAndDividerSchemasRoundTripOnTheirOwnAndEmpty() = testCase {
        val indicator = given { TabIndicatorSchema(height = 5) }
        val divider = given { TabDividerSchema(visible = false) }

        val results = whenever {
            listOf(
                json.decodeFromString(TabIndicatorSchema.serializer(), json.encodeToString(TabIndicatorSchema.serializer(), indicator)),
                json.decodeFromString(TabDividerSchema.serializer(), json.encodeToString(TabDividerSchema.serializer(), divider)),
                json.encodeToString(TabIndicatorSchema.serializer(), TabIndicatorSchema()),
                json.encodeToString(TabDividerSchema.serializer(), TabDividerSchema())
            )
        }

        then { assertEquals(listOf(indicator, divider, "{}", "{}"), results) }
    }

    @Test
    fun aTileWithoutTheOptionalFieldsDecodes() = testCase {
        val before = given {
            """{"id":"t","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","selectedTabId":"a","tabType":"PRIMARY","scrollable":false,"tabItems":[{"id":"a","label":"A"}]}"""
        }

        val t = whenever { json.decodeFromString(TabsTileSchema.serializer(), before) }

        then {
            val optional = listOf(
                t.containerColor, t.contentColor, t.selectedContentColor, t.unselectedContentColor, t.indicator, t.divider,
                t.iconPosition, t.edgePadding, t.minTabWidth, t.tabItems.single().enabled
            )
            assertEquals(List(10) { null }, optional)
        }
    }
}
