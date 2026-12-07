package dev.catbit.mosaic.core.data.schemas.tile.tiles.image

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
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
    fun theFourLeafTilesDeclareOnClickAndOnLongPress() {
        listOf("Icon", "Image", "AsyncImage", "Badge").forEach { wireName ->
            val triggers = fired(wireName)
            assertTrue("OnClick" in triggers, "$wireName: $triggers")
            assertTrue("OnLongPress" in triggers, "$wireName: $triggers")
        }
    }

    @Test
    fun theAsyncImageKeepsItsLoadTriggers() {
        val triggers = fired("AsyncImage")

        assertTrue(
            triggers.containsAll(listOf("OnAsyncImageLoadStart", "OnAsyncImageLoadSuccess", "OnAsyncImageLoadFailure")),
            triggers.toString()
        )
    }

    @Test
    fun anUntouchedIconEncodesNoContentDescription() {
        val json = serializer.json.encodeToString(IconTileSchema.serializer(), icon())

        assertFalse(json.contains("contentDescription"), json)
    }

    @Test
    fun anIconWithADescriptionRoundTrips() {
        val tile = icon("Favorite")

        val decoded = serializer.json.decodeFromString(
            IconTileSchema.serializer(),
            serializer.json.encodeToString(IconTileSchema.serializer(), tile)
        )

        assertEquals(tile, decoded)
    }

    @Test
    fun aPayloadWrittenBeforeTheDescriptionStillDecodes() {
        val before = """{"type":"Icon","id":"i","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","icon":{"name":"star","style":"OUTLINED"}}"""

        val decoded = serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(before))

        assertNotNull(decoded)
        assertEquals(null, (decoded as IconTileSchema).contentDescription)
    }
}
