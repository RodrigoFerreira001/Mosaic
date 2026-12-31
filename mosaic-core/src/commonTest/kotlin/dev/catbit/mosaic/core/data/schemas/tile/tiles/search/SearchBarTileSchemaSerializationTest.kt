package dev.catbit.mosaic.core.data.schemas.tile.tiles.search

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchBarTileSchemaSerializationTest {

    private val json = MosaicSerializer().json

    private val style = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)
    )

    private fun suggestion(id: String) = IconTileSchema(
        id = id, events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = "history")
    )

    private fun bar(full: Boolean) = SearchBarTileSchema(
        id = "bar", events = null, style = style, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        shape = ShapeSchema.Rectangle.takeIf { full },
        containerColor = ColorSchema.Hex("#112233").takeIf { full },
        contentColor = ColorSchema.Hex("#445566").takeIf { full },
        tonalElevation = ElevationSchema.Dp(2).takeIf { full },
        shadowElevation = ElevationSchema.Dp(4).takeIf { full },
        border = BorderStrokeSchema(ColorSchema.Hex("#778899"), 1).takeIf { full },
        suggestions = persistentListOf(suggestion("s1"), suggestion("s2")).takeIf { full },
        expanded = true.takeIf { full }
    )

    private fun enc(t: SearchBarTileSchema) = json.encodeToString(SearchBarTileSchema.serializer(), t)

    @Test
    fun anUntouchedSearchBarEncodesNoneOfTheNewKeys() = testCase {
        forEachCase(listOf("shape", "containerColor", "contentColor", "tonalElevation", "shadowElevation", "border", "suggestions", "expanded")
            ) { case ->
            val result = whenever { enc(bar(false)).contains("\"$case\"") }

            then { assertFalse(result, case) }
        }
    }

    @Test
    fun aSearchBarWithEveryNewFieldRoundTrips() = testCase {
        val decoded = whenever { json.decodeFromString(SearchBarTileSchema.serializer(), enc(bar(true))) }

        then {
            assertEquals(bar(true), decoded)
            assertEquals(listOf("s1", "s2"), decoded.suggestions?.map { it.id })
        }
    }

    @Test
    fun aSearchBarWithoutTheOptionalFieldsDecodes() = testCase {
        val before = given { """{"id":"b","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","query":"abc"}""" }

        val b = whenever { json.decodeFromString(SearchBarTileSchema.serializer(), before) }

        then {
            listOf(b.shape, b.containerColor, b.contentColor, b.tonalElevation, b.shadowElevation, b.border, b.suggestions, b.expanded).forEach { assertNull(it) }
            assertEquals("abc", b.query)
        }
    }

    @Test
    fun theExpandAndCollapseTriggersAreRegisteredAndListedForTheSearchBar() = testCase {
        val fired = whenever { assertNotNull(BuiltInTriggerRegistry["SearchBar"]).fired.map { it.trigger } }

        then { assertTrue(fired.containsAll(listOf("OnSearchBarExpand", "OnSearchBarCollapse")), "$fired") }
    }
}
