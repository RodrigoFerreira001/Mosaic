package dev.catbit.mosaic.core.data.schemas.tile.tiles.image

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LeafTileInteractionSchemaTest {

    private val serializer = MosaicSerializer()

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private fun fired(wireName: String) = BuiltInTriggerRegistry.nodes.getValue(wireName).fired.map { it.trigger }

    private fun icon(contentDescription: String? = null) = IconTileSchema(
        id = "icon",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        icon = IconSchema(name = "star"),
        contentDescription = contentDescription
    )

    @Test
    fun theFourLeafTilesDeclareOnClickAndOnLongPress() = testCase {
        forEachCase(listOf("Icon", "Image", "AsyncImage", "Badge")) { wireName ->
            val triggers = whenever { fired(wireName) }

            then {
                assertTrue("OnClick" in triggers, "$wireName: $triggers")
                assertTrue("OnLongPress" in triggers, "$wireName: $triggers")
            }
        }
    }

    @Test
    fun theAsyncImageKeepsItsLoadTriggers() = testCase {
        val triggers = whenever { fired("AsyncImage") }

        then {
            assertTrue(
                triggers.containsAll(listOf("OnAsyncImageLoadStart", "OnAsyncImageLoadSuccess", "OnAsyncImageLoadFailure")),
                triggers.toString()
            )
        }
    }

    @Test
    fun anUntouchedIconEncodesNoContentDescription() = testCase {
        val json = whenever { serializer.json.encodeToString(IconTileSchema.serializer(), icon()) }

        then { assertFalse(json.contains("contentDescription"), json) }
    }

    @Test
    fun anIconWithADescriptionRoundTrips() = testCase {
        val tile = given { icon("Favorite") }

        val decoded = whenever {
            serializer.json.decodeFromString(
                IconTileSchema.serializer(),
                serializer.json.encodeToString(IconTileSchema.serializer(), tile)
            )
        }

        then { assertEquals(tile, decoded) }
    }

    @Test
    fun aPayloadWrittenBeforeTheDescriptionStillDecodes() = testCase {
        val before = given {
            """{"type":"Icon","id":"i","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","icon":{"name":"star","style":"OUTLINED"}}"""
        }

        val decoded = whenever { serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(before)) }

        then {
            assertNotNull(decoded)
            assertEquals(null, (decoded as IconTileSchema).contentDescription)
        }
    }
}
