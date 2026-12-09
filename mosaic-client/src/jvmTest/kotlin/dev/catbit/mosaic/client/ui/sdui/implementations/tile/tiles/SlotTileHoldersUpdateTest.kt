package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.UpdateScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.badges.badge.BadgeTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_button.IconButtonTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pull_to_refresh.PullToRefreshTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.badges.BadgeTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SlotTileHoldersUpdateTest {

    private val serializer = MosaicSerializer()

    private val builderScope = BuilderScope(
        tileHolderBuilderManager = TileHolderBuilderManager(
            mapOf(
                IconButtonTileSchema::class to IconButtonTileHolderBuilder,
                IconTileSchema::class to IconTileHolderBuilder,
                PullToRefreshTileSchema::class to PullToRefreshTileHolderBuilder,
                BadgeTileSchema::class to BadgeTileHolderBuilder
            )
        ),
        eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
        serializer = serializer,
        koinScope = koinApplication { }.koin.createScope<Any>("slot-holders-update-test")
    )

    private val updateScope = UpdateScope(serializer, builderScope)

    private fun badge(content: String?) = BadgeTileSchema(
        id = "badge", events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, content = content
    )

    private fun iconButton() = IconButtonTileSchema(
        id = "host", events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = "mail"),
        enabled = true, badge = badge(null)
    )

    private fun icon() = IconTileSchema(
        id = "host", events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = "mail"), badge = badge(null)
    )

    private fun pullToRefresh() = PullToRefreshTileSchema(
        id = "host", tiles = persistentListOf(), events = null, style = wrapStyle,
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, indicator = badge(null)
    )

    private fun <T : TileSchema> TileHolder<T>.updateSlot(content: String) {
        val slot = assertNotNull(getTileHolder("badge"))
        with(slot) {
            updateScope.update(mapOf("content" to content))
            markAsDirty()
        }
    }

    private fun slotContent(schema: TileSchema?) = (schema as BadgeTileSchema).content

    @Test
    fun anUpdateOnTheBadgeOfAnIconButtonReachesTheSchemaReadFromTheHost() {
        val holder = with(builderScope) { with(IconButtonTileHolderBuilder) { build(iconButton()) } }
        assertFalse(holder.isDirty())

        holder.updateSlot("3")

        assertTrue(holder.isDirty())
        assertEquals("3", slotContent(holder.get().badge))
    }

    @Test
    fun anUpdateOnTheBadgeOfAnIconReachesTheSchemaReadFromTheHost() {
        val holder = with(builderScope) { with(IconTileHolderBuilder) { build(icon()) } }
        assertFalse(holder.isDirty())

        holder.updateSlot("99+")

        assertTrue(holder.isDirty())
        assertEquals("99+", slotContent(holder.get().badge))
    }

    @Test
    fun anUpdateOnTheIndicatorOfAPullToRefreshReachesTheSchemaReadFromTheHost() {
        val holder = with(builderScope) { with(PullToRefreshTileHolderBuilder) { build(pullToRefresh()) } }
        assertFalse(holder.isDirty())

        holder.updateSlot("loading")

        assertTrue(holder.isDirty())
        assertEquals("loading", slotContent(holder.get().indicator))
    }
}
